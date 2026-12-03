package com.yasmin.inscricao_eventos.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "evento")
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** Quem criou o evento; aparece publicamente como organizador. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organizador_id", nullable = false)
    private Usuario organizador;

    @Column(name = "slug", nullable = false, unique = true)
    private String slug;

    @Column(name = "titulo", nullable = false)
    private String titulo;

    @Column(name = "descricao")
    private String descricao;

    @Column(name = "data_inicio", nullable = false)
    private LocalDateTime dataInicio;

    @Column(name = "data_fim", nullable = false)
    private LocalDateTime dataFim;

    @Column(name = "local_nome")
    private String localNome;

    @Column(name = "local_endereco")
    private String localEndereco;

    @Column(name = "capa_url")
    private String capaUrl;

    @Column(name = "cor_destaque")
    private String corDestaque;

    @Column(name = "inscricoes_inicio")
    private LocalDateTime inscricoesInicio;

    @Column(name = "inscricoes_fim")
    private LocalDateTime inscricoesFim;

    @Column(name = "vagas_totais", nullable = false)
    private Integer vagasTotais;

    @Column(name = "vagas_ocupadas", nullable = false)
    private Integer vagasOcupadas = 0;

    @Column(name = "cancelado_em")
    private LocalDateTime canceladoEm;

    @Column(name = "criado_em")
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

    @PrePersist
    protected void aoCriar() {
        this.criadoEm = LocalDateTime.now();
        this.atualizadoEm = this.criadoEm;
        if (this.vagasOcupadas == null) {
            this.vagasOcupadas = 0;
        }
    }

    @PreUpdate
    protected void aoAtualizar() {
        this.atualizadoEm = LocalDateTime.now();
    }

    /** O status não é guardado: é derivado do cancelamento, das datas e das vagas. */
    public StatusEvento calcularStatus(LocalDateTime agora) {
        if (canceladoEm != null) return StatusEvento.CANCELADO;
        if (agora.isAfter(dataFim)) return StatusEvento.ENCERRADO;
        if (!agora.isBefore(dataInicio)) return StatusEvento.EM_ANDAMENTO;
        if (inscricoesInicio != null && agora.isBefore(inscricoesInicio)) return StatusEvento.INSCRICOES_EM_BREVE;
        if (inscricoesFim != null && agora.isAfter(inscricoesFim)) return StatusEvento.INSCRICOES_ENCERRADAS;
        if (vagasOcupadas >= vagasTotais) return StatusEvento.ESGOTADO;
        return StatusEvento.ABERTO;
    }

    public int getVagasDisponiveis() {
        return Math.max(0, vagasTotais - vagasOcupadas);
    }

    public boolean isCancelado() { return canceladoEm != null; }

    public Integer getId() { return id; }
    public Usuario getOrganizador() { return organizador; }
    public void setOrganizador(Usuario organizador) { this.organizador = organizador; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public LocalDateTime getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDateTime dataInicio) { this.dataInicio = dataInicio; }
    public LocalDateTime getDataFim() { return dataFim; }
    public void setDataFim(LocalDateTime dataFim) { this.dataFim = dataFim; }
    public String getLocalNome() { return localNome; }
    public void setLocalNome(String localNome) { this.localNome = localNome; }
    public String getLocalEndereco() { return localEndereco; }
    public void setLocalEndereco(String localEndereco) { this.localEndereco = localEndereco; }
    public String getCapaUrl() { return capaUrl; }
    public void setCapaUrl(String capaUrl) { this.capaUrl = capaUrl; }
    public String getCorDestaque() { return corDestaque; }
    public void setCorDestaque(String corDestaque) { this.corDestaque = corDestaque; }
    public LocalDateTime getInscricoesInicio() { return inscricoesInicio; }
    public void setInscricoesInicio(LocalDateTime inscricoesInicio) { this.inscricoesInicio = inscricoesInicio; }
    public LocalDateTime getInscricoesFim() { return inscricoesFim; }
    public void setInscricoesFim(LocalDateTime inscricoesFim) { this.inscricoesFim = inscricoesFim; }
    public Integer getVagasTotais() { return vagasTotais; }
    public void setVagasTotais(Integer vagasTotais) { this.vagasTotais = vagasTotais; }
    public Integer getVagasOcupadas() { return vagasOcupadas; }
    public void setVagasOcupadas(Integer vagasOcupadas) { this.vagasOcupadas = vagasOcupadas; }
    public LocalDateTime getCanceladoEm() { return canceladoEm; }
    public void setCanceladoEm(LocalDateTime canceladoEm) { this.canceladoEm = canceladoEm; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
}
