package com.yasmin.inscricao_eventos.service;

import com.yasmin.inscricao_eventos.dto.EdicaoInscricaoRequest;
import com.yasmin.inscricao_eventos.dto.FiltroInscritos;
import com.yasmin.inscricao_eventos.dto.InscricaoRequest;
import com.yasmin.inscricao_eventos.dto.PaginaResponse;
import com.yasmin.inscricao_eventos.dto.InscricaoResponse;
import com.yasmin.inscricao_eventos.dto.InscritoResponse;
import com.yasmin.inscricao_eventos.dto.RespostaResponse;
import com.yasmin.inscricao_eventos.exception.AcessoNegadoException;
import com.yasmin.inscricao_eventos.exception.DadoInvalidoException;
import com.yasmin.inscricao_eventos.exception.RecursoNaoEncontradoException;
import com.yasmin.inscricao_eventos.exception.RegraDeNegocioException;
import com.yasmin.inscricao_eventos.model.CriterioPersonalizado;
import com.yasmin.inscricao_eventos.model.Evento;
import com.yasmin.inscricao_eventos.model.Inscricao;
import com.yasmin.inscricao_eventos.model.RespostaCriterio;
import com.yasmin.inscricao_eventos.model.StatusEvento;
import com.yasmin.inscricao_eventos.model.Usuario;
import com.yasmin.inscricao_eventos.repository.CriterioPersonalizadoRepository;
import com.yasmin.inscricao_eventos.repository.EventoRepository;
import com.yasmin.inscricao_eventos.repository.InscricaoRepository;
import com.yasmin.inscricao_eventos.repository.RespostaCriterioRepository;
import com.yasmin.inscricao_eventos.util.Documentos;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class InscricaoService {

    /** RN05: cancelamento permitido até 2h antes do início. */
    static final Duration PRAZO_CANCELAMENTO = Duration.ofHours(2);

    private final InscricaoRepository inscricoes;
    private final EventoRepository eventos;
    private final CriterioPersonalizadoRepository criterios;
    private final RespostaCriterioRepository respostas;
    private final AutorizacaoService autorizacao;
    private final Clock relogio;

    public InscricaoService(InscricaoRepository inscricoes, EventoRepository eventos,
                            CriterioPersonalizadoRepository criterios, RespostaCriterioRepository respostas,
                            AutorizacaoService autorizacao, Clock relogio) {
        this.inscricoes = inscricoes;
        this.eventos = eventos;
        this.criterios = criterios;
        this.respostas = respostas;
        this.autorizacao = autorizacao;
        this.relogio = relogio;
    }

    private LocalDateTime agora() {
        return LocalDateTime.now(relogio);
    }

    /**
     * Inscreve o próprio usuário ou outra pessoa. O responsável é sempre quem está logado.
     * A linha do evento fica travada durante a transação: duas pessoas não levam a mesma última vaga.
     */
    @Transactional
    public InscricaoResponse inscrever(Integer eventoId, InscricaoRequest pedido) {
        Usuario responsavel = autorizacao.usuarioAtual();
        Evento evento = eventos.buscarParaAtualizar(eventoId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado"));

        LocalDateTime agora = agora();
        StatusEvento status = evento.calcularStatus(agora);
        if (status != StatusEvento.ABERTO) {
            throw new RegraDeNegocioException(motivoInscricaoFechada(status));
        }

        if (!Documentos.cpfValido(pedido.cpfParticipante())) {
            throw new DadoInvalidoException("CPF do participante inválido");
        }
        String cpf = Documentos.formatarCpf(pedido.cpfParticipante());
        String telefone = pedido.telefoneParticipante();
        if (telefone != null && !telefone.isBlank()) {
            if (!Documentos.telefoneValido(telefone)) {
                throw new DadoInvalidoException("Telefone do participante inválido: use DDD + 9 dígitos");
            }
            telefone = Documentos.formatarTelefone(telefone);
        } else {
            telefone = null;
        }

        if (inscricoes.existsByCpfParticipanteAndEventoIdAndStatus(cpf, eventoId, Inscricao.ATIVA)) {
            throw new RegraDeNegocioException("Este CPF já está inscrito neste evento");
        }

        Map<CriterioPersonalizado, String> respostasValidas = validarRespostas(eventoId, pedido.respostas());

        Inscricao inscricao = new Inscricao();
        inscricao.setResponsavel(responsavel);
        inscricao.setEvento(evento);
        inscricao.setNomeParticipante(pedido.nomeParticipante().trim());
        inscricao.setCpfParticipante(cpf);
        inscricao.setTelefoneParticipante(telefone);
        inscricoes.save(inscricao);

        respostasValidas.forEach((criterio, valor) -> respostas.save(new RespostaCriterio(inscricao, criterio, valor)));

        evento.setVagasOcupadas(evento.getVagasOcupadas() + 1);
        return InscricaoResponse.de(inscricao, podeCancelar(inscricao, agora), agora);
    }

    /** Toda pergunta precisa ser deste evento; obrigatórias precisam de resposta. */
    private Map<CriterioPersonalizado, String> validarRespostas(Integer eventoId, List<InscricaoRequest.Resposta> enviadas) {
        Map<Integer, CriterioPersonalizado> doEvento = criterios.findByEventoIdOrderById(eventoId).stream()
            .collect(Collectors.toMap(CriterioPersonalizado::getId, Function.identity()));
        Map<CriterioPersonalizado, String> validas = new LinkedHashMap<>();
        if (enviadas != null) {
            for (InscricaoRequest.Resposta resposta : enviadas) {
                CriterioPersonalizado criterio = doEvento.get(resposta.criterioId());
                if (criterio == null) {
                    throw new RegraDeNegocioException("Uma das perguntas não pertence a este evento");
                }
                String valor = resposta.valor() == null ? "" : resposta.valor().trim();
                if (!valor.isEmpty()) {
                    validas.put(criterio, valor);
                }
            }
        }
        for (CriterioPersonalizado criterio : doEvento.values()) {
            if (criterio.isObrigatorio() && !validas.containsKey(criterio)) {
                throw new RegraDeNegocioException("Responda a pergunta obrigatória: \"" + criterio.getCampo() + "\"");
            }
        }
        return validas;
    }

    private static String motivoInscricaoFechada(StatusEvento status) {
        return switch (status) {
            case INSCRICOES_EM_BREVE -> "As inscrições para este evento ainda não abriram";
            case ESGOTADO -> "As vagas deste evento se esgotaram";
            case INSCRICOES_ENCERRADAS -> "O período de inscrições deste evento terminou";
            case EM_ANDAMENTO, ENCERRADO -> "Este evento já começou; não é possível se inscrever";
            case CANCELADO -> "Este evento foi cancelado";
            case ABERTO -> "Inscrições abertas";
        };
    }

    private boolean podeCancelar(Inscricao inscricao, LocalDateTime agora) {
        return inscricao.isAtiva()
            && !inscricao.getEvento().isCancelado()
            && agora.isBefore(inscricao.getEvento().getDataInicio().minus(PRAZO_CANCELAMENTO));
    }

    /** Inscrições feitas pela conta logada (dela mesma e de outras pessoas). */
    @Transactional(readOnly = true)
    public List<InscricaoResponse> minhas() {
        Integer usuarioId = autorizacao.usuarioAtual().getId();
        LocalDateTime agora = agora();
        return inscricoes.listarPorResponsavel(usuarioId).stream()
            .map(i -> InscricaoResponse.de(i, podeCancelar(i, agora), agora))
            .toList();
    }

    /** Responsável pela inscrição ou equipe do evento. */
    private Inscricao buscarComAcesso(Integer id) {
        Inscricao inscricao = inscricoes.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Inscrição não encontrada"));
        Integer usuarioId = autorizacao.usuarioAtual().getId();
        if (!inscricao.getResponsavel().getId().equals(usuarioId)) {
            autorizacao.exigirMembro(inscricao.getEvento().getId());
        }
        return inscricao;
    }

    @Transactional(readOnly = true)
    public InscricaoResponse detalhe(Integer id) {
        Inscricao inscricao = buscarComAcesso(id);
        LocalDateTime agora = agora();
        return InscricaoResponse.de(inscricao, podeCancelar(inscricao, agora), agora);
    }

    @Transactional(readOnly = true)
    public List<RespostaResponse> respostasDa(Integer id) {
        buscarComAcesso(id);
        return respostas.listarPorInscricao(id).stream().map(RespostaResponse::de).toList();
    }

    /** Só quem fez a inscrição pode cancelá-la, até 2h antes do início (libera a vaga). */
    @Transactional
    public InscricaoResponse cancelar(Integer id) {
        // Trava o evento antes de ler a inscrição: dois cancelamentos simultâneos da mesma
        // inscrição passam um de cada vez, e o segundo já vê "cancelada".
        Integer eventoId = inscricoes.eventoDaInscricao(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Inscrição não encontrada"));
        Evento evento = eventos.buscarParaAtualizar(eventoId).orElseThrow();
        Inscricao inscricao = inscricoes.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Inscrição não encontrada"));
        if (!inscricao.getResponsavel().getId().equals(autorizacao.usuarioAtual().getId())) {
            throw new AcessoNegadoException("Só quem fez a inscrição pode cancelá-la");
        }
        if (!inscricao.isAtiva()) {
            throw new RegraDeNegocioException("Esta inscrição já está cancelada");
        }
        LocalDateTime agora = agora();
        if (!agora.isBefore(evento.getDataInicio().minus(PRAZO_CANCELAMENTO))) {
            throw new RegraDeNegocioException("O cancelamento só é permitido até 2h antes do início do evento");
        }
        inscricao.setStatus(Inscricao.CANCELADA);
        evento.setVagasOcupadas(Math.max(0, evento.getVagasOcupadas() - 1));
        return InscricaoResponse.de(inscricao, false, agora);
    }

    /** Planilha de inscritos (RF13 + RF14): filtro, ordenação e paginação feitos no banco. */
    @Transactional(readOnly = true)
    public PaginaResponse<InscritoResponse> doEvento(Integer eventoId, FiltroInscritos filtro, int pagina, int tamanho) {
        autorizacao.exigirMembro(eventoId);
        exigirEvento(eventoId);
        int porPagina = Math.max(1, Math.min(tamanho, 200));
        Page<Inscricao> resultado = inscricoes.findAll(PlanilhaDeInscritos.filtro(eventoId, filtro),
            PageRequest.of(Math.max(0, pagina), porPagina, PlanilhaDeInscritos.ordem(filtro)));
        return new PaginaResponse<>(comRespostas(resultado.getContent()), resultado.getTotalElements(),
            resultado.getNumber(), resultado.getSize(), resultado.getTotalPages());
    }

    /** Todos os inscritos que passam no filtro, na mesma ordem da tela, para exportar. */
    @Transactional(readOnly = true)
    public List<InscritoResponse> paraExportar(Integer eventoId, FiltroInscritos filtro) {
        autorizacao.exigirMembro(eventoId);
        exigirEvento(eventoId);
        return comRespostas(inscricoes.findAll(PlanilhaDeInscritos.filtro(eventoId, filtro), PlanilhaDeInscritos.ordem(filtro)));
    }

    private void exigirEvento(Integer eventoId) {
        if (!eventos.existsById(eventoId)) {
            throw new RecursoNaoEncontradoException("Evento não encontrado");
        }
    }

    private List<InscritoResponse> comRespostas(List<Inscricao> lista) {
        Map<Integer, Map<Integer, String>> porInscricao = new HashMap<>();
        if (!lista.isEmpty()) {
            for (RespostaCriterio r : respostas.listarPorInscricoes(lista.stream().map(Inscricao::getId).toList())) {
                porInscricao.computeIfAbsent(r.getInscricao().getId(), k -> new HashMap<>())
                    .put(r.getCriterioPersonalizado().getId(), r.getValor());
            }
        }
        return lista.stream().map(i -> InscritoResponse.de(i, porInscricao.getOrDefault(i.getId(), Map.of()))).toList();
    }

    /**
     * Administração do evento cancela uma inscrição ativa, sem o prazo de 2h do participante, até o fim do evento.
     * Libera a vaga. Trava o evento como no cancelamento pelo participante.
     */
    @Transactional
    public InscricaoResponse cancelarPelaEquipe(Integer eventoId, Integer inscricaoId, String motivo) {
        autorizacao.exigirAdmin(eventoId);
        Evento evento = eventos.buscarParaAtualizar(eventoId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado"));
        Inscricao inscricao = inscricoes.findById(inscricaoId)
            .filter(i -> i.getEvento().getId().equals(eventoId))
            .orElseThrow(() -> new RecursoNaoEncontradoException("Inscrição não encontrada neste evento"));
        if (!inscricao.isAtiva()) {
            throw new RegraDeNegocioException("Esta inscrição já está cancelada");
        }
        LocalDateTime agora = agora();
        if (agora.isAfter(evento.getDataFim())) {
            throw new RegraDeNegocioException("O evento já terminou");
        }
        inscricao.setStatus(Inscricao.CANCELADA);
        inscricao.setMotivoCancelamento(motivo.trim());
        evento.setVagasOcupadas(Math.max(0, evento.getVagasOcupadas() - 1));
        return InscricaoResponse.de(inscricao, false, agora);
    }

    /** Administração do evento corrige os dados de um inscrito (nome, CPF, celular, respostas). */
    @Transactional
    public InscritoResponse editarPelaEquipe(Integer eventoId, Integer inscricaoId, EdicaoInscricaoRequest pedido) {
        autorizacao.exigirAdmin(eventoId);
        Inscricao inscricao = inscricoes.findById(inscricaoId)
            .filter(i -> i.getEvento().getId().equals(eventoId))
            .orElseThrow(() -> new RecursoNaoEncontradoException("Inscrição não encontrada neste evento"));
        if (!Documentos.cpfValido(pedido.cpfParticipante())) {
            throw new DadoInvalidoException("CPF do participante inválido");
        }
        String cpf = Documentos.formatarCpf(pedido.cpfParticipante());
        if (inscricao.isAtiva() && inscricoes.existsByCpfParticipanteAndEventoIdAndStatusAndIdNot(cpf, eventoId, Inscricao.ATIVA, inscricaoId)) {
            throw new RegraDeNegocioException("Este CPF já está inscrito neste evento");
        }
        String telefone = pedido.telefoneParticipante();
        if (telefone != null && !telefone.isBlank()) {
            if (!Documentos.telefoneValido(telefone)) {
                throw new DadoInvalidoException("Telefone do participante inválido: use DDD + 9 dígitos");
            }
            telefone = Documentos.formatarTelefone(telefone);
        } else {
            telefone = null;
        }
        Map<CriterioPersonalizado, String> novas = validarRespostas(eventoId, pedido.respostas());

        inscricao.setNomeParticipante(pedido.nomeParticipante().trim());
        inscricao.setCpfParticipante(cpf);
        inscricao.setTelefoneParticipante(telefone);
        respostas.apagarDaInscricao(inscricaoId);
        respostas.flush();
        novas.forEach((criterio, valor) -> respostas.save(new RespostaCriterio(inscricao, criterio, valor)));

        Map<Integer, String> mapa = new HashMap<>();
        novas.forEach((c, v) -> mapa.put(c.getId(), v));
        return InscritoResponse.de(inscricao, mapa);
    }
}
