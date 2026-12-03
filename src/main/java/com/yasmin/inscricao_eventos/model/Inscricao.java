package com.yasmin.inscricao_eventos.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "inscricao")
public class Inscricao {

    public static final String ATIVA = "ativa";
    public static final String CANCELADA = "cancelada";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** Código único e não adivinhável da inscrição; é o conteúdo do QR Code. */
    @Column(name = "codigo", nullable = false, unique = true, updatable = false)
    private UUID codigo;

    /** Dono da conta que fez a inscrição (pode inscrever outra pessoa). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario responsavel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "evento_id", nullable = false)
    private Evento evento;

    @Column(name = "status", nullable = false)
    private String status = ATIVA;

    @Column(name = "nome_participante", nullable = false)
    private String nomeParticipante;

    @Column(name = "cpf_participante", nullable = false)
    private String cpfParticipante;

    @Column(name = "telefone_participante")
    private String telefoneParticipante;

    /** Preenchido só quando a administração do evento cancela; aparece para o responsável. */
    @Column(name = "motivo_cancelamento")
    private String motivoCancelamento;

    @Column(name = "criado_em")
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

    @PrePersist
    protected void aoCriar() {
        this.criadoEm = LocalDateTime.now();
        this.atualizadoEm = this.criadoEm;
        if (this.codigo == null) {
            this.codigo = UUID.randomUUID();
        }
    }

    @PreUpdate
    protected void aoAtualizar() {
        this.atualizadoEm = LocalDateTime.now();
    }

    public boolean isAtiva() { return ATIVA.equals(status); }

    public Integer getId() { return id; }
    public UUID getCodigo() { return codigo; }
    public Usuario getResponsavel() { return responsavel; }
    public void setResponsavel(Usuario responsavel) { this.responsavel = responsavel; }
    public Evento getEvento() { return evento; }
    public void setEvento(Evento evento) { this.evento = evento; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getNomeParticipante() { return nomeParticipante; }
    public void setNomeParticipante(String nomeParticipante) { this.nomeParticipante = nomeParticipante; }
    public String getCpfParticipante() { return cpfParticipante; }
    public void setCpfParticipante(String cpfParticipante) { this.cpfParticipante = cpfParticipante; }
    public String getTelefoneParticipante() { return telefoneParticipante; }
    public void setTelefoneParticipante(String telefoneParticipante) { this.telefoneParticipante = telefoneParticipante; }
    public String getMotivoCancelamento() { return motivoCancelamento; }
    public void setMotivoCancelamento(String motivoCancelamento) { this.motivoCancelamento = motivoCancelamento; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
}
