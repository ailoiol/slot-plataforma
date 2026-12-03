package com.yasmin.inscricao_eventos.service;

import com.yasmin.inscricao_eventos.dto.MembroRequest;
import com.yasmin.inscricao_eventos.dto.MembroResponse;
import com.yasmin.inscricao_eventos.exception.RecursoNaoEncontradoException;
import com.yasmin.inscricao_eventos.exception.RegraDeNegocioException;
import com.yasmin.inscricao_eventos.model.Evento;
import com.yasmin.inscricao_eventos.model.EventoMembro;
import com.yasmin.inscricao_eventos.model.PapelMembro;
import com.yasmin.inscricao_eventos.model.Usuario;
import com.yasmin.inscricao_eventos.repository.EquipeRepository;
import com.yasmin.inscricao_eventos.repository.EventoMembroRepository;
import com.yasmin.inscricao_eventos.repository.EventoRepository;
import com.yasmin.inscricao_eventos.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Equipe do evento: quem administra e quem opera. */
@Service
public class MembroService {

    private final EventoMembroRepository membros;
    private final EventoRepository eventos;
    private final UsuarioRepository usuarios;
    private final AutorizacaoService autorizacao;
    private final EquipeRepository equipes;

    public MembroService(EventoMembroRepository membros, EventoRepository eventos, UsuarioRepository usuarios,
                         AutorizacaoService autorizacao, EquipeRepository equipes) {
        this.equipes = equipes;
        this.membros = membros;
        this.eventos = eventos;
        this.usuarios = usuarios;
        this.autorizacao = autorizacao;
    }

    @Transactional(readOnly = true)
    public List<MembroResponse> listar(Integer eventoId) {
        autorizacao.exigirMembro(eventoId);
        return membros.listarPorEvento(eventoId).stream().map(MembroResponse::de).toList();
    }

    /** Adiciona alguém que já tem conta, ou muda o papel de quem já é da equipe. */
    @Transactional
    public MembroResponse adicionar(Integer eventoId, MembroRequest pedido) {
        autorizacao.exigirAdmin(eventoId);
        Evento evento = eventos.findById(eventoId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado"));
        Usuario usuario = usuarios.findByEmailIgnoreCase(pedido.email().trim())
            .orElseThrow(() -> new RecursoNaoEncontradoException(
                "Nenhuma conta com este email. Peça para a pessoa se cadastrar primeiro."));
        EventoMembro membro = membros.findByEventoIdAndUsuarioId(eventoId, usuario.getId())
            .orElse(null);
        if (membro == null) {
            membro = membros.save(new EventoMembro(evento, usuario, pedido.papel()));
        } else {
            garantirQueSobraUmAdmin(membro, pedido.papel());
            membro.setPapel(pedido.papel());
        }
        return MembroResponse.de(membro);
    }

    @Transactional
    public void remover(Integer eventoId, Integer usuarioId) {
        autorizacao.exigirAdmin(eventoId);
        EventoMembro membro = membros.findByEventoIdAndUsuarioId(eventoId, usuarioId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Esta pessoa não faz parte da equipe do evento"));
        garantirQueSobraUmAdmin(membro, null);
        equipes.removerDasEquipes(eventoId, usuarioId);
        membros.delete(membro);
    }

    private void garantirQueSobraUmAdmin(EventoMembro membro, PapelMembro novoPapel) {
        boolean deixaDeSerAdmin = membro.getPapel() == PapelMembro.ADMIN && novoPapel != PapelMembro.ADMIN;
        if (deixaDeSerAdmin && membros.countByEventoIdAndPapel(membro.getEvento().getId(), PapelMembro.ADMIN) <= 1) {
            throw new RegraDeNegocioException("O evento precisa de pelo menos um administrador");
        }
    }
}
