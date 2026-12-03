package com.yasmin.inscricao_eventos.service;

import com.yasmin.inscricao_eventos.dto.InscritoResponse;
import com.yasmin.inscricao_eventos.model.CriterioPersonalizado;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Gera a planilha de inscritos em CSV (padrão Excel pt-BR) ou XLSX. */
@Service
public class ExportacaoService {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private List<String> cabecalho(List<CriterioPersonalizado> criterios) {
        List<String> colunas = new ArrayList<>(List.of("Participante", "CPF", "Celular"));
        criterios.forEach(c -> colunas.add(c.getCampo()));
        colunas.addAll(List.of("Responsável", "Email do responsável", "Situação", "Inscrito em"));
        return colunas;
    }

    private List<String> linha(InscritoResponse i, List<CriterioPersonalizado> criterios) {
        List<String> valores = new ArrayList<>(List.of(
            i.nomeParticipante(), i.cpfParticipante(), i.telefoneParticipante() == null ? "" : i.telefoneParticipante()));
        criterios.forEach(c -> valores.add(i.respostas().getOrDefault(c.getId(), "")));
        valores.add(i.responsavel().nome());
        valores.add(i.emailResponsavel());
        valores.add("ativa".equals(i.status()) ? "Confirmada" : "Cancelada");
        valores.add(i.criadoEm() == null ? "" : i.criadoEm().format(DATA));
        return valores;
    }

    /** CSV separado por ponto e vírgula, com BOM UTF-8: abre certo no Excel brasileiro. */
    public byte[] csv(List<InscritoResponse> inscritos, List<CriterioPersonalizado> criterios) {
        StringBuilder sb = new StringBuilder("﻿");
        sb.append(String.join(";", cabecalho(criterios).stream().map(ExportacaoService::celulaCsv).toList())).append("\r\n");
        for (InscritoResponse i : inscritos) {
            sb.append(String.join(";", linha(i, criterios).stream().map(ExportacaoService::celulaCsv).toList())).append("\r\n");
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    /**
     * Aspas quando preciso e proteção contra injeção de fórmula: um valor digitado por
     * participante que comece com = + - @ é prefixado com apóstrofo.
     */
    static String celulaCsv(String valor) {
        String v = valor == null ? "" : valor;
        if (!v.isEmpty() && "=+-@\t\r".indexOf(v.charAt(0)) >= 0) {
            v = "'" + v;
        }
        if (v.contains(";") || v.contains("\"") || v.contains("\n") || v.contains("\r")) {
            v = "\"" + v.replace("\"", "\"\"") + "\"";
        }
        return v;
    }

    public byte[] xlsx(List<InscritoResponse> inscritos, List<CriterioPersonalizado> criterios, String titulo) {
        try (Workbook planilha = new XSSFWorkbook(); ByteArrayOutputStream saida = new ByteArrayOutputStream()) {
            String nomeAba = titulo.replaceAll("[\\\\/?*\\[\\]:]", " ");
            Sheet aba = planilha.createSheet(nomeAba.length() > 31 ? nomeAba.substring(0, 31) : nomeAba);
            CellStyle negrito = planilha.createCellStyle();
            Font fonte = planilha.createFont();
            fonte.setBold(true);
            negrito.setFont(fonte);

            List<String> colunas = cabecalho(criterios);
            Row topo = aba.createRow(0);
            for (int c = 0; c < colunas.size(); c++) {
                Cell celula = topo.createCell(c);
                celula.setCellValue(colunas.get(c));
                celula.setCellStyle(negrito);
                aba.setColumnWidth(c, Math.min(60, Math.max(14, colunas.get(c).length() + 4)) * 256);
            }
            int r = 1;
            for (InscritoResponse i : inscritos) {
                Row linha = aba.createRow(r++);
                List<String> valores = linha(i, criterios);
                for (int c = 0; c < valores.size(); c++) {
                    linha.createCell(c).setCellValue(valores.get(c)); // sempre texto: nada vira fórmula
                }
            }
            aba.createFreezePane(0, 1);
            aba.setAutoFilter(new org.apache.poi.ss.util.CellRangeAddress(0, Math.max(0, r - 1), 0, colunas.size() - 1));
            planilha.write(saida);
            return saida.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
