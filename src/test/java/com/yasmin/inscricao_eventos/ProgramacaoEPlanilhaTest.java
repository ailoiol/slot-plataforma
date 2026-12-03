package com.yasmin.inscricao_eventos;

import com.jayway.jsonpath.JsonPath;
import com.yasmin.inscricao_eventos.model.PapelUsuario;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Programação do evento, planilha de inscritos, exportação e edição pela equipe. */
class ProgramacaoEPlanilhaTest extends TesteDeApi {

    private final LocalDateTime inicio = LocalDateTime.now().plusMonths(2).withHour(8).withMinute(0).withSecond(0).withNano(0);

    private String sessaoJson(String titulo, LocalDateTime de, LocalDateTime ate, String sala, String internas) {
        return """
            {"titulo":"%s","inicio":"%s","fim":"%s","local":"%s","responsavel":"Ana","palestrantes":"Bia, Caio","observacoesInternas":"%s"}
            """.formatted(titulo, data(de), data(ate), sala, internas);
    }

    @Test
    void programacaoPublicaEscondeObservacoesInternas() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        int evento = criarEvento(org, inicio, 10);
        executar(post("/eventos/" + evento + "/sessoes"), org,
            sessaoJson("Abertura", inicio, inicio.plusHours(1), "Auditório", "Chegar 30 min antes"))
            .andExpect(status().isCreated());

        get("/eventos/" + evento + "/sessoes", null)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].titulo").value("Abertura"))
            .andExpect(jsonPath("$[0].observacoesInternas").doesNotExist());
        get("/eventos/" + evento + "/sessoes/equipe", null).andExpect(status().isUnauthorized());
        get("/eventos/" + evento + "/sessoes/equipe", conta(PapelUsuario.PARTICIPANTE)).andExpect(status().isForbidden());
        get("/eventos/" + evento + "/sessoes/equipe", org)
            .andExpect(jsonPath("$[0].observacoesInternas").value("Chegar 30 min antes"));
    }

    @Test
    void mesmaSalaNoMesmoHorarioViraConflito() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        int evento = criarEvento(org, inicio, 10);
        executar(post("/eventos/" + evento + "/sessoes"), org, sessaoJson("Oficina A", inicio, inicio.plusHours(2), "Sala 3", ""))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.conflitos.length()").value(0));
        executar(post("/eventos/" + evento + "/sessoes"), org, sessaoJson("Oficina B", inicio.plusHours(1), inicio.plusHours(3), " sala 3 ", ""))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.conflitos.length()").value(1));
        executar(post("/eventos/" + evento + "/sessoes"), org, sessaoJson("Oficina C", inicio.plusHours(2), inicio.plusHours(3), "Sala 4", ""))
            .andExpect(jsonPath("$.conflitos.length()").value(0));
        get("/eventos/" + evento + "/sessoes/equipe", org)
            .andExpect(jsonPath("$[?(@.titulo=='Oficina A')].conflitos.length()").value(1));
    }

    @Test
    void sessaoForaDosDiasDoEventoEhRecusada() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        int evento = criarEvento(org, inicio, 10);
        executar(post("/eventos/" + evento + "/sessoes"), org,
            sessaoJson("Depois", inicio.plusDays(10), inicio.plusDays(10).plusHours(1), "Sala", ""))
            .andExpect(status().isConflict());
        executar(post("/eventos/" + evento + "/sessoes"), org,
            sessaoJson("Invertida", inicio.plusHours(2), inicio.plusHours(1), "Sala", ""))
            .andExpect(status().isBadRequest());
    }

    @Test
    void soAdminDoEventoAlteraProgramacao() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        Conta outro = conta(PapelUsuario.ORGANIZADOR);
        int evento = criarEvento(org, inicio, 10);
        String corpo = executar(post("/eventos/" + evento + "/sessoes"), org, sessaoJson("A", inicio, inicio.plusHours(1), "S", ""))
            .andReturn().getResponse().getContentAsString();
        int sessao = JsonPath.read(corpo, "$.id");
        executar(put("/eventos/" + evento + "/sessoes/" + sessao), outro, sessaoJson("B", inicio, inicio.plusHours(1), "S", ""))
            .andExpect(status().isForbidden());
        executar(delete("/eventos/" + evento + "/sessoes/" + sessao), outro, null).andExpect(status().isForbidden());
        executar(delete("/eventos/" + evento + "/sessoes/" + sessao), org, null).andExpect(status().isNoContent());
    }

    private int preparaTresInscritos(Conta org, Conta p) throws Exception {
        int evento = criarEvento(org, inicio, 10);
        executar(post("/eventos/" + evento + "/inscricoes"), p, """
            {"nomeParticipante":"João Álvares","cpfParticipante":"%s"}""".formatted(CPFS[0])).andExpect(status().isCreated());
        executar(post("/eventos/" + evento + "/inscricoes"), p, """
            {"nomeParticipante":"Maria Souza","cpfParticipante":"%s"}""".formatted(CPFS[1])).andExpect(status().isCreated());
        String c = executar(post("/eventos/" + evento + "/inscricoes"), p, """
            {"nomeParticipante":"=HYPERLINK(1)","cpfParticipante":"%s"}""".formatted(CPFS[2]))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        int terceira = JsonPath.read(c, "$.id");
        executar(post("/inscricoes/" + terceira + "/cancelar"), p, null).andExpect(status().isOk());
        return evento;
    }

    @Test
    void planilhaFiltraOrdenaEPagina() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        int evento = preparaTresInscritos(org, conta(PapelUsuario.PARTICIPANTE));
        String base = "/eventos/" + evento + "/inscricoes";

        get(base, org).andExpect(jsonPath("$.total").value(3));
        get(base + "?status=ativa", org).andExpect(jsonPath("$.total").value(2));
        get(base + "?busca=joao", org)
            .andExpect(jsonPath("$.total").value(1))
            .andExpect(jsonPath("$.itens[0].nomeParticipante").value("João Álvares"));
        get(base + "?busca=98224", org).andExpect(jsonPath("$.total").value(1));
        get(base + "?ordenar=nome&direcao=desc&status=ativa", org)
            .andExpect(jsonPath("$.itens[0].nomeParticipante").value("Maria Souza"));
        get(base + "?tamanho=2&pagina=1", org)
            .andExpect(jsonPath("$.itens.length()").value(1))
            .andExpect(jsonPath("$.totalPaginas").value(2));
        get(base, conta(PapelUsuario.ORGANIZADOR)).andExpect(status().isForbidden());
    }

    @Test
    void exportaCsvRespeitandoFiltroEProtegeContraFormula() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        int evento = preparaTresInscritos(org, conta(PapelUsuario.PARTICIPANTE));
        byte[] csv = get("/eventos/" + evento + "/inscricoes/exportar?formato=csv&status=ativa", org)
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Disposition", containsString(".csv")))
            .andReturn().getResponse().getContentAsByteArray();
        String texto = new String(csv, StandardCharsets.UTF_8);
        assertThat(texto).startsWith("﻿Participante;CPF;Celular;");
        assertThat(texto).contains("João Álvares").contains("Maria Souza").doesNotContain("HYPERLINK");

        String todos = new String(get("/eventos/" + evento + "/inscricoes/exportar?formato=csv", org)
            .andReturn().getResponse().getContentAsByteArray(), StandardCharsets.UTF_8);
        assertThat(todos).contains("'=HYPERLINK(1)").doesNotContain(";=HYPERLINK");
        get("/eventos/" + evento + "/inscricoes/exportar", conta(PapelUsuario.PARTICIPANTE)).andExpect(status().isForbidden());
    }

    @Test
    void exportaXlsxValido() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        int evento = preparaTresInscritos(org, conta(PapelUsuario.PARTICIPANTE));
        byte[] xlsx = get("/eventos/" + evento + "/inscricoes/exportar?formato=xlsx&ordenar=nome", org)
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray();
        try (Workbook planilha = new XSSFWorkbook(new ByteArrayInputStream(xlsx))) {
            var aba = planilha.getSheetAt(0);
            assertThat(aba.getRow(0).getCell(0).getStringCellValue()).isEqualTo("Participante");
            assertThat(aba.getLastRowNum()).isEqualTo(3);
            assertThat(aba.getRow(1).getCell(0).getStringCellValue()).isEqualTo("=HYPERLINK(1)");
            assertThat(aba.getRow(1).getCell(0).getCellType().name()).isEqualTo("STRING");
        }
    }

    @Test
    void equipeCorrigeDadosDoInscrito() throws Exception {
        Conta org = conta(PapelUsuario.ORGANIZADOR);
        Conta p = conta(PapelUsuario.PARTICIPANTE);
        int evento = criarEvento(org, inicio, 10);
        String c = executar(post("/eventos/" + evento + "/criterios"), org, "{\"campo\":\"Camiseta\",\"obrigatorio\":true}")
            .andReturn().getResponse().getContentAsString();
        int criterio = JsonPath.read(c, "$.id");
        String i = executar(post("/eventos/" + evento + "/inscricoes"), p, """
            {"nomeParticipante":"Ana Lima","cpfParticipante":"%s","respostas":[{"criterioId":%d,"valor":"P"}]}
            """.formatted(CPFS[3], criterio)).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        int inscricao = JsonPath.read(i, "$.id");
        executar(post("/eventos/" + evento + "/inscricoes"), p, """
            {"nomeParticipante":"Rui Lima","cpfParticipante":"%s","respostas":[{"criterioId":%d,"valor":"G"}]}
            """.formatted(CPFS[4], criterio)).andExpect(status().isCreated());

        String edicao = """
            {"nomeParticipante":"Ana Lima Souza","cpfParticipante":"%s","telefoneParticipante":"61988887777",
             "respostas":[{"criterioId":%d,"valor":"M"}]}
            """;
        executar(put("/eventos/" + evento + "/inscricoes/" + inscricao), p, edicao.formatted(CPFS[3], criterio))
            .andExpect(status().isForbidden());
        executar(put("/eventos/" + evento + "/inscricoes/" + inscricao), org, edicao.formatted(CPFS[4], criterio))
            .andExpect(status().isConflict());
        executar(put("/eventos/" + evento + "/inscricoes/" + inscricao), org, edicao.formatted(CPFS[3], criterio))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nomeParticipante").value("Ana Lima Souza"))
            .andExpect(jsonPath("$.respostas['" + criterio + "']").value("M"));
        get("/inscricoes/" + inscricao + "/respostas", p).andExpect(jsonPath("$[0].valor").value("M"));
    }
}
