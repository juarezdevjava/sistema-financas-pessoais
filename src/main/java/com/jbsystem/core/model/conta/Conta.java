package com.jbsystem.core.model.conta;

import java.math.BigDecimal;

import org.springframework.format.annotation.NumberFormat;
import org.springframework.format.annotation.NumberFormat.Style;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "conta")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "tipo_conta")
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(onlyExplicitlyIncluded = true)
public abstract class Conta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	@EqualsAndHashCode.Include
    @ToString.Include
    private Long id;

    @NotEmpty(message = "O nome da conta é obrigatório")
	@Column(name = "nome", unique = true, nullable = false)
    @ToString.Include
    private String nome;

    // private String numero;

    // private String titular;

    @NotNull(message = "O saldo não pode ser nulo")
    // @DecimalMin(value = "0.0", inclusive = true, message = "O saldo deve ser positivo")
	@NumberFormat(style = Style.CURRENCY, pattern = "###,##0.00")
	@Column(name = "saldo", nullable = false)
    @ToString.Include
    private BigDecimal saldo;

    @Column(name = "tipo_conta", insertable=false, updatable=false)
    private String tipoConta;

    public Conta(String nome, BigDecimal saldo) { 
        this.nome = nome;
        // this.titular = titular;
        this.saldo = saldo;
    }


}
