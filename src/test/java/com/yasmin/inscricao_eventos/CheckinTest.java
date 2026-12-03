package com.yasmin.inscricao_eventos;

import com.jayway.jsonpath.JsonPath;
import com.yasmin.inscricao_eventos.model.PapelUsuario;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Check-in na recepção: QR ou busca manual, uma presença por dia, só a equipe do evento. */
class CheckinTest extends TesteDeApi {

    private final LocalDateTime futuro = LocalDateTime.now().plusMonths(1).withHour(8).withMinute(0).withSecond(0).withNano(0);

    private record Inscrito(int evento, int id, String codigo) {}

    /** Cria evento com uma inscrição e o coloca em andamento (começou ontem, termina daqui a 3 dias). */
    private Inscrito eventoEmAndamento(Conta org) throws Exception {
        int evento = criarEvento(org, futuro, 10);
        String corpo = executar(post("/eventos/" + evento + "/inscricoes"), conta(PapelUsuario.PARTICIPANTE), inscricaoJson(CPFS[0]))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        LocalDateTime agora = LocalDateTime.now();
        jdbc.update("update evento set data_inicio = ?, data_fim = ? where id = ?", agora.minusDays(1), agora.plusDays(3), evento);
        return new Inscrito(evento, JsonPath.read(corpo, "$.id"), JsonPath.read(corpo, "$.codigo"));
    }

    private String url(int evento) {
        return "/eventos/" + evento + "/checkin";
    }

    @Test
    void qrRegistraPresencaEUmaSegundaLeituraSoAvisa() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        Inscrito i = eventoEmAndamento(org);
        String qr = "{\"codigo\":\"" + i.codigo() + "\"}";

        executar(post(url(i.evento())), org, qr)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nomeParticipante").value("Participante Teste"))
            .andExpect(jsonPath("$.jaRegistrado").value(false));
        executar(post(url(i.evento())), org, qr)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.jaRegistrado").value(true));
        // busca manual pela mesma inscrição também reconhece a presença do dia
        executar(post(url(i.evento())), org, "{\"inscricaoId\":" + i.id() + "}")
            .andExpect(jsonPath("$.jaRegistrado").value(true));
        assertThat(jdbc.queryForObject("select count(*) from presenca", Integer.class)).isEqualTo(1);
    }

    @Test
    void equipeFazCheckinMasQuemEstaForaDaEquipeNao() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        Inscrito i = eventoEmAndamento(org);
        Conta equipe = conta(PapelUsuario.PARTICIPANTE);
        String email = usuarios.findById(equipe.id()).orElseThrow().getEmail();
        executar(post("/eventos/" + i.evento() + "/membros"), org, "{\"email\":\"" + email + "\",\"papel\":\"EQUIPE\"}")
            .andExpect(status().isOk());
        String qr = "{\"codigo\":\"" + i.codigo() + "\"}";

        executar(post(url(i.evento())), null, qr).andExpect(status().isUnauthorized());
        executar(post(url(i.evento())), conta(PapelUsuario.ORGANIZADOR), qr).andExpect(status().isForbidden());
        executar(post(url(i.evento())), equipe, qr).andExpect(status().isOk());
    }

    @Test
    void qrDeOutroEventoCanceladoOuForaDoDiaEhRecusado() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        Inscrito i = eventoEmAndamento(org);
        Inscrito outro = eventoEmAndamento(org);

        executar(post(url(i.evento())), org, "{\"codigo\":\"" + outro.codigo() + "\"}").andExpect(status().isNotFound());
        executar(post(url(i.evento())), org, "{}").andExpect(status().isBadRequest());
        executar(post(url(i.evento())), org, "{\"codigo\":\"nao-e-uuid\"}").andExpect(status().isBadRequest());

        jdbc.update("update inscricao set status = 'cancelada' where id = ?", i.id());
        executar(post(url(i.evento())), org, "{\"inscricaoId\":" + i.id() + "}")
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.erro").value("Inscrição cancelada: Participante Teste"));

        jdbc.update("update evento set data_inicio = data_inicio + interval '10 days', data_fim = data_fim + interval '10 days' where id = ?", outro.evento());
        executar(post(url(outro.evento())), org, "{\"codigo\":\"" + outro.codigo() + "\"}")
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.erro").value("Hoje não é um dia do evento"));
    }

    /** Vários atendentes lendo o mesmo QR ao mesmo tempo: uma presença só, e exatamente um "primeira entrada". */
    @Test
    void leiturasSimultaneasRegistramUmaPresenca() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        Inscrito i = eventoEmAndamento(org);
        String qr = "{\"codigo\":\"" + i.codigo() + "\"}";

        ExecutorService pool = Executors.newFixedThreadPool(6);
        List<Future<String>> resultados = new ArrayList<>();
        for (int n = 0; n < 6; n++) {
            resultados.add(pool.submit(() -> executar(post(url(i.evento())), org, qr)
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString()));
        }
        int primeiras = 0;
        for (Future<String> r : resultados) if (!(Boolean) JsonPath.read(r.get(), "$.jaRegistrado")) primeiras++;
        pool.shutdown();

        assertThat(primeiras).isEqualTo(1);
        assertThat(jdbc.queryForObject("select count(*) from presenca", Integer.class)).isEqualTo(1);
    }

    @Test
    void checkinErradoPodeSerDesfeitoSoPelaEquipeDoEvento() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        Inscrito i = eventoEmAndamento(org);
        Inscrito outro = eventoEmAndamento(org);
        String qr = "{\"codigo\":\"" + i.codigo() + "\"}";
        executar(post(url(i.evento())), org, qr).andExpect(status().isOk());

        executar(delete(url(i.evento()) + "/" + i.id()), conta(PapelUsuario.ORGANIZADOR), null).andExpect(status().isForbidden());
        // id da inscrição certo, mas pela rota de outro evento: não encontra
        executar(delete(url(outro.evento()) + "/" + i.id()), org, null).andExpect(status().isNotFound());
        executar(delete(url(i.evento()) + "/" + i.id() + "?dia=2000-01-01"), org, null).andExpect(status().isNotFound());
        executar(delete(url(i.evento()) + "/" + i.id()), org, null).andExpect(status().isNoContent());
        executar(delete(url(i.evento()) + "/" + i.id()), org, null).andExpect(status().isNotFound());
        executar(post(url(i.evento())), org, qr).andExpect(jsonPath("$.jaRegistrado").value(false));
    }

    @Test
    void resumoMostraPresentesEmCadaDiaDoEvento() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        Inscrito i = eventoEmAndamento(org); // começou ontem, termina daqui a 3 dias: 5 dias
        executar(post(url(i.evento())), org, "{\"inscricaoId\":" + i.id() + "}").andExpect(status().isOk());

        get("/eventos/" + i.evento() + "/presenca", org)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.inscricoesAtivas").value(1))
            .andExpect(jsonPath("$.dias.length()").value(5))
            .andExpect(jsonPath("$.dias[0].presentes").value(0))
            .andExpect(jsonPath("$.dias[1].dia").value(java.time.LocalDate.now().toString()))
            .andExpect(jsonPath("$.dias[1].presentes").value(1));
        get("/eventos/" + i.evento() + "/presenca", conta(PapelUsuario.PARTICIPANTE)).andExpect(status().isForbidden());
        get("/eventos/" + i.evento() + "/presenca", null).andExpect(status().isUnauthorized());
    }

    /** O cabeçalho usa membroDeEquipe para mostrar "Equipe" a quem é da equipe sem ser organizador. */
    @Test
    void loginEAuthEuDizemSeAContaEhDeAlgumaEquipe() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        int evento = criarEvento(org, futuro, 10);
        Conta paulo = conta(PapelUsuario.PARTICIPANTE);
        String email = usuarios.findById(paulo.id()).orElseThrow().getEmail();
        String login = "{\"email\":\"" + email + "\",\"senha\":\"senha-forte-1\"}";

        get("/auth/eu", paulo).andExpect(jsonPath("$.membroDeEquipe").value(false));
        executar(post("/eventos/" + evento + "/membros"), org, "{\"email\":\"" + email + "\",\"papel\":\"EQUIPE\"}")
            .andExpect(status().isOk());
        get("/auth/eu", paulo).andExpect(jsonPath("$.membroDeEquipe").value(true));
        executar(post("/auth/login"), null, login).andExpect(jsonPath("$.usuario.membroDeEquipe").value(true));
    }
}
