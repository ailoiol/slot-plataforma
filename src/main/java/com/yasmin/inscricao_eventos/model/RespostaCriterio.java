package com.yasmin.inscricao_eventos.model;

import jakarta.persistence.*;

@Entity
@Table(name = "resposta_criterio")
public class RespostaCriterio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inscricao_id", nullable = false)
    private Inscricao inscricao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "criterio_personalizado_id", nullable = false)
    private CriterioPersonalizado criterioPersonalizado;

    @Column(name = "valor", nullable = false)
    private String valor;

    protected RespostaCriterio() {}

    public RespostaCriterio(Inscricao inscricao, CriterioPersonalizado criterio, String valor) {
        this.inscricao = inscricao;
        this.criterioPersonalizado = criterio;
        this.valor = valor;
    }

    public Integer getId() { return id; }
    public Inscricao getInscricao() { return inscricao; }
    public CriterioPersonalizado getCriterioPersonalizado() { return criterioPersonalizado; }
    public String getValor() { return valor; }
}
