package com.yasmin.inscricao_eventos.dto;

import com.yasmin.inscricao_eventos.model.Usuario;

/** Identificação mínima de um usuário, sem CPF nem telefone. */
public record PessoaResumo(Integer id, String nome) {
    public static PessoaResumo de(Usuario u) {
        return new PessoaResumo(u.getId(), u.getNome());
    }
}
