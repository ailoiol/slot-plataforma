package com.yasmin.inscricao_eventos.repository;

import com.yasmin.inscricao_eventos.model.Usuario;
import com.yasmin.inscricao_eventos.model.PapelUsuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer>, JpaSpecificationExecutor<Usuario> {
    long countByPapel(PapelUsuario papel);
    Optional<Usuario> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByCpf(String cpf);
}
