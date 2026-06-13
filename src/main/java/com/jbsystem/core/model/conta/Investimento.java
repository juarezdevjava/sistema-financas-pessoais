package com.jbsystem.core.model.conta;

import java.math.BigDecimal;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "investimento")
@DiscriminatorValue("INVESTIMENTO")
@Data
@AllArgsConstructor
@NoArgsConstructor
@PrimaryKeyJoinColumn(name = "conta_id") // chave primária compartilhada
public class Investimento extends Conta {
    
    @NotEmpty(message = "Tipo de investimento é obrigatório")
    private String tipoInvestimento;

    @NotNull(message = "Rendimento mensal é obrigatório")
    @DecimalMin(value = "0.0", inclusive = false, message = "Rendimento deve ser maior que zero")
    private BigDecimal rendimentoMensal;

    public Investimento(String nome, BigDecimal saldo, 
        String tipoInvestimento, BigDecimal rendimentoMensal) {

        super(nome, saldo);
        this.tipoInvestimento = tipoInvestimento;
        this.rendimentoMensal = rendimentoMensal;
    }
}
