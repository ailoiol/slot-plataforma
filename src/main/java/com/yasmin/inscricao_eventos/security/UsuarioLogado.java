package com.yasmin.inscricao_eventos.security;

import com.yasmin.inscricao_eventos.exception.AutenticacaoException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Quem está chamando a API. O id vem do token assinado, nunca do corpo da requisição. */
@Component
public class UsuarioLogado {

    public Optional<Integer> idOpcional() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Jwt jwt) {
            return Optional.of(Integer.valueOf(jwt.getSubject()));
        }
        return Optional.empty();
    }

    public Integer id() {
        return idOpcional().orElseThrow(() -> new AutenticacaoException("Faça login para continuar"));
    }
}
