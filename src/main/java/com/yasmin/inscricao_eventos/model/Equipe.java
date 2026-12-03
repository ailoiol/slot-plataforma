package com.yasmin.inscricao_eventos.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

/** Equipe de trabalho dentro de um evento (Recepção, Mídia...). Membros são pessoas da organização do evento. */
@Entity
@Table(name = "equipe")
public class Equipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "evento_id", nullable = false)
    private Evento evento;

    @Column(name = "nome", nullable = false)
    private String nome;

    @Column(name = "descricao")
    private String descricao;

    @ManyToMany
    @JoinTable(name = "equipe_membro", joinColumns = @JoinColumn(name = "equipe_id"),
        inverseJoinColumns = @JoinColumn(name = "usuario_id"))
    @OrderBy("nome")
    private Set<Usuario> membros = new LinkedHashSet<>();

    @Column(name = "criado_em", insertable = false, updatable = false)
    private LocalDateTime criadoEm;

    protected Equipe() {}

    public Equipe(Evento evento) {
        this.evento = evento;
    }

    public boolean temMembro(Integer usuarioId) {
        return membros.stream().anyMatch(u -> u.getId().equals(usuarioId));
    }

    public Integer getId() { return id; }
    public Evento getEvento() { return evento; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public Set<Usuario> getMembros() { return membros; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
}
