package com.yasmin.inscricao_eventos.controller;

import com.yasmin.inscricao_eventos.dto.SessaoRequest;
import com.yasmin.inscricao_eventos.dto.SessaoResponse;
import com.yasmin.inscricao_eventos.service.SessaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/eventos/{eventoId}/sessoes")
public class SessaoController {

    private final SessaoService sessoes;

    public SessaoController(SessaoService sessoes) {
        this.sessoes = sessoes;
    }

    /** Público: programação sem observações internas. */
    @GetMapping
    public List<SessaoResponse> publicas(@PathVariable Integer eventoId) {
        return sessoes.publicas(eventoId);
    }

    /** Equipe do evento: programação pública com observações internas e conflitos de sala. */
    @GetMapping("/equipe")
    public List<SessaoResponse> daEquipe(@PathVariable Integer eventoId) {
        return sessoes.daEquipe(eventoId, false);
    }

    /** Equipe do evento: programação interna (só a equipe vê; só a administração altera). */
    @GetMapping("/internas")
    public List<SessaoResponse> internas(@PathVariable Integer eventoId) {
        return sessoes.daEquipe(eventoId, true);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SessaoResponse criar(@PathVariable Integer eventoId, @Valid @RequestBody SessaoRequest pedido) {
        return sessoes.criar(eventoId, pedido);
    }

    @PutMapping("/{sessaoId}")
    public SessaoResponse atualizar(@PathVariable Integer eventoId, @PathVariable Integer sessaoId,
                                    @Valid @RequestBody SessaoRequest pedido) {
        return sessoes.atualizar(eventoId, sessaoId, pedido);
    }

    @DeleteMapping("/{sessaoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Integer eventoId, @PathVariable Integer sessaoId) {
        sessoes.remover(eventoId, sessaoId);
    }
}
