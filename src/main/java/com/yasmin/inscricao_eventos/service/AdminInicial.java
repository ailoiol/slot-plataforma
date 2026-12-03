package com.yasmin.inscricao_eventos.service;

import com.yasmin.inscricao_eventos.model.PapelUsuario;
import com.yasmin.inscricao_eventos.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Resolve o "ovo e a galinha" do primeiro administrador: a conta é criada pelo
 * cadastro normal e, se o email bater com ADMIN_EMAIL, é promovida ao subir a API.
 */
@Component
public class AdminInicial implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInicial.class);

    private final UsuarioRepository usuarios;
    private final String email;

    public AdminInicial(UsuarioRepository usuarios, @Value("${app.admin.email:}") String email) {
        this.usuarios = usuarios;
        this.email = email;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (email == null || email.isBlank()) return;
        usuarios.findByEmailIgnoreCase(email.trim()).ifPresentOrElse(u -> {
            if (u.getPapel() != PapelUsuario.ADMIN) {
                u.setPapel(PapelUsuario.ADMIN);
                usuarios.save(u);
                log.info("Conta {} promovida a administrador da plataforma", u.getId());
            }
        }, () -> log.warn("ADMIN_EMAIL definido, mas nenhuma conta usa esse email ainda"));
    }
}
