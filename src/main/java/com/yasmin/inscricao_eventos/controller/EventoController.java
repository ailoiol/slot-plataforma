package com.yasmin.inscricao_eventos.controller;

import com.yasmin.inscricao_eventos.dto.*;
import com.yasmin.inscricao_eventos.service.CriterioService;
import com.yasmin.inscricao_eventos.service.ExportacaoService;
import com.yasmin.inscricao_eventos.service.EventoService;
import com.yasmin.inscricao_eventos.service.InscricaoService;
import com.yasmin.inscricao_eventos.service.MembroService;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Tudo que pertence a um evento fica sob /eventos/{id}: dados, equipe, perguntas e inscritos.
 * Rotas de leitura pública: listagem, detalhe (por id ou slug) e perguntas do formulário.
 */
@RestController
@RequestMapping("/eventos")
public class EventoController {

    private final EventoService eventos;
    private final MembroService membros;
    private final CriterioService criterios;
    private final InscricaoService inscricoes;
    private final ExportacaoService exportacao;

    public EventoController(EventoService eventos, MembroService membros, CriterioService criterios,
                            InscricaoService inscricoes, ExportacaoService exportacao) {
        this.eventos = eventos;
        this.membros = membros;
        this.criterios = criterios;
        this.inscricoes = inscricoes;
        this.exportacao = exportacao;
    }

    // --- Evento --------------------------------------------------------------

    @GetMapping
    public List<EventoResponse> listar() {
        return eventos.listarPublicos();
    }

    @GetMapping("/meus")
    public List<EventoDoMembroResponse> meus() {
        return eventos.meus();
    }

    @GetMapping("/{id}")
    public EventoResponse porId(@PathVariable Integer id) {
        return eventos.porId(id);
    }

    @GetMapping("/slug/{slug}")
    public EventoResponse porSlug(@PathVariable String slug) {
        return eventos.porSlug(slug);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EventoResponse criar(@Valid @RequestBody EventoRequest pedido) {
        return eventos.criar(pedido);
    }

    @PutMapping("/{id}")
    public EventoResponse atualizar(@PathVariable Integer id, @Valid @RequestBody EventoRequest pedido) {
        return eventos.atualizar(id, pedido);
    }

    @PostMapping("/{id}/cancelar")
    public EventoResponse cancelar(@PathVariable Integer id) {
        return eventos.cancelar(id);
    }

    // --- Equipe ----------------------------------------------------------------

    @GetMapping("/{id}/membros")
    public List<MembroResponse> listarMembros(@PathVariable Integer id) {
        return membros.listar(id);
    }

    @PostMapping("/{id}/membros")
    public MembroResponse adicionarMembro(@PathVariable Integer id, @Valid @RequestBody MembroRequest pedido) {
        return membros.adicionar(id, pedido);
    }

    @DeleteMapping("/{id}/membros/{usuarioId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerMembro(@PathVariable Integer id, @PathVariable Integer usuarioId) {
        membros.remover(id, usuarioId);
    }

    // --- Perguntas do formulário ---------------------------------------------

    @GetMapping("/{id}/criterios")
    public List<CriterioResponse> listarCriterios(@PathVariable Integer id) {
        return criterios.listar(id);
    }

    @PostMapping("/{id}/criterios")
    @ResponseStatus(HttpStatus.CREATED)
    public CriterioResponse criarCriterio(@PathVariable Integer id, @Valid @RequestBody CriterioRequest pedido) {
        return criterios.criar(id, pedido);
    }

    @PutMapping("/{id}/criterios/{criterioId}")
    public CriterioResponse atualizarCriterio(@PathVariable Integer id, @PathVariable Integer criterioId,
                                              @Valid @RequestBody CriterioRequest pedido) {
        return criterios.atualizar(id, criterioId, pedido);
    }

    @DeleteMapping("/{id}/criterios/{criterioId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerCriterio(@PathVariable Integer id, @PathVariable Integer criterioId) {
        criterios.remover(id, criterioId);
    }

    // --- Inscrições ------------------------------------------------------------

    @PostMapping("/{id}/inscricoes")
    @ResponseStatus(HttpStatus.CREATED)
    public InscricaoResponse inscrever(@PathVariable Integer id, @Valid @RequestBody InscricaoRequest pedido) {
        return inscricoes.inscrever(id, pedido);
    }

    /** Planilha de inscritos da equipe: ?busca=&status=&ordenar=&direcao=&pagina=&tamanho= */
    @GetMapping("/{id}/inscricoes")
    public PaginaResponse<InscritoResponse> inscritos(@PathVariable Integer id,
                                                      @RequestParam(required = false) String busca,
                                                      @RequestParam(required = false) String status,
                                                      @RequestParam(required = false) String ordenar,
                                                      @RequestParam(required = false) String direcao,
                                                      @RequestParam(defaultValue = "0") int pagina,
                                                      @RequestParam(defaultValue = "50") int tamanho) {
        return inscricoes.doEvento(id, new FiltroInscritos(busca, status, ordenar, direcao), pagina, tamanho);
    }

    /** Exporta os inscritos que passam no filtro, em CSV ou XLSX. */
    @GetMapping("/{id}/inscricoes/exportar")
    public ResponseEntity<byte[]> exportar(@PathVariable Integer id,
                                           @RequestParam(defaultValue = "csv") String formato,
                                           @RequestParam(required = false) String busca,
                                           @RequestParam(required = false) String status,
                                           @RequestParam(required = false) String ordenar,
                                           @RequestParam(required = false) String direcao) {
        var lista = inscricoes.paraExportar(id, new FiltroInscritos(busca, status, ordenar, direcao));
        var evento = eventos.porId(id);
        var perguntas = criterios.entidades(id);
        boolean xlsx = "xlsx".equalsIgnoreCase(formato);
        byte[] arquivo = xlsx ? exportacao.xlsx(lista, perguntas, evento.titulo()) : exportacao.csv(lista, perguntas);
        String nome = "inscritos-" + evento.slug() + (xlsx ? ".xlsx" : ".csv");
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(nome).build().toString())
            .contentType(xlsx
                ? MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                : new MediaType("text", "csv", java.nio.charset.StandardCharsets.UTF_8))
            .body(arquivo);
    }

    /** Administração do evento: cancela uma inscrição confirmada, com motivo. */
    @PostMapping("/{id}/inscricoes/{inscricaoId}/cancelar")
    public InscricaoResponse cancelarInscricao(@PathVariable Integer id, @PathVariable Integer inscricaoId,
            @Valid @RequestBody CancelamentoRequest pedido) {
        return inscricoes.cancelarPelaEquipe(id, inscricaoId, pedido.motivo());
    }

    @PutMapping("/{id}/inscricoes/{inscricaoId}")
    public InscritoResponse editarInscrito(@PathVariable Integer id, @PathVariable Integer inscricaoId,
                                           @Valid @RequestBody EdicaoInscricaoRequest pedido) {
        return inscricoes.editarPelaEquipe(id, inscricaoId, pedido);
    }
}
