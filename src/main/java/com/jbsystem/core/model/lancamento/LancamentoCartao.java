package com.jbsystem.core.model.lancamento;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "lancamento_cartao")
@DiscriminatorValue("CARTAO")
@Data
@AllArgsConstructor
@NoArgsConstructor
@PrimaryKeyJoinColumn(name = "lancamento_id") // chave primária compartilhada
public class LancamentoCartao extends Lancamento {

    // @DateTimeFormat(pattern = "dd/MM/yyyy")
	// @Column(name = "data_vencimento", nullable = true)
    // private LocalDate dataVencimento;

    @Column(name = "quantidade_parcela")
    private Integer quantidadeParcela;

    @Column(name = "parcela_atual")
    private String parcelaAtual;

    // @NotNull(message = "O valor não pode ser nulo")
    // @DecimalMin(value = "0.0", inclusive = true, message = "O valor deve ser positivo")
    // @NumberFormat(style = Style.CURRENCY, pattern = "###,##0.00")
    // @ToString.Include
    // @Column(name = "valor_parcela")
    // private BigDecimal valorParcela;

    // @NotNull(message = "O valor nao pode ser nulo")
    @Column(name = "pago")
    private Boolean pago;

    @Column(name = "conta_pagadora_id")
    private Long contaPagadoraId;

}
