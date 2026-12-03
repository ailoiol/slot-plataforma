package com.yasmin.inscricao_eventos.service;

import com.yasmin.inscricao_eventos.dto.CadastroRequest;
import com.yasmin.inscricao_eventos.dto.PerfilRequest;
import com.yasmin.inscricao_eventos.dto.UsuarioResponse;
import com.yasmin.inscricao_eventos.exception.AcessoNegadoException;
import com.yasmin.inscricao_eventos.exception.DadoInvalidoException;
import com.yasmin.inscricao_eventos.exception.RecursoNaoEncontradoException;
import com.yasmin.inscricao_eventos.exception.RegraDeNegocioException;
import com.yasmin.inscricao_eventos.model.PapelUsuario;
import com.yasmin.inscricao_eventos.model.Usuario;
import com.yasmin.inscricao_eventos.repository.EventoMembroRepository;
import com.yasmin.inscricao_eventos.repository.UsuarioRepository;
import com.yasmin.inscricao_eventos.util.Documentos;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yasmin.inscricao_eventos.dto.PaginaResponse;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder senhas;
    private final AutorizacaoService autorizacao;
    private final EventoMembroRepository membros;

    public UsuarioService(UsuarioRepository usuarios, PasswordEncoder senhas, AutorizacaoService autorizacao,
                          EventoMembroRepository membros) {
        this.membros = membros;
        this.usuarios = usuarios;
        this.senhas = senhas;
        this.autorizacao = autorizacao;
    }

    /** Cadastro público: toda conta nova nasce PARTICIPANTE, independente do que vier no corpo. */
    @Transactional
    public UsuarioResponse cadastrar(CadastroRequest pedido) {
        if (!Documentos.cpfValido(pedido.cpf())) {
            throw new DadoInvalidoException("CPF inválido");
        }
        if (!Documentos.telefoneValido(pedido.telefone())) {
            throw new DadoInvalidoException("Telefone inválido: use DDD + 9 dígitos");
        }
        String email = pedido.email().trim().toLowerCase();
        String cpf = Documentos.formatarCpf(pedido.cpf());
        if (usuarios.existsByEmailIgnoreCase(email)) {
            throw new RegraDeNegocioException("Já existe uma conta com este email");
        }
        if (usuarios.existsByCpf(cpf)) {
            throw new RegraDeNegocioException("Já existe uma conta com este CPF");
        }
        Usuario usuario = new Usuario();
        usuario.setNome(pedido.nome().trim());
        usuario.setCpf(cpf);
        usuario.setTelefone(Documentos.formatarTelefone(pedido.telefone()));
        usuario.setEmail(email);
        usuario.setSenhaHash(senhas.encode(pedido.senha()));
        usuario.setPapel(PapelUsuario.PARTICIPANTE);
        usuario.setPerfilCompleto(true);
        return UsuarioResponse.de(usuarios.save(usuario));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse eu() {
        var usuario = autorizacao.usuarioAtual();
        return UsuarioResponse.daPropriaConta(usuario, membros.existsByUsuarioId(usuario.getId()));
    }

    @Transactional
    public UsuarioResponse atualizarPerfil(PerfilRequest pedido) {
        Usuario usuario = autorizacao.usuarioAtual();
        if (!Documentos.telefoneValido(pedido.telefone())) {
            throw new DadoInvalidoException("Telefone inválido: use DDD + 9 dígitos");
        }
        usuario.setNome(pedido.nome().trim());
        usuario.setTelefone(Documentos.formatarTelefone(pedido.telefone()));
        if (pedido.novaSenha() != null && !pedido.novaSenha().isBlank()) {
            if (pedido.novaSenha().length() < 8) {
                throw new DadoInvalidoException("A nova senha deve ter pelo menos 8 caracteres");
            }
            if (pedido.senhaAtual() == null || !senhas.matches(pedido.senhaAtual(), usuario.getSenhaHash())) {
                throw new AcessoNegadoException("Senha atual incorreta");
            }
            usuario.setSenhaHash(senhas.encode(pedido.novaSenha()));
        }
        return UsuarioResponse.de(usuario);
    }

    /**
     * Contas da plataforma, para a administração: busca por nome (sem acento), email ou
     * trecho do CPF, filtro por papel, ordenado por nome e paginado. Só admin da plataforma
     * (garantido também na SecurityConfig).
     */
    @Transactional(readOnly = true)
    public PaginaResponse<UsuarioResponse> listar(String busca, PapelUsuario papel, int pagina, int tamanho) {
        if (!autorizacao.usuarioAtual().isAdmin()) {
            throw new AcessoNegadoException("Só administradores da plataforma podem listar usuários");
        }
        Specification<Usuario> filtro = (raiz, consulta, cb) -> {
            List<Predicate> condicoes = new ArrayList<>();
            if (papel != null) {
                condicoes.add(cb.equal(raiz.get("papel"), papel));
            }
            String termo = busca == null ? "" : Normalizer.normalize(busca.trim().toLowerCase(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
            if (!termo.isEmpty()) {
                String padrao = "%" + termo + "%";
                List<Predicate> alguma = new ArrayList<>();
                alguma.add(cb.like(cb.function("translate", String.class, cb.lower(raiz.get("nome")),
                    cb.literal("áàâãäéèêëíìîïóòôõöúùûüç"), cb.literal("aaaaaeeeeiiiiooooouuuuc")), padrao));
                alguma.add(cb.like(cb.lower(raiz.get("email")), padrao));
                String digitos = busca.replaceAll("\\D", "");
                if (digitos.length() >= 3) {
                    alguma.add(cb.like(cb.function("replace", String.class,
                        cb.function("replace", String.class, raiz.get("cpf"), cb.literal("."), cb.literal("")),
                        cb.literal("-"), cb.literal("")), "%" + digitos + "%"));
                }
                condicoes.add(cb.or(alguma.toArray(Predicate[]::new)));
            }
            return cb.and(condicoes.toArray(Predicate[]::new));
        };
        Page<Usuario> resultado = usuarios.findAll(filtro,
            PageRequest.of(Math.max(0, pagina), Math.max(1, Math.min(tamanho, 200)), Sort.by("nome").and(Sort.by("id"))));
        return new PaginaResponse<>(resultado.getContent().stream().map(UsuarioResponse::de).toList(),
            resultado.getTotalElements(), resultado.getNumber(), resultado.getSize(), resultado.getTotalPages());
    }

    @Transactional
    public UsuarioResponse alterarPapel(Integer id, PapelUsuario papel) {
        Usuario admin = autorizacao.usuarioAtual();
        if (!admin.isAdmin()) {
            throw new AcessoNegadoException("Só administradores da plataforma podem alterar papéis");
        }
        if (admin.getId().equals(id) && papel != PapelUsuario.ADMIN) {
            throw new RegraDeNegocioException("Você não pode remover o seu próprio acesso de administrador");
        }
        Usuario usuario = usuarios.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));
        usuario.setPapel(papel);
        return UsuarioResponse.de(usuario);
    }
}
