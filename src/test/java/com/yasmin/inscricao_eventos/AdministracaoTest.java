package com.yasmin.inscricao_eventos;

import com.yasmin.inscricao_eventos.model.PapelUsuario;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Área de administração da plataforma: contas, papéis e resumo. */
class AdministracaoTest extends TesteDeApi {

    @Test
    void listaDeContasFiltraBuscaEPagina() throws Exception {
        Conta admin = conta(PapelUsuario.ADMIN);
        conta(PapelUsuario.ORGANIZADOR);
        Conta p = conta(PapelUsuario.PARTICIPANTE);
        String emailP = usuarios.findById(p.id()).orElseThrow().getEmail();

        get("/usuarios", admin).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(3));
        get("/usuarios?papel=ORGANIZADOR", admin).andExpect(jsonPath("$.total").value(1));
        get("/usuarios?busca=" + emailP, admin)
            .andExpect(jsonPath("$.total").value(1))
            .andExpect(jsonPath("$.itens[0].id").value(p.id()));
        get("/usuarios?tamanho=2", admin)
            .andExpect(jsonPath("$.itens.length()").value(2))
            .andExpect(jsonPath("$.totalPaginas").value(2));
        get("/usuarios?papel=INVALIDO", admin).andExpect(status().isBadRequest());
    }

    @Test
    void soAdminDaPlataformaMudaPapel() throws Exception {
        Conta admin = conta(PapelUsuario.ADMIN);
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        Conta p = conta(PapelUsuario.PARTICIPANTE);

        executar(put("/usuarios/" + p.id() + "/papel"), org, "{\"papel\":\"ADMIN\"}").andExpect(status().isForbidden());
        executar(put("/usuarios/" + p.id() + "/papel"), p, "{\"papel\":\"ADMIN\"}").andExpect(status().isForbidden());
        executar(put("/usuarios/" + p.id() + "/papel"), admin, "{\"papel\":\"ORGANIZADOR\"}")
            .andExpect(status().isOk()).andExpect(jsonPath("$.papel").value("ORGANIZADOR"));
        executar(put("/usuarios/" + admin.id() + "/papel"), admin, "{\"papel\":\"PARTICIPANTE\"}")
            .andExpect(status().isConflict());
    }

    @Test
    void papelRetiradoValeNaHoraMesmoComTokenAntigo() throws Exception {
        Conta admin = conta(PapelUsuario.ADMIN);
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        executar(put("/usuarios/" + org.id() + "/papel"), admin, "{\"papel\":\"PARTICIPANTE\"}").andExpect(status().isOk());
        // o token da organizadora ainda diz ORGANIZADOR, mas o banco manda
        executar(post("/eventos"), org,
            eventoJson("Depois de rebaixada", LocalDateTime.now().plusMonths(1), 10))
            .andExpect(status().isForbidden());
    }

    @Test
    void resumoDaPlataformaEhSoParaAdmin() throws Exception {
        Conta admin = conta(PapelUsuario.ADMIN);
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        Conta p = conta(PapelUsuario.PARTICIPANTE);
        int evento = criarEvento(org, LocalDateTime.now().plusMonths(2), 10);
        executar(post("/eventos/" + evento + "/inscricoes"),
            p, inscricaoJson(CPFS[0])).andExpect(status().isCreated());

        get("/admin/resumo", admin).andExpect(status().isOk())
            .andExpect(jsonPath("$.contas").value(3))
            .andExpect(jsonPath("$.organizadores").value(1))
            .andExpect(jsonPath("$.eventosAtivos").value(1))
            .andExpect(jsonPath("$.inscricoesAtivas").value(1))
            .andExpect(jsonPath("$.proximosEventos[0].id").value(evento));
        get("/admin/resumo", org).andExpect(status().isForbidden());
        get("/admin/resumo", null).andExpect(status().isUnauthorized());
    }
}
