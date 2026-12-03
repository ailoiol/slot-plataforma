package com.yasmin.inscricao_eventos.controller;

import com.yasmin.inscricao_eventos.dto.CadastroRequest;
import com.yasmin.inscricao_eventos.dto.PaginaResponse;
import com.yasmin.inscricao_eventos.model.PapelUsuario;
import com.yasmin.inscricao_eventos.dto.PapelRequest;
import com.yasmin.inscricao_eventos.dto.PerfilRequest;
import com.yasmin.inscricao_eventos.dto.UsuarioResponse;
import com.yasmin.inscricao_eventos.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarios;

    public UsuarioController(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    /** Cadastro público. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse cadastrar(@Valid @RequestBody CadastroRequest pedido) {
        return usuarios.cadastrar(pedido);
    }

    @PutMapping("/eu")
    public UsuarioResponse atualizarPerfil(@Valid @RequestBody PerfilRequest pedido) {
        return usuarios.atualizarPerfil(pedido);
    }

    /** Admin da plataforma: ?busca=&papel=ADMIN|ORGANIZADOR|PARTICIPANTE&pagina=&tamanho= */
    @GetMapping
    public PaginaResponse<UsuarioResponse> listar(@RequestParam(required = false) String busca,
                                                  @RequestParam(required = false) PapelUsuario papel,
                                                  @RequestParam(defaultValue = "0") int pagina,
                                                  @RequestParam(defaultValue = "50") int tamanho) {
        return usuarios.listar(busca, papel, pagina, tamanho);
    }

    /** Admin da plataforma: promove a ORGANIZADOR/ADMIN ou rebaixa. */
    @PutMapping("/{id}/papel")
    public UsuarioResponse alterarPapel(@PathVariable Integer id, @Valid @RequestBody PapelRequest pedido) {
        return usuarios.alterarPapel(id, pedido.papel());
    }
}
