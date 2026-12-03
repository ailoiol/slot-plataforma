package com.yasmin.inscricao_eventos.model;

import jakarta.persistence.*;

/** Pergunta extra que o evento faz na inscrição. */
@Entity
@Table(name = "criterio_personalizado")
public class CriterioPersonalizado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "evento_id", nullable = false)
    private Evento evento;

    @Column(name = "campo", nullable = false)
    private String campo;

    @Column(name = "obrigatorio", nullable = false)
    private boolean obrigatorio;

    public Integer getId() { return id; }
    public Evento getEvento() { return evento; }
    public void setEvento(Evento evento) { this.evento = evento; }
    public String getCampo() { return campo; }
    public void setCampo(String campo) { this.campo = campo; }
    public boolean isObrigatorio() { return obrigatorio; }
    public void setObrigatorio(boolean obrigatorio) { this.obrigatorio = obrigatorio; }
}
