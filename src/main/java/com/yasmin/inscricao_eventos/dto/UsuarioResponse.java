package com.yasmin.inscricao_eventos.dto;

import com.yasmin.inscricao_eventos.model.PapelUsuario;
import com.yasmin.inscricao_eventos.model.Usuario;
import java.time.LocalDateTime;

/** Dados da própria conta (ou vistos por um admin da plataforma). */
public record UsuarioResponse(Integer id, String nome, String email, String cpf, String telefone,
                              PapelUsuario papel, LocalDateTime criadoEm) {
    public static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNome(), u.getEmail(), u.getCpf(), u.getTelefone(),
            u.getPapel(), u.getCriadoEm());
    }
}
