package com.yasmin.inscricao_eventos.controller;

import com.yasmin.inscricao_eventos.dto.*;
import com.yasmin.inscricao_eventos.service.EquipeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Equipes de trabalho do evento e o quadro de tarefas e ideias de cada uma. */
@RestController
@RequestMapping("/eventos/{eventoId}/equipes")
public class EquipeController {

    private final EquipeService equipes;

    public EquipeController(EquipeService equipes) {
        this.equipes = equipes;
    }

    @GetMapping
    public List<EquipeResponse> listar(@PathVariable Integer eventoId) {
        return equipes.listar(eventoId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EquipeResponse criar(@PathVariable Integer eventoId, @Valid @RequestBody EquipeRequest pedido) {
        return equipes.criar(eventoId, pedido);
    }

    @PutMapping("/{equipeId}")
    public EquipeResponse atualizar(@PathVariable Integer eventoId, @PathVariable Integer equipeId,
                                    @Valid @RequestBody EquipeRequest pedido) {
        return equipes.atualizar(eventoId, equipeId, pedido);
    }

    @DeleteMapping("/{equipeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Integer eventoId, @PathVariable Integer equipeId) {
        equipes.remover(eventoId, equipeId);
    }

    @PutMapping("/{equipeId}/membros")
    public EquipeResponse definirMembros(@PathVariable Integer eventoId, @PathVariable Integer equipeId,
                                         @Valid @RequestBody EquipeMembrosRequest pedido) {
        return equipes.definirMembros(eventoId, equipeId, pedido);
    }

    @GetMapping("/{equipeId}/notas")
    public List<NotaResponse> notas(@PathVariable Integer eventoId, @PathVariable Integer equipeId) {
        return equipes.notas(eventoId, equipeId);
    }

    @PostMapping("/{equipeId}/notas")
    @ResponseStatus(HttpStatus.CREATED)
    public NotaResponse criarNota(@PathVariable Integer eventoId, @PathVariable Integer equipeId,
                                  @Valid @RequestBody NotaRequest pedido) {
        return equipes.criarNota(eventoId, equipeId, pedido);
    }

    @PutMapping("/{equipeId}/notas/{notaId}")
    public NotaResponse atualizarNota(@PathVariable Integer eventoId, @PathVariable Integer equipeId,
                                      @PathVariable Integer notaId, @Valid @RequestBody NotaRequest pedido) {
        return equipes.atualizarNota(eventoId, equipeId, notaId, pedido);
    }

    @DeleteMapping("/{equipeId}/notas/{notaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerNota(@PathVariable Integer eventoId, @PathVariable Integer equipeId, @PathVariable Integer notaId) {
        equipes.removerNota(eventoId, equipeId, notaId);
    }
}
