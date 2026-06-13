package com.jbsystem.core.model.conta;

import java.math.BigDecimal;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
// import lombok.AllArgsConstructor;
import lombok.Data;
// import lombok.NoArgsConstructor;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "conta_corrente")
@DiscriminatorValue("CONTA_CORRENTE")
@Data
// @AllArgsConstructor
@NoArgsConstructor
@PrimaryKeyJoinColumn(name = "conta_id") // chave primária compartilhada
public class ContaCorrente extends Conta {

    public ContaCorrente(String nome, BigDecimal saldo) {
        super(nome, saldo);
    }

}
