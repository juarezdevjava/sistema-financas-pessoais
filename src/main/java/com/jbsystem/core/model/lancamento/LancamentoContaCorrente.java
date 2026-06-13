package com.jbsystem.core.model.lancamento;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "lancamento_conta_corrente")
@DiscriminatorValue("CONTA_CORRENTE")
@Data
@AllArgsConstructor
@NoArgsConstructor
@PrimaryKeyJoinColumn(name = "lancamento_id") // chave primária compartilhada
public class LancamentoContaCorrente extends Lancamento {

    // @DateTimeFormat(pattern = "dd/MM/yyyy")
	// @Column(name = "data_vencimento", nullable = false)
    // private LocalDate dataVencimento;

    private Boolean pago;

}
