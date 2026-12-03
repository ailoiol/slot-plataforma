package com.yasmin.inscricao_eventos.service;

import com.yasmin.inscricao_eventos.dto.LoginRequest;
import com.yasmin.inscricao_eventos.dto.LoginResponse;
import com.yasmin.inscricao_eventos.dto.UsuarioResponse;
import com.yasmin.inscricao_eventos.exception.AutenticacaoException;
import com.yasmin.inscricao_eventos.model.Usuario;
import com.yasmin.inscricao_eventos.repository.EventoMembroRepository;
import com.yasmin.inscricao_eventos.repository.UsuarioRepository;
import com.yasmin.inscricao_eventos.security.TokenService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final String CREDENCIAIS_INVALIDAS = "Email ou senha inválidos";

    private final UsuarioRepository usuarios;
    private final PasswordEncoder senhas;
    private final TokenService tokens;
    private final EventoMembroRepository membros;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder senhas, TokenService tokens,
                       EventoMembroRepository membros) {
        this.membros = membros;
        this.usuarios = usuarios;
        this.senhas = senhas;
        this.tokens = tokens;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest pedido) {
        Usuario usuario = usuarios.findByEmailIgnoreCase(pedido.email().trim())
            .orElseThrow(() -> new AutenticacaoException(CREDENCIAIS_INVALIDAS));
        if (!senhas.matches(pedido.senha(), usuario.getSenhaHash())) {
            throw new AutenticacaoException(CREDENCIAIS_INVALIDAS);
        }
        TokenService.TokenEmitido token = tokens.emitir(usuario);
        return new LoginResponse(token.valor(), token.expiraEm(), 
            UsuarioResponse.daPropriaConta(usuario, membros.existsByUsuarioId(usuario.getId())));
    }
}
