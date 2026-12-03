package com.yasmin.inscricao_eventos.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Uma atividade da programação do evento. */
@Entity
@Table(name = "sessao")
public class Sessao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "evento_id", nullable = false)
    private Evento evento;

    @Column(name = "titulo", nullable = false)
    private String titulo;

    @Column(name = "descricao")
    private String descricao;

    @Column(name = "inicio", nullable = false)
    private LocalDateTime inicio;

    @Column(name = "fim", nullable = false)
    private LocalDateTime fim;

    @Column(name = "local")
    private String local;

    @Column(name = "categoria")
    private String categoria;

    @Column(name = "responsavel")
    private String responsavel;

    @Column(name = "palestrantes")
    private String palestrantes;

    @Column(name = "observacoes_internas")
    private String observacoesInternas;

    /** Programação interna da equipe (montagem, ensaio...): nunca aparece na página pública. */
    @Column(name = "interna", nullable = false)
    private boolean interna;

    @Column(name = "criado_em")
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

    @PrePersist
    protected void aoCriar() {
        this.criadoEm = LocalDateTime.now();
        this.atualizadoEm = this.criadoEm;
    }

    @PreUpdate
    protected void aoAtualizar() {
        this.atualizadoEm = LocalDateTime.now();
    }

    /** Mesma sala (ignorando maiúsculas e espaços) e horários que se sobrepõem. */
    public boolean conflitaCom(Sessao outra) {
        if (local == null || outra.local == null || id != null && id.equals(outra.id)) return false;
        boolean mesmaSala = local.trim().equalsIgnoreCase(outra.local.trim());
        return mesmaSala && inicio.isBefore(outra.fim) && outra.inicio.isBefore(fim);
    }

    public boolean isInterna() { return interna; }
    public void setInterna(boolean interna) { this.interna = interna; }
    public Integer getId() { return id; }
    public Evento getEvento() { return evento; }
    public void setEvento(Evento evento) { this.evento = evento; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public LocalDateTime getInicio() { return inicio; }
    public void setInicio(LocalDateTime inicio) { this.inicio = inicio; }
    public LocalDateTime getFim() { return fim; }
    public void setFim(LocalDateTime fim) { this.fim = fim; }
    public String getLocal() { return local; }
    public void setLocal(String local) { this.local = local; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public String getResponsavel() { return responsavel; }
    public void setResponsavel(String responsavel) { this.responsavel = responsavel; }
    public String getPalestrantes() { return palestrantes; }
    public void setPalestrantes(String palestrantes) { this.palestrantes = palestrantes; }
    public String getObservacoesInternas() { return observacoesInternas; }
    public void setObservacoesInternas(String observacoesInternas) { this.observacoesInternas = observacoesInternas; }
}
