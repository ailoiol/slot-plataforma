package com.yasmin.inscricao_eventos.util;

import java.text.Normalizer;

/** Normalização e validação de CPF, telefone e slug. */
public final class Documentos {

    private Documentos() {}

    private static String digitos(String valor) {
        return valor == null ? "" : valor.replaceAll("\\D", "");
    }

    /** Valida os dígitos verificadores do CPF (aceita com ou sem máscara). */
    public static boolean cpfValido(String cpf) {
        String d = digitos(cpf);
        if (d.length() != 11 || d.chars().distinct().count() == 1) return false;
        for (int posicao = 9; posicao <= 10; posicao++) {
            int soma = 0;
            for (int i = 0; i < posicao; i++) {
                soma += (d.charAt(i) - '0') * (posicao + 1 - i);
            }
            int digito = (soma * 10) % 11 % 10;
            if (digito != d.charAt(posicao) - '0') return false;
        }
        return true;
    }

    /** Formata como 000.000.000-00 (o formato aceito pelo banco). */
    public static String formatarCpf(String cpf) {
        String d = digitos(cpf);
        if (d.length() != 11) return cpf;
        return d.substring(0, 3) + "." + d.substring(3, 6) + "." + d.substring(6, 9) + "-" + d.substring(9);
    }

    public static boolean telefoneValido(String telefone) {
        return digitos(telefone).length() == 11;
    }

    /** Formata celular como (00) 00000-0000. */
    public static String formatarTelefone(String telefone) {
        String d = digitos(telefone);
        if (d.length() != 11) return telefone;
        return "(" + d.substring(0, 2) + ") " + d.substring(2, 7) + "-" + d.substring(7);
    }

    /** "Semana de Tecnologia 2027!" -> "semana-de-tecnologia-2027" */
    public static String gerarSlug(String texto) {
        String semAcento = Normalizer.normalize(texto == null ? "" : texto, Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "");
        String slug = semAcento.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("(^-+|-+$)", "");
        if (slug.length() > 120) {
            slug = slug.substring(0, 120).replaceAll("-+$", "");
        }
        return slug.isEmpty() ? "evento" : slug;
    }
}
