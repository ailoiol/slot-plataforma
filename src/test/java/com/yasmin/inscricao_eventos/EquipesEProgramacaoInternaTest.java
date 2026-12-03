package com.yasmin.inscricao_eventos;

import com.jayway.jsonpath.JsonPath;
import com.yasmin.inscricao_eventos.model.PapelUsuario;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Programação interna, equipes com quadro de tarefas/ideias e cancelamento pela administração. */
class EquipesEProgramacaoInternaTest extends TesteDeApi {

    private final LocalDateTime inicio = LocalDateTime.now().plusMonths(2).withHour(8).withMinute(0).withSecond(0).withNano(0);

    private Conta entrarNaOrganizacao(Conta admin, int evento, String papel) throws Exception {
        Conta pessoa = conta(PapelUsuario.PARTICIPANTE);
        String email = usuarios.findById(pessoa.id()).orElseThrow().getEmail();
        executar(post("/eventos/" + evento + "/membros"), admin, "{\"email\":\"" + email + "\",\"papel\":\"" + papel + "\"}")
            .andExpect(status().isOk());
        return pessoa;
    }

    private String sessaoJson(String titulo, LocalDateTime de, boolean interna) {
        return """
            {"titulo":"%s","inicio":"%s","fim":"%s","local":"Auditório","interna":%s}
            """.formatted(titulo, data(de), data(de.plusHours(2)), interna);
    }

    @Test
    void programacaoInternaFicaSeparadaEDaPublicaESoAdminAltera() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        int evento = criarEvento(org, inicio, 10);
        Conta equipe = entrarNaOrganizacao(org, evento, "EQUIPE");
        String base = "/eventos/" + evento + "/sessoes";

        executar(post(base), org, sessaoJson("Abertura", inicio, false)).andExpect(status().isCreated());
        // montagem na véspera: fora dos dias do evento, permitido só na programação interna
        executar(post(base), org, sessaoJson("Montagem do palco", inicio.minusDays(1), true))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.interna").value(true));
        executar(post(base), org, sessaoJson("Palestra na véspera", inicio.minusDays(1), false)).andExpect(status().isConflict());
        executar(post(base), equipe, sessaoJson("Reunião", inicio, true)).andExpect(status().isForbidden());

        get(base, null).andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].titulo").value("Abertura"));
        get(base + "/equipe", equipe).andExpect(jsonPath("$.length()").value(1));
        get(base + "/internas", equipe)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].titulo").value("Montagem do palco"));
        get(base + "/internas", conta(PapelUsuario.PARTICIPANTE)).andExpect(status().isForbidden());
        get(base + "/internas", null).andExpect(status().isUnauthorized());
    }

    @Test
    void equipesTemMembrosDaOrganizacaoEQuadroComPermissoes() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        int evento = criarEvento(org, inicio, 10);
        Conta ana = entrarNaOrganizacao(org, evento, "EQUIPE");
        Conta beto = entrarNaOrganizacao(org, evento, "EQUIPE");
        Conta forasteiro = conta(PapelUsuario.PARTICIPANTE);
        String base = "/eventos/" + evento + "/equipes";

        executar(post(base), ana, "{\"nome\":\"Recepção\"}").andExpect(status().isForbidden());
        String corpo = executar(post(base), org, "{\"nome\":\"Recepção\",\"descricao\":\"Entrada e check-in\"}")
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        int equipe = JsonPath.read(corpo, "$.id");
        executar(post(base), org, "{\"nome\":\" recepção \"}").andExpect(status().isConflict());

        executar(put(base + "/" + equipe + "/membros"), org, "{\"usuarioIds\":[" + forasteiro.id() + "]}")
            .andExpect(status().isBadRequest());
        executar(put(base + "/" + equipe + "/membros"), org, "{\"usuarioIds\":[" + ana.id() + "]}")
            .andExpect(status().isOk()).andExpect(jsonPath("$.membros[0].id").value(ana.id()));

        String notas = base + "/" + equipe + "/notas";
        String nota = executar(post(notas), ana, "{\"tipo\":\"TAREFA\",\"texto\":\"Imprimir lista de reserva\"}")
            .andExpect(status().isCreated()).andExpect(jsonPath("$.concluida").value(false))
            .andReturn().getResponse().getContentAsString();
        int notaId = JsonPath.read(nota, "$.id");
        executar(post(notas), org, "{\"tipo\":\"IDEIA\",\"texto\":\"Vídeo de boas-vindas\"}").andExpect(status().isCreated());
        // da organização, mas não desta equipe: lê, não escreve
        executar(post(notas), beto, "{\"tipo\":\"IDEIA\",\"texto\":\"x\"}").andExpect(status().isForbidden());
        get(notas, beto).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
        get(notas, forasteiro).andExpect(status().isForbidden());

        executar(put(notas + "/" + notaId), ana, "{\"tipo\":\"TAREFA\",\"texto\":\"Imprimir lista de reserva\",\"concluida\":true}")
            .andExpect(jsonPath("$.concluida").value(true));

        // quem sai da organização do evento sai das equipes e perde a escrita
        executar(delete("/eventos/" + evento + "/membros/" + ana.id()), org, null).andExpect(status().isNoContent());
        get(base, org).andExpect(jsonPath("$[0].membros.length()").value(0));
        executar(post(notas), ana, "{\"tipo\":\"IDEIA\",\"texto\":\"y\"}").andExpect(status().isForbidden());

        executar(delete(notas + "/" + notaId), org, null).andExpect(status().isNoContent());
        executar(delete(base + "/" + equipe), org, null).andExpect(status().isNoContent());
        get(base, org).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void administracaoCancelaInscricaoConfirmadaComMotivo() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        int evento = criarEvento(org, inicio, 10);
        Conta equipe = entrarNaOrganizacao(org, evento, "EQUIPE");
        Conta participante = conta(PapelUsuario.PARTICIPANTE);
        String corpo = executar(post("/eventos/" + evento + "/inscricoes"), participante, inscricaoJson(CPFS[0]))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        int inscricao = JsonPath.read(corpo, "$.id");
        String url = "/eventos/" + evento + "/inscricoes/" + inscricao + "/cancelar";

        executar(post(url), org, "{\"motivo\":\"  \"}").andExpect(status().isBadRequest());
        executar(post(url), equipe, "{\"motivo\":\"Duplicada\"}").andExpect(status().isForbidden());
        executar(post(url), org, "{\"motivo\":\"Inscrição duplicada\"}")
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("cancelada"));
        executar(post(url), org, "{\"motivo\":\"De novo\"}").andExpect(status().isConflict());

        get("/inscricoes/minhas", participante)
            .andExpect(jsonPath("$[0].status").value("cancelada"))
            .andExpect(jsonPath("$[0].motivoCancelamento").value("Inscrição duplicada"));
        get("/eventos/" + evento, null).andExpect(jsonPath("$.vagasDisponiveis").value(10));

        // dentro das 2h antes do início (prazo do participante) a administração ainda cancela; depois do fim, não
        String outra = executar(post("/eventos/" + evento + "/inscricoes"), participante, inscricaoJson(CPFS[1]))
            .andReturn().getResponse().getContentAsString();
        int outraId = JsonPath.read(outra, "$.id");
        LocalDateTime agora = LocalDateTime.now();
        jdbc.update("update evento set data_inicio = ?, data_fim = ? where id = ?", agora.plusMinutes(30), agora.plusDays(1), evento);
        executar(post("/eventos/" + evento + "/inscricoes/" + outraId + "/cancelar"), org, "{\"motivo\":\"Pedido por telefone\"}")
            .andExpect(status().isOk());
        String terceira = executar(post("/eventos/" + evento + "/inscricoes"), participante, inscricaoJson(CPFS[2]))
            .andReturn().getResponse().getContentAsString();
        int terceiraId = JsonPath.read(terceira, "$.id");
        jdbc.update("update evento set data_inicio = ?, data_fim = ? where id = ?", agora.minusDays(3), agora.minusDays(1), evento);
        executar(post("/eventos/" + evento + "/inscricoes/" + terceiraId + "/cancelar"), org, "{\"motivo\":\"Tarde\"}")
            .andExpect(status().isConflict());
    }
}
