package com.yasmin.inscricao_eventos.controller;

import com.yasmin.inscricao_eventos.dto.CheckinRequest;
import com.yasmin.inscricao_eventos.dto.CheckinResponse;
import com.yasmin.inscricao_eventos.dto.PresencaResponse;
import com.yasmin.inscricao_eventos.service.CheckinService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/eventos/{eventoId}")
public class CheckinController {

    private final CheckinService checkin;

    public CheckinController(CheckinService checkin) {
        this.checkin = checkin;
    }

    /** Equipe do evento. 200 sempre que a pessoa pode entrar; jaRegistrado indica repetição no dia. */
    @PostMapping("/checkin")
    public CheckinResponse registrar(@PathVariable Integer eventoId, @RequestBody CheckinRequest pedido) {
        return checkin.registrar(eventoId, pedido);
    }

    /** Equipe do evento: desfaz um check-in errado. dia=AAAA-MM-DD opcional; sem ele, hoje. */
    @DeleteMapping("/checkin/{inscricaoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desfazer(@PathVariable Integer eventoId, @PathVariable Integer inscricaoId,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dia) {
        checkin.desfazer(eventoId, inscricaoId, dia);
    }

    /** Equipe do evento: presentes por dia. */
    @GetMapping("/presenca")
    public PresencaResponse presenca(@PathVariable Integer eventoId) {
        return checkin.resumo(eventoId);
    }
}
