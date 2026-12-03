package com.yasmin.inscricao_eventos.controller;

import com.yasmin.inscricao_eventos.dto.LoginRequest;
import com.yasmin.inscricao_eventos.dto.LoginResponse;
import com.yasmin.inscricao_eventos.dto.UsuarioResponse;
import com.yasmin.inscricao_eventos.service.AuthService;
import com.yasmin.inscricao_eventos.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService auth;
    private final UsuarioService usuarios;

    public AuthController(AuthService auth, UsuarioService usuarios) {
        this.auth = auth;
        this.usuarios = usuarios;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest pedido) {
        return auth.login(pedido);
    }

    @GetMapping("/eu")
    public UsuarioResponse eu() {
        return usuarios.eu();
    }
}
