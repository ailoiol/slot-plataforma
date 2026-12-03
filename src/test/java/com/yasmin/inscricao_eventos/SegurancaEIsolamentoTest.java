package com.yasmin.inscricao_eventos;

import com.yasmin.inscricao_eventos.model.PapelUsuario;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Quem pode ver e alterar o quê. Cada evento é isolado dos outros. */
class SegurancaEIsolamentoTest extends TesteDeApi {

    private final LocalDateTime futuro = LocalDateTime.now().plusMonths(2);

    @Test
    void rotasPublicasNaoExigemLogin() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        int evento = criarEvento(org, futuro, 10);
        get("/eventos", null).andExpect(status().isOk());
        get("/eventos/" + evento, null).andExpect(status().isOk())
            .andExpect(jsonPath("$.organizador.nome").exists())
            .andExpect(jsonPath("$.organizador.email").doesNotExist());
        get("/eventos/" + evento + "/criterios", null).andExpect(status().isOk());
    }

    @Test
    void rotasPrivadasExigemLogin() throws Exception {
        get("/inscricoes/minhas", null).andExpect(status().isUnauthorized());
        get("/eventos/meus", null).andExpect(status().isUnauthorized());
        get("/eventos/1/inscricoes", null).andExpect(status().isUnauthorized());
        executar(post("/eventos/1/inscricoes"), null, inscricaoJson(CPFS[0])).andExpect(status().isUnauthorized());
    }

    @Test
    void tokenAdulteradoEhRecusado() throws Exception {
        Conta participante = conta(PapelUsuario.PARTICIPANTE);
        Conta falsa = new Conta(participante.id(), participante.token() + "x");
        get("/inscricoes/minhas", falsa).andExpect(status().isUnauthorized());
    }

    @Test
    void listaDeUsuariosEhSoParaAdminDaPlataforma() throws Exception {
        get("/usuarios", null).andExpect(status().isUnauthorized());
        get("/usuarios", conta(PapelUsuario.PARTICIPANTE)).andExpect(status().isForbidden());
        get("/usuarios", conta(PapelUsuario.ORGANIZADOR)).andExpect(status().isForbidden());
        get("/usuarios", conta(PapelUsuario.ADMIN)).andExpect(status().isOk());
    }

    @Test
    void cadastroPublicoSempreCriaParticipante() throws Exception {
        executar(post("/usuarios"), null, """
            {"nome":"Maria Souza","cpf":"52998224725","telefone":"61 98888-7777",
             "email":"maria@teste.dev","senha":"senha-forte-1","papel":"ADMIN","tipo":"organizador"}
            """)
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.papel").value("PARTICIPANTE"))
            .andExpect(jsonPath("$.cpf").value("529.982.247-25"))
            .andExpect(jsonPath("$.senhaHash").doesNotExist());
    }

    @Test
    void participanteNaoCriaEvento() throws Exception {
        executar(post("/eventos"), conta(PapelUsuario.PARTICIPANTE), eventoJson("Festa", futuro, 5))
            .andExpect(status().isForbidden());
    }

    @Test
    void criadorViraAdminDoEvento() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        int evento = criarEvento(org, futuro, 10);
        get("/eventos/meus", org).andExpect(status().isOk())
            .andExpect(jsonPath("$[0].evento.id").value(evento))
            .andExpect(jsonPath("$[0].meuPapel").value("ADMIN"));
    }

    @Test
    void adminDeUmEventoNaoAcessaOutro() throws Exception {
        Conta orgA = conta(PapelUsuario.ORGANIZADOR);
        Conta orgB = conta(PapelUsuario.ORGANIZADOR);
        int eventoA = criarEvento(orgA, futuro, 10);
        int eventoB = criarEvento(orgB, futuro, 10);

        get("/eventos/" + eventoB + "/inscricoes", orgA).andExpect(status().isForbidden());
        get("/eventos/" + eventoB + "/membros", orgA).andExpect(status().isForbidden());
        executar(put("/eventos/" + eventoB), orgA, eventoJson("Invadido", futuro, 10)).andExpect(status().isForbidden());
        executar(post("/eventos/" + eventoB + "/cancelar"), orgA, null).andExpect(status().isForbidden());
        executar(post("/eventos/" + eventoB + "/criterios"), orgA, "{\"campo\":\"x\",\"obrigatorio\":false}")
            .andExpect(status().isForbidden());
        executar(post("/eventos/" + eventoB + "/membros"), orgA, "{\"email\":\"pessoa1@teste.dev\",\"papel\":\"ADMIN\"}")
            .andExpect(status().isForbidden());

        get("/eventos/" + eventoA + "/inscricoes", orgA).andExpect(status().isOk());
    }

    @Test
    void adminDaPlataformaAcessaQualquerEvento() throws Exception {
        int evento = criarEvento(conta(PapelUsuario.ORGANIZADOR), futuro, 10);
        get("/eventos/" + evento + "/inscricoes", conta(PapelUsuario.ADMIN)).andExpect(status().isOk());
    }

    @Test
    void equipeVeInscritosMasNaoAlteraEvento() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        Conta equipe = conta(PapelUsuario.PARTICIPANTE);
        int evento = criarEvento(org, futuro, 10);
        String email = usuarios.findById(equipe.id()).orElseThrow().getEmail();
        executar(post("/eventos/" + evento + "/membros"), org, "{\"email\":\"" + email + "\",\"papel\":\"EQUIPE\"}")
            .andExpect(status().isOk());

        get("/eventos/" + evento + "/inscricoes", equipe).andExpect(status().isOk());
        executar(put("/eventos/" + evento), equipe, eventoJson("Alterado", futuro, 10)).andExpect(status().isForbidden());
    }

    @Test
    void eventoNaoFicaSemAdmin() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        int evento = criarEvento(org, futuro, 10);
        executar(delete("/eventos/" + evento + "/membros/" + org.id()), org, null).andExpect(status().isConflict());
    }

    @Test
    void ninguemLeInscricaoDeOutraPessoa() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        Conta dono = conta(PapelUsuario.PARTICIPANTE);
        Conta intruso = conta(PapelUsuario.PARTICIPANTE);
        int evento = criarEvento(org, futuro, 10);
        String corpo = executar(post("/eventos/" + evento + "/inscricoes"), dono, inscricaoJson(CPFS[3]))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        int inscricao = com.jayway.jsonpath.JsonPath.read(corpo, "$.id");

        get("/inscricoes/" + inscricao, intruso).andExpect(status().isForbidden());
        executar(post("/inscricoes/" + inscricao + "/cancelar"), intruso, null).andExpect(status().isForbidden());
        get("/inscricoes/" + inscricao, dono).andExpect(status().isOk());
        get("/inscricoes/" + inscricao, org).andExpect(status().isOk());
    }
}
