package com.jbsystem.core.model.transferencia;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.format.annotation.NumberFormat;
import org.springframework.format.annotation.NumberFormat.Style;

import com.jbsystem.core.model.conta.Conta;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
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
@Builder
@Entity
@Table(name = "transferencia")
public class Transferencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    @ToString.Include
    private Long id;

    @NotNull(message = " A data da transferência é obrigatória")
    @Column(name = "data_transferencia", nullable = false)
    @ToString.Include
    private LocalDate dataTransferencia;

    @NotNull(message = " O valor da transferência é obrigatório")
    @DecimalMin(value = "0.0", inclusive = false, message = "O valor deve ser positivo")
    @NumberFormat(style = Style.CURRENCY, pattern = "#,##0.00")
    @Column(name = "valor", nullable = false)
    @ToString.Include
    private BigDecimal valor;

    @NotNull(message = " A conta de origem é obrigatória")
    @ManyToOne
    @JoinColumn(name = "conta_origem_id", nullable = false)
    @ToString.Include
    private Conta contaOrigem;

    @NotNull(message = " A conta de destino é obrigatória")
    @ManyToOne
    @JoinColumn(name = "conta_destino_id", nullable = false)
    @ToString.Include
    private Conta contaDestino;

    @Column(name = "observacao")
    private String observacao;
}
