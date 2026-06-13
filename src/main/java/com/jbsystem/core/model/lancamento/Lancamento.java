package com.jbsystem.core.model.lancamento;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.NumberFormat;
import org.springframework.format.annotation.NumberFormat.Style;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.jbsystem.core.model.categoria.Categoria;
import com.jbsystem.core.model.conta.Conta;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(onlyExplicitlyIncluded = true)
@Entity
@Table(name="lancamento")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "tipo_lancamento")
public abstract class Lancamento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    @ToString.Include
    private Integer id;

    @NotEmpty(message = "A descrição do lancamento é obrigatória")
	@Column(name = "descricao", unique = true, nullable = false)
    @ToString.Include
    private String descricao;

    @NotNull(message = "O valor não pode ser nulo")
    @DecimalMin(value = "0.0", inclusive = true, message = "O valor deve ser positivo")
    @NumberFormat(style = Style.CURRENCY, pattern = "#,##0.00")
	@Column(name = "valor", nullable = false)
    @ToString.Include
    private BigDecimal valor;

    // @NotNull(message = "A data do lancamento é obrigatória")
    // @DateTimeFormat(pattern = "dd/MM/yyyy")
	// @Column(name = "data_lancamento", nullable = false)
    @NotNull(message = "A data do lancamento é obrigatória")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    // @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "data_lancamento", nullable = false)
    private LocalDate dataLancamento;

    @Column(name = "observacao", columnDefinition = "TEXT")
    private String observacao;

    @Column(name = "tipo_lancamento", insertable = false, updatable = false)
    private String tipoLancamento;

    @NotNull(message = "A categoria é obrigatória")
    @ManyToOne
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    @NotNull(message = "A conta é obrigatória")
    @ManyToOne   
	@JoinColumn(name = "conta_id")
    private Conta conta;

    public Lancamento(String descricao, BigDecimal valor, LocalDate dataLancamento, 
        String observacao, Categoria categoria, Conta conta) {
        this.descricao = descricao;
        this.valor = valor;
        this.dataLancamento = dataLancamento;
        this.observacao = observacao;
        this.categoria = categoria;
        this.conta = conta;
    }
}
