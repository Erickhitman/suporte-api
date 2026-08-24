package com.senai.suporte.suporte.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * ENTIDADE: Solicitacao
 *
 * Representa um chamado aberto por um usuário (funcionário da escola).
 *
 * @Entity → diz ao JPA que esta classe corresponde a uma tabela no banco
 * @Table  → define o nome da tabela (padrão seria "solicitacao")
 */
@Entity
@Table(name = "solicitacoes")
public class Solicitacao {

    // =========================================================
    //  CHAVE PRIMÁRIA
    // =========================================================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // AUTO_INCREMENT no MySQL
    private Long id;

    // =========================================================
    //  CAMPOS
    // =========================================================

    @NotBlank(message = "NIF é obrigatório")
    @Column(nullable = false, length = 20)
    private String nif;

    @NotBlank(message = "Nome do solicitante é obrigatório")
    @Size(min = 3, max = 100, message = "Nome deve ter entre 3 e 100 caracteres")
    @Column(nullable = false)
    private String nomeSolicitante;

    @NotBlank(message = "Número da sala é obrigatório")
    @Column(nullable = false, length = 10)
    private String numeroSala;

    @NotBlank(message = "Código de patrimônio é obrigatório")
    @Column(nullable = false, length = 30)
    private String codigoPatrimonio;

    @NotBlank(message = "Descrição do problema é obrigatória")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String descricaoProblema;

    // @Enumerated(EnumType.STRING) → salva "INFORMATICA" no banco, não 0
    @NotNull(message = "Tipo de problema é obrigatório")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoProblema tipoProblema;

    // Status começa sempre como PENDENTE
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusSolicitacao status = StatusSolicitacao.PENDENTE;

    // =========================================================
    //  CONSTRUTOR SEM ARGUMENTOS (obrigatório para o JPA)
    // =========================================================

    public Solicitacao() {
    }

    // =========================================================
    //  GETTERS E SETTERS
    // =========================================================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNif() { return nif; }
    public void setNif(String nif) { this.nif = nif; }

    public String getNomeSolicitante() { return nomeSolicitante; }
    public void setNomeSolicitante(String nomeSolicitante) { this.nomeSolicitante = nomeSolicitante; }

    public String getNumeroSala() { return numeroSala; }
    public void setNumeroSala(String numeroSala) { this.numeroSala = numeroSala; }

    public String getCodigoPatrimonio() { return codigoPatrimonio; }
    public void setCodigoPatrimonio(String codigoPatrimonio) { this.codigoPatrimonio = codigoPatrimonio; }

    public String getDescricaoProblema() { return descricaoProblema; }
    public void setDescricaoProblema(String descricaoProblema) { this.descricaoProblema = descricaoProblema; }

    public TipoProblema getTipoProblema() { return tipoProblema; }
    public void setTipoProblema(TipoProblema tipoProblema) { this.tipoProblema = tipoProblema; }

    public StatusSolicitacao getStatus() { return status; }
    public void setStatus(StatusSolicitacao status) { this.status = status; }

    // =========================================================
    //  ENUMS — ficam aqui dentro por organização
    // =========================================================

    /**
     * Tipos de problema disponíveis.
     * Usar enum evita erros de digitação ("Informatica" vs "Informática")
     * e facilita filtros e comparações no código.
     */
    public enum TipoProblema {
        INFORMATICA("Informática"),
        ELETRICA("Elétrica"),
        ZELADORIA("Zeladoria");

        private final String descricao;

        TipoProblema(String descricao) {
            this.descricao = descricao;
        }

        public String getDescricao() {
            return descricao;
        }
    }

    /**
     * Ciclo de vida de uma solicitação.
     * A ordem define o fluxo: PENDENTE → EM_ANDAMENTO → CONCLUIDO
     */
    public enum StatusSolicitacao {
        PENDENTE("Pendente"),
        EM_ANDAMENTO("Em Andamento"),
        CONCLUIDO("Concluído");

        private final String descricao;

        StatusSolicitacao(String descricao) {
            this.descricao = descricao;
        }

        public String getDescricao() {
            return descricao;
        }
    }
}
