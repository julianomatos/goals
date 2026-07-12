package br.com.juliano.goals_backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "goals")
public class Goal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String titulo;

    @NotNull
    @Positive
    @Column(name = "valor_alvo", nullable = false, precision = 19, scale = 2)
    private BigDecimal valorAlvo;

    @NotNull
    @Column(name = "data_alvo", nullable = false)
    private LocalDate dataAlvo;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CategoriaMeta categoria;

    /**
     * valorAtual é derivado da soma dos aportes (Contributions).
     * Nunca deve ser enviado ou sobrescrito diretamente pelo cliente da API.
     * Persisted para evitar N+1 desnecessário, mas sempre recalculado pelo service.
     */
    @Column(name = "valor_atual", nullable = false, precision = 19, scale = 2)
    private BigDecimal valorAtual = BigDecimal.ZERO;

    @OneToMany(mappedBy = "goal", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Contribution> contributions = new ArrayList<>();

    // --- Construtores ---

    public Goal() {
    }

    public Goal(String titulo, BigDecimal valorAlvo, LocalDate dataAlvo, CategoriaMeta categoria) {
        this.titulo = titulo;
        this.valorAlvo = valorAlvo;
        this.dataAlvo = dataAlvo;
        this.categoria = categoria;
    }

    // --- Getters e Setters explícitos (sem Lombok) ---

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public BigDecimal getValorAlvo() {
        return valorAlvo;
    }

    public void setValorAlvo(BigDecimal valorAlvo) {
        this.valorAlvo = valorAlvo;
    }

    public LocalDate getDataAlvo() {
        return dataAlvo;
    }

    public void setDataAlvo(LocalDate dataAlvo) {
        this.dataAlvo = dataAlvo;
    }

    public CategoriaMeta getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaMeta categoria) {
        this.categoria = categoria;
    }

    public BigDecimal getValorAtual() {
        return valorAtual;
    }

    public void setValorAtual(BigDecimal valorAtual) {
        this.valorAtual = valorAtual;
    }

    public List<Contribution> getContributions() {
        return contributions;
    }
}
