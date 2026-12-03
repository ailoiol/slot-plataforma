package com.yasmin.inscricao_eventos.dto;

import com.yasmin.inscricao_eventos.model.PapelUsuario;
import com.yasmin.inscricao_eventos.model.Usuario;
import java.time.LocalDateTime;

/**
 * Dados da própria conta (ou vistos por um admin da plataforma).
 * membroDeEquipe: faz parte da equipe de algum evento; só calculado no login e em /auth/eu (null nas listagens).
 */
public record UsuarioResponse(Integer id, String nome, String email, String cpf, String telefone,
                              PapelUsuario papel, LocalDateTime criadoEm, Boolean membroDeEquipe) {
    public static UsuarioResponse de(Usuario u) {
        return daPropriaConta(u, null);
    }

    public static UsuarioResponse daPropriaConta(Usuario u, Boolean membroDeEquipe) {
        return new UsuarioResponse(u.getId(), u.getNome(), u.getEmail(), u.getCpf(), u.getTelefone(),
            u.getPapel(), u.getCriadoEm(), membroDeEquipe);
    }
}
