package com.yasmin.inscricao_eventos.controller;

import com.yasmin.inscricao_eventos.dto.InscricaoResponse;
import com.yasmin.inscricao_eventos.dto.RespostaResponse;
import com.yasmin.inscricao_eventos.service.InscricaoService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Inscrições vistas pelo lado de quem se inscreveu. A criação fica em /eventos/{id}/inscricoes. */
@RestController
@RequestMapping("/inscricoes")
public class InscricaoController {

    private final InscricaoService inscricoes;

    public InscricaoController(InscricaoService inscricoes) {
        this.inscricoes = inscricoes;
    }

    @GetMapping("/minhas")
    public List<InscricaoResponse> minhas() {
        return inscricoes.minhas();
    }

    @GetMapping("/{id}")
    public InscricaoResponse detalhe(@PathVariable Integer id) {
        return inscricoes.detalhe(id);
    }

    @GetMapping("/{id}/respostas")
    public List<RespostaResponse> respostas(@PathVariable Integer id) {
        return inscricoes.respostasDa(id);
    }

    @PostMapping("/{id}/cancelar")
    public InscricaoResponse cancelar(@PathVariable Integer id) {
        return inscricoes.cancelar(id);
    }
}
