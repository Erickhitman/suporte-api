package com.senai.suporte.suporte.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.util.Objects;

/**
 * ENTIDADE: PainelTecnico
 *
 * Armazena os dados do técnico responsável por uma solicitação.
 *
 * Relacionamento com Solicitacao:
 *   @OneToOne  → uma solicitação pode ter no máximo UM registro no painel
 *   @JoinColumn → cria a coluna "solicitacao_id" como chave estrangeira
 */
@Entity
@Table(name = "painel_tecnico")
public class PainelTecnico {

    // =========================================================
    //  CHAVE PRIMÁRIA
    // =========================================================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // =========================================================
    //  RELACIONAMENTO
    // =========================================================

    /**
     * Relacionamento @OneToOne com Solicitacao.
     *
     * No banco isso vira:
     *   painel_tecnico.solicitacao_id → solicitacoes.id (FK)
     *
     * unique = true → garante que não existam dois registros
     *                  no painel para a mesma solicitação
     */
    @OneToOne
    @JoinColumn(name = "solicitacao_id", nullable = false, unique = true)
    private Solicitacao solicitacao;

    // =========================================================
    //  CAMPOS
    // =========================================================

    @NotBlank(message = "Nome do técnico é obrigatório")
    @Column(nullable = false)
    private String tecnicoResponsavel;

    @Column(columnDefinition = "TEXT")
    private String observacoes;

    // =========================================================
    //  CONSTRUTOR SEM ARGUMENTOS (obrigatório para o JPA)
    // =========================================================

    public PainelTecnico() {
    }

    // =========================================================
    //  GETTERS E SETTERS
    // =========================================================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Solicitacao getSolicitacao() { return solicitacao; }
    public void setSolicitacao(Solicitacao solicitacao) { this.solicitacao = solicitacao; }

    public String getTecnicoResponsavel() { return tecnicoResponsavel; }
    public void setTecnicoResponsavel(String tecnicoResponsavel) { this.tecnicoResponsavel = tecnicoResponsavel; }

    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }
}
