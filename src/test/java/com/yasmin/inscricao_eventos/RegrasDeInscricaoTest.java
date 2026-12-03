package com.yasmin.inscricao_eventos;

import com.jayway.jsonpath.JsonPath;
import com.yasmin.inscricao_eventos.model.PapelUsuario;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Regras de negócio da inscrição: vagas, duplicidade, perguntas, prazos e cancelamentos. */
class RegrasDeInscricaoTest extends TesteDeApi {

    private final LocalDateTime futuro = LocalDateTime.now().plusMonths(2);

    @Test
    void inscreveOutraPessoaEOcupaVaga() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        Conta pai = conta(PapelUsuario.PARTICIPANTE);
        int evento = criarEvento(org, futuro, 10);

        executar(post("/eventos/" + evento + "/inscricoes"), pai, inscricaoJson("39053344705"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.cpfParticipante").value("390.533.447-05"))
            .andExpect(jsonPath("$.telefoneParticipante").value("(61) 98888-7777"))
            .andExpect(jsonPath("$.codigo").isNotEmpty())
            .andExpect(jsonPath("$.podeCancelar").value(true));

        get("/eventos/" + evento, null).andExpect(jsonPath("$.vagasOcupadas").value(1));
        get("/inscricoes/minhas", pai).andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void responsavelVemDoTokenENaoDoCorpo() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        Conta autor = conta(PapelUsuario.PARTICIPANTE);
        Conta outro = conta(PapelUsuario.PARTICIPANTE);
        int evento = criarEvento(org, futuro, 10);
        String json = """
            {"nomeParticipante":"Fulano Tal","cpfParticipante":"%s","responsavel":{"id":%d}}
            """.formatted(CPFS[2], outro.id());
        executar(post("/eventos/" + evento + "/inscricoes"), autor, json).andExpect(status().isCreated());
        get("/inscricoes/minhas", autor).andExpect(jsonPath("$.length()").value(1));
        get("/inscricoes/minhas", outro).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void cpfInvalidoEhRecusado() throws Exception {
        int evento = criarEvento(conta(PapelUsuario.ORGANIZADOR), futuro, 10);
        executar(post("/eventos/" + evento + "/inscricoes"), conta(PapelUsuario.PARTICIPANTE), inscricaoJson("123.456.789-00"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void mesmoCpfNaoSeInscreveDuasVezesMasPodeVoltarAposCancelar() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        Conta p = conta(PapelUsuario.PARTICIPANTE);
        int evento = criarEvento(org, futuro, 10);
        String corpo = executar(post("/eventos/" + evento + "/inscricoes"), p, inscricaoJson(CPFS[1]))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(corpo, "$.id");

        executar(post("/eventos/" + evento + "/inscricoes"), p, inscricaoJson(CPFS[1]))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.erro").value("Este CPF já está inscrito neste evento"));

        executar(post("/inscricoes/" + id + "/cancelar"), p, null)
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("cancelada"));
        get("/eventos/" + evento, null).andExpect(jsonPath("$.vagasOcupadas").value(0));

        executar(post("/eventos/" + evento + "/inscricoes"), p, inscricaoJson(CPFS[1])).andExpect(status().isCreated());
    }

    @Test
    void eventoEsgotaENaoAceitaMais() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        Conta p = conta(PapelUsuario.PARTICIPANTE);
        int evento = criarEvento(org, futuro, 1);
        executar(post("/eventos/" + evento + "/inscricoes"), p, inscricaoJson(CPFS[4])).andExpect(status().isCreated());
        get("/eventos/" + evento, null).andExpect(jsonPath("$.status").value("ESGOTADO"));
        executar(post("/eventos/" + evento + "/inscricoes"), p, inscricaoJson(CPFS[5]))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.erro").value("As vagas deste evento se esgotaram"));
    }

    /** 8 pessoas disputando 3 vagas ao mesmo tempo: exatamente 3 conseguem. */
    @Test
    void inscricoesSimultaneasNaoUltrapassamAsVagas() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        int evento = criarEvento(org, futuro, 3);
        List<Conta> pessoas = new ArrayList<>();
        for (int i = 0; i < CPFS.length; i++) pessoas.add(conta(PapelUsuario.PARTICIPANTE));

        ExecutorService pool = Executors.newFixedThreadPool(CPFS.length);
        List<Future<Integer>> resultados = new ArrayList<>();
        for (int i = 0; i < CPFS.length; i++) {
            Conta c = pessoas.get(i);
            String cpf = CPFS[i];
            Callable<Integer> tarefa = () -> executar(post("/eventos/" + evento + "/inscricoes"), c, inscricaoJson(cpf))
                .andReturn().getResponse().getStatus();
            resultados.add(pool.submit(tarefa));
        }
        int sucessos = 0;
        for (Future<Integer> r : resultados) if (r.get() == 201) sucessos++;
        pool.shutdown();

        assertThat(sucessos).isEqualTo(3);
        Integer ocupadas = jdbc.queryForObject("select vagas_ocupadas from evento where id = ?", Integer.class, evento);
        Integer ativas = jdbc.queryForObject("select count(*) from inscricao where evento_id = ? and status = 'ativa'", Integer.class, evento);
        assertThat(ocupadas).isEqualTo(3);
        assertThat(ativas).isEqualTo(3);
    }

    /** Duplo toque em "cancelar": as duas requisições chegam juntas e só uma vaga é liberada. */
    @Test
    void cancelamentoDuploLiberaSoUmaVaga() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        Conta p = conta(PapelUsuario.PARTICIPANTE);
        int evento = criarEvento(org, futuro, 10);
        executar(post("/eventos/" + evento + "/inscricoes"), p, inscricaoJson(CPFS[0])).andExpect(status().isCreated());
        String corpo = executar(post("/eventos/" + evento + "/inscricoes"), p, inscricaoJson(CPFS[1]))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(corpo, "$.id");

        ExecutorService pool = Executors.newFixedThreadPool(2);
        Callable<Integer> cancelar = () -> executar(post("/inscricoes/" + id + "/cancelar"), p, null)
            .andReturn().getResponse().getStatus();
        Future<Integer> a = pool.submit(cancelar);
        Future<Integer> b = pool.submit(cancelar);
        List<Integer> respostas = List.of(a.get(), b.get());
        pool.shutdown();

        assertThat(respostas).containsExactlyInAnyOrder(200, 409);
        Integer ocupadas = jdbc.queryForObject("select vagas_ocupadas from evento where id = ?", Integer.class, evento);
        assertThat(ocupadas).isEqualTo(1);
    }

    @Test
    void perguntaObrigatoriaPrecisaDeResposta() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        Conta p = conta(PapelUsuario.PARTICIPANTE);
        int evento = criarEvento(org, futuro, 10);
        String c = executar(post("/eventos/" + evento + "/criterios"), org, "{\"campo\":\"Tamanho da camiseta\",\"obrigatorio\":true}")
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        int criterio = JsonPath.read(c, "$.id");

        executar(post("/eventos/" + evento + "/inscricoes"), p, inscricaoJson(CPFS[6]))
            .andExpect(status().isConflict());

        String comResposta = """
            {"nomeParticipante":"Ana Lima","cpfParticipante":"%s","respostas":[{"criterioId":%d,"valor":"M"}]}
            """.formatted(CPFS[6], criterio);
        executar(post("/eventos/" + evento + "/inscricoes"), p, comResposta).andExpect(status().isCreated());

        get("/eventos/" + evento + "/inscricoes", org)
            .andExpect(jsonPath("$.itens[0].respostas['" + criterio + "']").value("M"));

        executar(delete("/eventos/" + evento + "/criterios/" + criterio), org, null)
            .andExpect(status().isConflict());
    }

    @Test
    void perguntaDeOutroEventoEhRecusada() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        int eventoA = criarEvento(org, futuro, 10);
        int eventoB = criarEvento(org, futuro, 10);
        String c = executar(post("/eventos/" + eventoB + "/criterios"), org, "{\"campo\":\"Outra\",\"obrigatorio\":false}")
            .andReturn().getResponse().getContentAsString();
        int criterioB = JsonPath.read(c, "$.id");
        String json = """
            {"nomeParticipante":"Ana Lima","cpfParticipante":"%s","respostas":[{"criterioId":%d,"valor":"x"}]}
            """.formatted(CPFS[7], criterioB);
        executar(post("/eventos/" + eventoA + "/inscricoes"), conta(PapelUsuario.PARTICIPANTE), json)
            .andExpect(status().isConflict());
    }

    @Test
    void inscricoesAindaNaoAbertas() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        String json = """
            {"titulo":"Congresso","dataInicio":"%s","dataFim":"%s","vagasTotais":500,"inscricoesInicio":"%s"}
            """.formatted(data(futuro), data(futuro.plusDays(4)), data(LocalDateTime.now().plusDays(10)));
        String corpo = executar(post("/eventos"), org, json).andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("INSCRICOES_EM_BREVE"))
            .andExpect(jsonPath("$.inscricoesAbertas").value(false))
            .andReturn().getResponse().getContentAsString();
        int evento = JsonPath.read(corpo, "$.id");
        executar(post("/eventos/" + evento + "/inscricoes"), conta(PapelUsuario.PARTICIPANTE), inscricaoJson(CPFS[0]))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.erro").value("As inscrições para este evento ainda não abriram"));
    }

    @Test
    void cancelamentoBloqueadoNasDuasHorasAntes() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        Conta p = conta(PapelUsuario.PARTICIPANTE);
        int evento = criarEvento(org, LocalDateTime.now().plusHours(1), 10);
        String corpo = executar(post("/eventos/" + evento + "/inscricoes"), p, inscricaoJson(CPFS[2]))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.podeCancelar").value(false))
            .andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(corpo, "$.id");
        executar(post("/inscricoes/" + id + "/cancelar"), p, null).andExpect(status().isConflict());
    }

    @Test
    void cancelarEventoCancelaTodasAsInscricoes() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        Conta p = conta(PapelUsuario.PARTICIPANTE);
        int evento = criarEvento(org, futuro, 10);
        executar(post("/eventos/" + evento + "/inscricoes"), p, inscricaoJson(CPFS[3])).andExpect(status().isCreated());
        executar(post("/eventos/" + evento + "/inscricoes"), p, inscricaoJson(CPFS[4])).andExpect(status().isCreated());

        executar(post("/eventos/" + evento + "/cancelar"), org, null)
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CANCELADO"));

        get("/inscricoes/minhas", p)
            .andExpect(jsonPath("$[0].status").value("cancelada"))
            .andExpect(jsonPath("$[1].status").value("cancelada"));
        get("/eventos", null).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void naoReduzVagasAbaixoDasOcupadas() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        Conta p = conta(PapelUsuario.PARTICIPANTE);
        int evento = criarEvento(org, futuro, 2);
        executar(post("/eventos/" + evento + "/inscricoes"), p, inscricaoJson(CPFS[5])).andExpect(status().isCreated());
        executar(post("/eventos/" + evento + "/inscricoes"), p, inscricaoJson(CPFS[6])).andExpect(status().isCreated());
        executar(put("/eventos/" + evento), org, eventoJson("Menor", futuro, 1)).andExpect(status().isConflict());
    }

    @Test
    void slugEhGeradoEUnico() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        String json = eventoJson("Semana de Tecnologia ÁGIL", futuro, 10);
        executar(post("/eventos"), org, json).andExpect(jsonPath("$.slug").value("semana-de-tecnologia-agil"));
        executar(post("/eventos"), org, json).andExpect(jsonPath("$.slug").value("semana-de-tecnologia-agil-2"));
        get("/eventos/slug/semana-de-tecnologia-agil", null).andExpect(status().isOk());
    }

    @Test
    void corDeDestaqueEhValidadaENormalizada() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        String base = """
            {"titulo":"Cor","dataInicio":"%s","dataFim":"%s","vagasTotais":10,"corDestaque":"%s"}
            """;
        executar(post("/eventos"), org, base.formatted(data(futuro), data(futuro.plusDays(1)), "#0A7D5C"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.corDestaque").value("#0a7d5c"));
        executar(post("/eventos"), org, base.formatted(data(futuro), data(futuro.plusDays(1)), "verde"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void periodoInvalidoEhRecusado() throws Exception {
        String json = """
            {"titulo":"X","dataInicio":"%s","dataFim":"%s","vagasTotais":10}
            """.formatted(data(futuro), data(futuro.minusDays(1)));
        executar(post("/eventos"), conta(PapelUsuario.ORGANIZADOR), json)
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.erro").value("A data de término deve ser depois da data de início"));
    }
}
