package com.yasmin.inscricao_eventos.service;

import com.yasmin.inscricao_eventos.dto.CriterioRequest;
import com.yasmin.inscricao_eventos.dto.CriterioResponse;
import com.yasmin.inscricao_eventos.exception.RecursoNaoEncontradoException;
import com.yasmin.inscricao_eventos.exception.RegraDeNegocioException;
import com.yasmin.inscricao_eventos.model.CriterioPersonalizado;
import com.yasmin.inscricao_eventos.repository.CriterioPersonalizadoRepository;
import com.yasmin.inscricao_eventos.repository.EventoRepository;
import com.yasmin.inscricao_eventos.repository.RespostaCriterioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Perguntas extras do formulário de inscrição de cada evento. */
@Service
public class CriterioService {

    private final CriterioPersonalizadoRepository criterios;
    private final RespostaCriterioRepository respostas;
    private final EventoRepository eventos;
    private final AutorizacaoService autorizacao;

    public CriterioService(CriterioPersonalizadoRepository criterios, RespostaCriterioRepository respostas,
                           EventoRepository eventos, AutorizacaoService autorizacao) {
        this.criterios = criterios;
        this.respostas = respostas;
        this.eventos = eventos;
        this.autorizacao = autorizacao;
    }

    @Transactional(readOnly = true)
    public List<CriterioResponse> listar(Integer eventoId) {
        return criterios.findByEventoIdOrderById(eventoId).stream().map(CriterioResponse::de).toList();
    }

    /** Perguntas do evento (entidades), na ordem de criação; usado na exportação. */
    @Transactional(readOnly = true)
    public List<CriterioPersonalizado> entidades(Integer eventoId) {
        return criterios.findByEventoIdOrderById(eventoId);
    }

    @Transactional
    public CriterioResponse criar(Integer eventoId, CriterioRequest pedido) {
        autorizacao.exigirAdmin(eventoId);
        CriterioPersonalizado criterio = new CriterioPersonalizado();
        criterio.setEvento(eventos.findById(eventoId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado")));
        criterio.setCampo(pedido.campo().trim());
        criterio.setObrigatorio(pedido.obrigatorio());
        return CriterioResponse.de(criterios.save(criterio));
    }

    @Transactional
    public CriterioResponse atualizar(Integer eventoId, Integer criterioId, CriterioRequest pedido) {
        autorizacao.exigirAdmin(eventoId);
        CriterioPersonalizado criterio = buscar(eventoId, criterioId);
        criterio.setCampo(pedido.campo().trim());
        criterio.setObrigatorio(pedido.obrigatorio());
        return CriterioResponse.de(criterio);
    }

    /** Pergunta que já tem respostas não é apagada, para não perder dados de inscritos. */
    @Transactional
    public void remover(Integer eventoId, Integer criterioId) {
        autorizacao.exigirAdmin(eventoId);
        CriterioPersonalizado criterio = buscar(eventoId, criterioId);
        if (respostas.existsByCriterioPersonalizadoId(criterioId)) {
            throw new RegraDeNegocioException("Esta pergunta já tem respostas de inscritos e não pode ser removida");
        }
        criterios.delete(criterio);
    }

    private CriterioPersonalizado buscar(Integer eventoId, Integer criterioId) {
        return criterios.findByIdAndEventoId(criterioId, eventoId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Pergunta não encontrada neste evento"));
    }
}
