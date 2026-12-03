package com.yasmin.inscricao_eventos.service;

import com.yasmin.inscricao_eventos.dto.CheckinRequest;
import com.yasmin.inscricao_eventos.dto.CheckinResponse;
import com.yasmin.inscricao_eventos.dto.PresencaResponse;
import com.yasmin.inscricao_eventos.exception.DadoInvalidoException;
import com.yasmin.inscricao_eventos.exception.RecursoNaoEncontradoException;
import com.yasmin.inscricao_eventos.exception.RegraDeNegocioException;
import com.yasmin.inscricao_eventos.model.Evento;
import com.yasmin.inscricao_eventos.model.Inscricao;
import com.yasmin.inscricao_eventos.repository.EventoRepository;
import com.yasmin.inscricao_eventos.repository.InscricaoRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Check-in na recepção: uma presença por inscrição por dia do evento. Feito pela equipe do evento. */
@Service
public class CheckinService {

    private final InscricaoRepository inscricoes;
    private final EventoRepository eventos;
    private final AutorizacaoService autorizacao;
    private final JdbcTemplate jdbc;
    private final Clock relogio;

    public CheckinService(InscricaoRepository inscricoes, EventoRepository eventos, AutorizacaoService autorizacao,
                          JdbcTemplate jdbc, Clock relogio) {
        this.inscricoes = inscricoes;
        this.eventos = eventos;
        this.autorizacao = autorizacao;
        this.jdbc = jdbc;
        this.relogio = relogio;
    }

    @Transactional
    public CheckinResponse registrar(Integer eventoId, CheckinRequest pedido) {
        autorizacao.exigirMembro(eventoId);
        if ((pedido.codigo() == null) == (pedido.inscricaoId() == null)) {
            throw new DadoInvalidoException("Informe o código do QR ou a inscrição");
        }
        // QR de outro evento cai aqui também: para a recepção, "não é deste evento" basta.
        Inscricao inscricao = (pedido.codigo() != null
                ? inscricoes.findByCodigoAndEventoId(pedido.codigo(), eventoId)
                : inscricoes.findByIdAndEventoId(pedido.inscricaoId(), eventoId))
            .orElseThrow(() -> new RecursoNaoEncontradoException("Inscrição não encontrada neste evento"));

        Evento evento = inscricao.getEvento();
        if (evento.isCancelado()) {
            throw new RegraDeNegocioException("Este evento foi cancelado");
        }
        if (!inscricao.isAtiva()) {
            throw new RegraDeNegocioException("Inscrição cancelada: " + inscricao.getNomeParticipante());
        }
        LocalDateTime agora = LocalDateTime.now(relogio);
        LocalDate hoje = agora.toLocalDate();
        if (hoje.isBefore(evento.getDataInicio().toLocalDate()) || hoje.isAfter(evento.getDataFim().toLocalDate())) {
            throw new RegraDeNegocioException("Hoje não é um dia do evento");
        }

        // ON CONFLICT: dois atendentes lendo o mesmo QR ao mesmo tempo resultam em uma presença só.
        int inseridas = jdbc.update("""
            INSERT INTO presenca (inscricao_id, dia, registrado_em, registrado_por) VALUES (?, ?, ?, ?)
            ON CONFLICT (inscricao_id, dia) DO NOTHING""",
            inscricao.getId(), hoje, agora, autorizacao.usuarioAtual().getId());
        LocalDateTime registradoEm = jdbc.queryForObject(
            "SELECT registrado_em FROM presenca WHERE inscricao_id = ? AND dia = ?",
            LocalDateTime.class, inscricao.getId(), hoje);
        return CheckinResponse.de(inscricao, hoje, registradoEm, inseridas == 0);
    }

    /** Corrige um check-in feito por engano. Sem dia informado, desfaz o de hoje. */
    @Transactional
    public void desfazer(Integer eventoId, Integer inscricaoId, LocalDate dia) {
        autorizacao.exigirMembro(eventoId);
        LocalDate alvo = dia != null ? dia : LocalDate.now(relogio);
        // o join com inscricao garante que a presença é deste evento
        int removidas = jdbc.update("""
            DELETE FROM presenca p USING inscricao i
            WHERE p.inscricao_id = i.id AND i.id = ? AND i.evento_id = ? AND p.dia = ?""",
            inscricaoId, eventoId, alvo);
        if (removidas == 0) {
            throw new RecursoNaoEncontradoException("Não há check-in desta inscrição nesse dia");
        }
    }

    /** Presentes por dia do evento (todos os dias, inclusive os sem ninguém), contra o total de inscrições ativas. */
    @Transactional(readOnly = true)
    public PresencaResponse resumo(Integer eventoId) {
        autorizacao.exigirMembro(eventoId);
        Evento evento = eventos.findById(eventoId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado"));
        Map<LocalDate, Integer> porDia = jdbc.query("""
            SELECT p.dia, count(*) AS presentes FROM presenca p JOIN inscricao i ON i.id = p.inscricao_id
            WHERE i.evento_id = ? GROUP BY p.dia""",
            (rs, n) -> Map.entry(rs.getObject("dia", LocalDate.class), rs.getInt("presentes")), eventoId)
            .stream().collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        Integer ativas = jdbc.queryForObject(
            "SELECT count(*) FROM inscricao WHERE evento_id = ? AND status = 'ativa'", Integer.class, eventoId);
        List<PresencaResponse.Dia> dias = evento.getDataInicio().toLocalDate()
            .datesUntil(evento.getDataFim().toLocalDate().plusDays(1))
            .map(d -> new PresencaResponse.Dia(d, porDia.getOrDefault(d, 0)))
            .toList();
        return new PresencaResponse(ativas, dias);
    }
}
