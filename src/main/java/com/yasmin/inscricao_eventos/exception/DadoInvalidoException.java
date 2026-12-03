package com.yasmin.inscricao_eventos.exception;

/** Dado com formato inválido que só o service consegue checar (ex.: dígitos do CPF). HTTP 400. */
public class DadoInvalidoException extends RuntimeException {
    public DadoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
