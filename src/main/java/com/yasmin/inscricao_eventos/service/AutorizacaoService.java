package com.yasmin.inscricao_eventos.service;

import com.yasmin.inscricao_eventos.exception.AcessoNegadoException;
import com.yasmin.inscricao_eventos.exception.RecursoNaoEncontradoException;
import com.yasmin.inscricao_eventos.model.PapelMembro;
import com.yasmin.inscricao_eventos.model.PapelUsuario;
import com.yasmin.inscricao_eventos.model.Usuario;
import com.yasmin.inscricao_eventos.repository.EventoMembroRepository;
import com.yasmin.inscricao_eventos.repository.UsuarioRepository;
import com.yasmin.inscricao_eventos.security.UsuarioLogado;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Ponto único das regras de acesso por evento. Os papéis são lidos do banco a cada
 * checagem, então remover alguém da equipe vale na hora, sem esperar o token expirar.
 */
@Service
@Transactional(readOnly = true)
public class AutorizacaoService {

    private final UsuarioLogado usuarioLogado;
    private final UsuarioRepository usuarios;
    private final EventoMembroRepository membros;

    public AutorizacaoService(UsuarioLogado usuarioLogado, UsuarioRepository usuarios, EventoMembroRepository membros) {
        this.usuarioLogado = usuarioLogado;
        this.usuarios = usuarios;
        this.membros = membros;
    }

    public Usuario usuarioAtual() {
        return usuarios.findById(usuarioLogado.id())
            .orElseThrow(() -> new RecursoNaoEncontradoException("Conta não encontrada"));
    }

    /** Papel do usuário atual no evento; administradores da plataforma contam como ADMIN. */
    public Optional<PapelMembro> papelNoEvento(Integer eventoId) {
        Usuario usuario = usuarioAtual();
        if (usuario.isAdmin()) {
            return Optional.of(PapelMembro.ADMIN);
        }
        return membros.findByEventoIdAndUsuarioId(eventoId, usuario.getId()).map(m -> m.getPapel());
    }

    /** Admin ou equipe do evento: ver inscritos, operar o evento. */
    public void exigirMembro(Integer eventoId) {
        if (papelNoEvento(eventoId).isEmpty()) {
            throw new AcessoNegadoException("Você não faz parte da equipe deste evento");
        }
    }

    /** Só administradores do evento: alterar dados, equipe e formulário. */
    public void exigirAdmin(Integer eventoId) {
        if (papelNoEvento(eventoId).orElse(null) != PapelMembro.ADMIN) {
            throw new AcessoNegadoException("Só administradores deste evento podem fazer isso");
        }
    }

    public Usuario exigirQuePodeCriarEventos() {
        Usuario usuario = usuarioAtual();
        if (usuario.getPapel() == PapelUsuario.PARTICIPANTE) {
            throw new AcessoNegadoException("Sua conta não tem permissão para criar eventos");
        }
        return usuario;
    }
}
