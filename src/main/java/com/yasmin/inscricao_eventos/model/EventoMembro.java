package com.yasmin.inscricao_eventos.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Vincula um usuário a um evento com um papel. É a base do isolamento entre eventos. */
@Entity
@Table(name = "evento_membro")
public class EventoMembro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "evento_id", nullable = false)
    private Evento evento;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(name = "papel", nullable = false)
    private PapelMembro papel;

    @Column(name = "criado_em")
    private LocalDateTime criadoEm;

    protected EventoMembro() {}

    public EventoMembro(Evento evento, Usuario usuario, PapelMembro papel) {
        this.evento = evento;
        this.usuario = usuario;
        this.papel = papel;
    }

    @PrePersist
    protected void aoCriar() {
        this.criadoEm = LocalDateTime.now();
    }

    public Integer getId() { return id; }
    public Evento getEvento() { return evento; }
    public Usuario getUsuario() { return usuario; }
    public PapelMembro getPapel() { return papel; }
    public void setPapel(PapelMembro papel) { this.papel = papel; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
}
