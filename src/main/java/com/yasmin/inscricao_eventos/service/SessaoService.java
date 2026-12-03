package com.yasmin.inscricao_eventos.service;

import com.yasmin.inscricao_eventos.dto.SessaoRequest;
import com.yasmin.inscricao_eventos.dto.SessaoResponse;
import com.yasmin.inscricao_eventos.exception.RecursoNaoEncontradoException;
import com.yasmin.inscricao_eventos.exception.RegraDeNegocioException;
import com.yasmin.inscricao_eventos.model.Evento;
import com.yasmin.inscricao_eventos.model.Sessao;
import com.yasmin.inscricao_eventos.repository.EventoRepository;
import com.yasmin.inscricao_eventos.repository.SessaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;

/** Programação do evento. Leitura pública; escrita só para administradores do evento. */
@Service
public class SessaoService {

    private final SessaoRepository sessoes;
    private final EventoRepository eventos;
    private final AutorizacaoService autorizacao;

    public SessaoService(SessaoRepository sessoes, EventoRepository eventos, AutorizacaoService autorizacao) {
        this.sessoes = sessoes;
        this.eventos = eventos;
        this.autorizacao = autorizacao;
    }

    @Transactional(readOnly = true)
    public List<SessaoResponse> publicas(Integer eventoId) {
        return sessoes.findByEventoIdAndInternaOrderByInicioAscLocalAsc(eventoId, false).stream()
            .map(SessaoResponse::publica).toList();
    }

    /**
     * Visão da equipe de uma das duas listas: a programação pública (interna=false) ou a interna.
     * Conflitos de sala são checados contra as duas listas: montagem e palestra na mesma sala também colidem.
     */
    @Transactional(readOnly = true)
    public List<SessaoResponse> daEquipe(Integer eventoId, boolean interna) {
        autorizacao.exigirMembro(eventoId);
        List<Sessao> todas = sessoes.findByEventoIdOrderByInicioAscLocalAsc(eventoId);
        return todas.stream()
            .filter(s -> s.isInterna() == interna)
            .map(s -> SessaoResponse.daEquipe(s, todas.stream().filter(s::conflitaCom).map(Sessao::getId).toList()))
            .toList();
    }

    @Transactional
    public SessaoResponse criar(Integer eventoId, SessaoRequest pedido) {
        autorizacao.exigirAdmin(eventoId);
        Evento evento = eventos.findById(eventoId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado"));
        Sessao sessao = new Sessao();
        sessao.setEvento(evento);
        sessao.setInterna(Boolean.TRUE.equals(pedido.interna()));
        aplicar(sessao, pedido, evento);
        sessoes.save(sessao);
        return comConflitos(sessao);
    }

    @Transactional
    public SessaoResponse atualizar(Integer eventoId, Integer sessaoId, SessaoRequest pedido) {
        autorizacao.exigirAdmin(eventoId);
        Sessao sessao = buscar(eventoId, sessaoId);
        aplicar(sessao, pedido, sessao.getEvento());
        return comConflitos(sessao);
    }

    @Transactional
    public void remover(Integer eventoId, Integer sessaoId) {
        autorizacao.exigirAdmin(eventoId);
        sessoes.delete(buscar(eventoId, sessaoId));
    }

    private Sessao buscar(Integer eventoId, Integer sessaoId) {
        return sessoes.findByIdAndEventoId(sessaoId, eventoId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Atividade não encontrada neste evento"));
    }

    /** Conflito de sala é aviso, não bloqueio: a equipe decide (ex.: abertura conjunta). */
    private SessaoResponse comConflitos(Sessao sessao) {
        List<Integer> conflitos = sessoes.findByEventoIdOrderByInicioAscLocalAsc(sessao.getEvento().getId()).stream()
            .filter(sessao::conflitaCom).map(Sessao::getId).toList();
        return SessaoResponse.daEquipe(sessao, conflitos);
    }

    private void aplicar(Sessao sessao, SessaoRequest pedido, Evento evento) {
        var primeiroDia = evento.getDataInicio().toLocalDate().atStartOfDay();
        var fimDoUltimoDia = evento.getDataFim().toLocalDate().atTime(LocalTime.MAX);
        // A programação interna pode cair fora dos dias do evento (montagem na véspera, desmontagem depois).
        if (!sessao.isInterna() && (pedido.inicio().isBefore(primeiroDia) || pedido.fim().isAfter(fimDoUltimoDia))) {
            throw new RegraDeNegocioException("A atividade precisa acontecer dentro dos dias do evento");
        }
        sessao.setTitulo(pedido.titulo().trim());
        sessao.setDescricao(vazioParaNulo(pedido.descricao()));
        sessao.setInicio(pedido.inicio());
        sessao.setFim(pedido.fim());
        sessao.setLocal(vazioParaNulo(pedido.local()));
        sessao.setCategoria(vazioParaNulo(pedido.categoria()));
        sessao.setResponsavel(vazioParaNulo(pedido.responsavel()));
        sessao.setPalestrantes(vazioParaNulo(pedido.palestrantes()));
        sessao.setObservacoesInternas(vazioParaNulo(pedido.observacoesInternas()));
    }

    private static String vazioParaNulo(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
