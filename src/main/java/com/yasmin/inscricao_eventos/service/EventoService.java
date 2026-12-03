package com.yasmin.inscricao_eventos.service;

import com.yasmin.inscricao_eventos.dto.EventoDoMembroResponse;
import com.yasmin.inscricao_eventos.dto.EventoRequest;
import com.yasmin.inscricao_eventos.dto.EventoResponse;
import com.yasmin.inscricao_eventos.exception.RecursoNaoEncontradoException;
import com.yasmin.inscricao_eventos.exception.RegraDeNegocioException;
import com.yasmin.inscricao_eventos.model.Evento;
import com.yasmin.inscricao_eventos.model.EventoMembro;
import com.yasmin.inscricao_eventos.model.PapelMembro;
import com.yasmin.inscricao_eventos.model.Usuario;
import com.yasmin.inscricao_eventos.repository.EventoMembroRepository;
import com.yasmin.inscricao_eventos.repository.EventoRepository;
import com.yasmin.inscricao_eventos.repository.InscricaoRepository;
import com.yasmin.inscricao_eventos.util.Documentos;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class EventoService {

    private final EventoRepository eventos;
    private final EventoMembroRepository membros;
    private final InscricaoRepository inscricoes;
    private final AutorizacaoService autorizacao;
    private final Clock relogio;

    public EventoService(EventoRepository eventos, EventoMembroRepository membros, InscricaoRepository inscricoes,
                         AutorizacaoService autorizacao, Clock relogio) {
        this.eventos = eventos;
        this.membros = membros;
        this.inscricoes = inscricoes;
        this.autorizacao = autorizacao;
        this.relogio = relogio;
    }

    private LocalDateTime agora() {
        return LocalDateTime.now(relogio);
    }

    Evento buscar(Integer id) {
        return eventos.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado"));
    }

    /** Mural público: eventos não cancelados, do mais próximo ao mais distante. */
    @Transactional(readOnly = true)
    public List<EventoResponse> listarPublicos() {
        LocalDateTime agora = agora();
        return eventos.findByCanceladoEmIsNullOrderByDataInicioAsc().stream()
            .map(e -> EventoResponse.de(e, agora))
            .toList();
    }

    @Transactional(readOnly = true)
    public EventoResponse porId(Integer id) {
        return EventoResponse.de(buscar(id), agora());
    }

    @Transactional(readOnly = true)
    public EventoResponse porSlug(String slug) {
        Evento evento = eventos.findBySlug(slug)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado"));
        return EventoResponse.de(evento, agora());
    }

    /** Eventos em que o usuário atual faz parte da equipe. */
    @Transactional(readOnly = true)
    public List<EventoDoMembroResponse> meus() {
        Usuario usuario = autorizacao.usuarioAtual();
        LocalDateTime agora = agora();
        if (usuario.isAdmin()) {
            return eventos.findAll().stream()
                .sorted((a, b) -> b.getDataInicio().compareTo(a.getDataInicio()))
                .map(e -> new EventoDoMembroResponse(EventoResponse.de(e, agora), PapelMembro.ADMIN))
                .toList();
        }
        return membros.listarPorUsuario(usuario.getId()).stream()
            .map(m -> new EventoDoMembroResponse(EventoResponse.de(m.getEvento(), agora), m.getPapel()))
            .toList();
    }

    /** Quem cria o evento vira automaticamente administrador dele. */
    @Transactional
    public EventoResponse criar(EventoRequest pedido) {
        Usuario criador = autorizacao.exigirQuePodeCriarEventos();
        Evento evento = new Evento();
        evento.setOrganizador(criador);
        evento.setSlug(definirSlug(pedido, null));
        aplicar(evento, pedido);
        eventos.save(evento);
        membros.save(new EventoMembro(evento, criador, PapelMembro.ADMIN));
        return EventoResponse.de(evento, agora());
    }

    @Transactional
    public EventoResponse atualizar(Integer id, EventoRequest pedido) {
        autorizacao.exigirAdmin(id);
        Evento evento = eventos.buscarParaAtualizar(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado"));
        if (evento.isCancelado()) {
            throw new RegraDeNegocioException("Eventos cancelados não podem ser editados");
        }
        if (pedido.vagasTotais() < evento.getVagasOcupadas()) {
            throw new RegraDeNegocioException("O evento já tem " + evento.getVagasOcupadas()
                + " inscrições ativas; o total de vagas não pode ser menor que isso");
        }
        if (pedido.slug() != null && !pedido.slug().isBlank()) {
            evento.setSlug(definirSlug(pedido, id));
        }
        aplicar(evento, pedido);
        return EventoResponse.de(evento, agora());
    }

    /** RN07: cancelar o evento cancela, na mesma transação, todas as inscrições ativas. */
    @Transactional
    public EventoResponse cancelar(Integer id) {
        autorizacao.exigirAdmin(id);
        Evento evento = eventos.buscarParaAtualizar(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado"));
        if (evento.isCancelado()) {
            throw new RegraDeNegocioException("Este evento já está cancelado");
        }
        evento.setCanceladoEm(agora());
        inscricoes.cancelarTodasDoEvento(id);
        evento.setVagasOcupadas(0);
        return EventoResponse.de(evento, agora());
    }

    private void aplicar(Evento evento, EventoRequest pedido) {
        evento.setTitulo(pedido.titulo().trim());
        evento.setDescricao(vazioParaNulo(pedido.descricao()));
        evento.setDataInicio(pedido.dataInicio());
        evento.setDataFim(pedido.dataFim());
        evento.setLocalNome(vazioParaNulo(pedido.localNome()));
        evento.setLocalEndereco(vazioParaNulo(pedido.localEndereco()));
        evento.setCapaUrl(vazioParaNulo(pedido.capaUrl()));
        evento.setCorDestaque(pedido.corDestaque() == null || pedido.corDestaque().isBlank()
            ? null : pedido.corDestaque().toLowerCase());
        evento.setInscricoesInicio(pedido.inscricoesInicio());
        evento.setInscricoesFim(pedido.inscricoesFim());
        evento.setVagasTotais(pedido.vagasTotais());
    }

    /** Slug informado precisa estar livre; sem slug, gera um a partir do título. */
    private String definirSlug(EventoRequest pedido, Integer idAtual) {
        if (pedido.slug() != null && !pedido.slug().isBlank()) {
            boolean emUso = idAtual == null ? eventos.existsBySlug(pedido.slug())
                : eventos.existsBySlugAndIdNot(pedido.slug(), idAtual);
            if (emUso) {
                throw new RegraDeNegocioException("Já existe um evento com o endereço /" + pedido.slug());
            }
            return pedido.slug();
        }
        String base = Documentos.gerarSlug(pedido.titulo());
        String slug = base;
        for (int n = 2; eventos.existsBySlug(slug); n++) {
            slug = base + "-" + n;
        }
        return slug;
    }

    private static String vazioParaNulo(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
