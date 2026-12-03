package com.yasmin.inscricao_eventos.service;

import com.yasmin.inscricao_eventos.dto.EventoResponse;
import com.yasmin.inscricao_eventos.dto.ResumoPlataformaResponse;
import com.yasmin.inscricao_eventos.exception.AcessoNegadoException;
import com.yasmin.inscricao_eventos.model.Inscricao;
import com.yasmin.inscricao_eventos.model.PapelUsuario;
import com.yasmin.inscricao_eventos.model.StatusEvento;
import com.yasmin.inscricao_eventos.repository.EventoRepository;
import com.yasmin.inscricao_eventos.repository.InscricaoRepository;
import com.yasmin.inscricao_eventos.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

/** Visão geral da plataforma, só para administradores da plataforma. */
@Service
public class AdminService {

    private final UsuarioRepository usuarios;
    private final EventoRepository eventos;
    private final InscricaoRepository inscricoes;
    private final AutorizacaoService autorizacao;
    private final Clock relogio;

    public AdminService(UsuarioRepository usuarios, EventoRepository eventos, InscricaoRepository inscricoes,
                        AutorizacaoService autorizacao, Clock relogio) {
        this.usuarios = usuarios;
        this.eventos = eventos;
        this.inscricoes = inscricoes;
        this.autorizacao = autorizacao;
        this.relogio = relogio;
    }

    @Transactional(readOnly = true)
    public ResumoPlataformaResponse resumo() {
        if (!autorizacao.usuarioAtual().isAdmin()) {
            throw new AcessoNegadoException("Só administradores da plataforma podem ver o resumo");
        }
        LocalDateTime agora = LocalDateTime.now(relogio);
        long ativos = eventos.countByCanceladoEmIsNull();
        var proximos = eventos.findByCanceladoEmIsNullOrderByDataInicioAsc().stream()
            .map(e -> EventoResponse.de(e, agora))
            .filter(e -> e.status() != StatusEvento.ENCERRADO)
            .limit(5)
            .toList();
        return new ResumoPlataformaResponse(
            usuarios.count(),
            usuarios.countByPapel(PapelUsuario.ADMIN),
            usuarios.countByPapel(PapelUsuario.ORGANIZADOR),
            usuarios.countByPapel(PapelUsuario.PARTICIPANTE),
            ativos,
            eventos.count() - ativos,
            inscricoes.countByStatus(Inscricao.ATIVA),
            proximos);
    }
}
