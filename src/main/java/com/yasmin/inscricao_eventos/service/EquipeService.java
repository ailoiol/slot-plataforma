package com.yasmin.inscricao_eventos.service;

import com.yasmin.inscricao_eventos.dto.*;
import com.yasmin.inscricao_eventos.exception.AcessoNegadoException;
import com.yasmin.inscricao_eventos.exception.DadoInvalidoException;
import com.yasmin.inscricao_eventos.exception.RecursoNaoEncontradoException;
import com.yasmin.inscricao_eventos.exception.RegraDeNegocioException;
import com.yasmin.inscricao_eventos.model.*;
import com.yasmin.inscricao_eventos.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;

/**
 * Equipes de trabalho de um evento e o quadro interno de cada uma (tarefas e ideias de conteúdo).
 * Toda a organização do evento lê; a administração gerencia as equipes; quadro: administração e membros da equipe.
 */
@Service
public class EquipeService {

    private final EquipeRepository equipes;
    private final EquipeNotaRepository notas;
    private final EventoRepository eventos;
    private final EventoMembroRepository membrosDoEvento;
    private final AutorizacaoService autorizacao;

    public EquipeService(EquipeRepository equipes, EquipeNotaRepository notas, EventoRepository eventos,
                         EventoMembroRepository membrosDoEvento, AutorizacaoService autorizacao) {
        this.equipes = equipes;
        this.notas = notas;
        this.eventos = eventos;
        this.membrosDoEvento = membrosDoEvento;
        this.autorizacao = autorizacao;
    }

    @Transactional(readOnly = true)
    public List<EquipeResponse> listar(Integer eventoId) {
        autorizacao.exigirMembro(eventoId);
        return equipes.findByEventoIdOrderByNome(eventoId).stream().map(EquipeResponse::de).toList();
    }

    @Transactional
    public EquipeResponse criar(Integer eventoId, EquipeRequest pedido) {
        autorizacao.exigirAdmin(eventoId);
        Evento evento = eventos.findById(eventoId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado"));
        Equipe equipe = new Equipe(evento);
        aplicar(equipe, eventoId, pedido);
        return EquipeResponse.de(equipes.save(equipe));
    }

    @Transactional
    public EquipeResponse atualizar(Integer eventoId, Integer equipeId, EquipeRequest pedido) {
        autorizacao.exigirAdmin(eventoId);
        Equipe equipe = buscar(eventoId, equipeId);
        aplicar(equipe, eventoId, pedido);
        return EquipeResponse.de(equipe);
    }

    @Transactional
    public void remover(Integer eventoId, Integer equipeId) {
        autorizacao.exigirAdmin(eventoId);
        equipes.delete(buscar(eventoId, equipeId));
    }

    /** Substitui os membros. Só entra quem já faz parte da organização do evento. */
    @Transactional
    public EquipeResponse definirMembros(Integer eventoId, Integer equipeId, EquipeMembrosRequest pedido) {
        autorizacao.exigirAdmin(eventoId);
        Equipe equipe = buscar(eventoId, equipeId);
        var novos = new LinkedHashSet<Usuario>();
        for (Integer usuarioId : new LinkedHashSet<>(pedido.usuarioIds())) {
            EventoMembro membro = membrosDoEvento.findByEventoIdAndUsuarioId(eventoId, usuarioId)
                .orElseThrow(() -> new DadoInvalidoException("Só pessoas da organização do evento podem entrar numa equipe"));
            novos.add(membro.getUsuario());
        }
        equipe.getMembros().clear();
        equipe.getMembros().addAll(novos);
        return EquipeResponse.de(equipe);
    }

    @Transactional(readOnly = true)
    public List<NotaResponse> notas(Integer eventoId, Integer equipeId) {
        autorizacao.exigirMembro(eventoId);
        buscar(eventoId, equipeId);
        return notas.findByEquipeIdOrderByCriadoEmAsc(equipeId).stream().map(NotaResponse::de).toList();
    }

    @Transactional
    public NotaResponse criarNota(Integer eventoId, Integer equipeId, NotaRequest pedido) {
        Equipe equipe = exigirEscritaNoQuadro(eventoId, equipeId);
        EquipeNota nota = new EquipeNota(equipe, autorizacao.usuarioAtual());
        aplicar(nota, pedido);
        return NotaResponse.de(notas.save(nota));
    }

    @Transactional
    public NotaResponse atualizarNota(Integer eventoId, Integer equipeId, Integer notaId, NotaRequest pedido) {
        exigirEscritaNoQuadro(eventoId, equipeId);
        EquipeNota nota = buscarNota(equipeId, notaId);
        aplicar(nota, pedido);
        return NotaResponse.de(nota);
    }

    @Transactional
    public void removerNota(Integer eventoId, Integer equipeId, Integer notaId) {
        exigirEscritaNoQuadro(eventoId, equipeId);
        notas.delete(buscarNota(equipeId, notaId));
    }

    private Equipe exigirEscritaNoQuadro(Integer eventoId, Integer equipeId) {
        PapelMembro papel = autorizacao.papelNoEvento(eventoId)
            .orElseThrow(() -> new AcessoNegadoException("Você não faz parte da equipe deste evento"));
        Equipe equipe = buscar(eventoId, equipeId);
        if (papel != PapelMembro.ADMIN && !equipe.temMembro(autorizacao.usuarioAtual().getId())) {
            throw new AcessoNegadoException("Só a administração do evento e os membros desta equipe podem escrever aqui");
        }
        return equipe;
    }

    private Equipe buscar(Integer eventoId, Integer equipeId) {
        return equipes.findByIdAndEventoId(equipeId, eventoId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Equipe não encontrada neste evento"));
    }

    private EquipeNota buscarNota(Integer equipeId, Integer notaId) {
        return notas.findByIdAndEquipeId(notaId, equipeId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Item não encontrado nesta equipe"));
    }

    private void aplicar(Equipe equipe, Integer eventoId, EquipeRequest pedido) {
        String nome = pedido.nome().trim();
        if (equipes.existsByEventoIdAndNomeIgnoreCaseAndIdNot(eventoId, nome, equipe.getId() == null ? -1 : equipe.getId())) {
            throw new RegraDeNegocioException("Já existe uma equipe com este nome no evento");
        }
        equipe.setNome(nome);
        equipe.setDescricao(pedido.descricao() == null || pedido.descricao().isBlank() ? null : pedido.descricao().trim());
    }

    private static void aplicar(EquipeNota nota, NotaRequest pedido) {
        nota.setTipo(pedido.tipo());
        nota.setTexto(pedido.texto().trim());
        nota.setConcluida(Boolean.TRUE.equals(pedido.concluida()));
    }
}
