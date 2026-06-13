package com.jbsystem.core.model.lancamento;

import com.jbsystem.core.model.enumeration.TipoInvestimento;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "lancamento_investimento")
@DiscriminatorValue("INVESTIMENTO")
@Data
@AllArgsConstructor
@NoArgsConstructor
@PrimaryKeyJoinColumn(name = "lancamento_id") // chave primária compartilhada
public class LancamentoInvestimento extends Lancamento {

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_investimento")
    private TipoInvestimento tipoInvestimento;

}
