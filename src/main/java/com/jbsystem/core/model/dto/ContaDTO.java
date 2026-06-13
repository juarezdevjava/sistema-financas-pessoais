package com.jbsystem.core.model.dto;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

import com.jbsystem.core.model.conta.Cartao;
import com.jbsystem.core.model.conta.Conta;
import com.jbsystem.core.model.conta.Investimento;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ContaDTO {

    private Long id;
    private String nome;
    private String tipoConta;
    private BigDecimal saldo;
    private String saldoFormatado;  // saldo já formatado em R$ pt-BR
    // Campos exclusivos de Cartão
    private String diaFechamento;
    private String diaVencimento;
    // Campos exclusivos de Investimento
    private String tipoInvestimento;
    private String rendimentoMensal;
    private String rendimentoMensalFormatado;

    public ContaDTO(Conta conta) {
        this.id = conta.getId();
        this.nome = conta.getNome();
        this.saldo = conta.getSaldo();
        this.tipoConta = conta.getTipoConta();
        this.saldo = conta.getSaldo();
        this.saldoFormatado = conta.getSaldo() != null 
            ? NumberFormat.getCurrencyInstance(new Locale("pt", "BR")).format(conta.getSaldo()) 
            : "";

        if (conta instanceof Cartao) {
            Cartao cartao = (Cartao) conta;
            this.diaFechamento = cartao.getDiaFechamento() != null ? cartao.getDiaFechamento().toString() : "";
            this.diaVencimento = cartao.getDiaVencimento() != null ? cartao.getDiaVencimento().toString() : "";
        }
        if (conta instanceof Investimento) {
            Investimento inv = (Investimento) conta;
            this.tipoInvestimento = inv.getTipoInvestimento() != null ? inv.getTipoInvestimento() : "";
            this.rendimentoMensal = inv.getRendimentoMensal() != null ? inv.getRendimentoMensal().toString() : "";
            this.rendimentoMensalFormatado = inv.getRendimentoMensal() != null 
                ? NumberFormat.getCurrencyInstance(new Locale("pt", "BR")).format(inv.getRendimentoMensal()) 
                : "";
        }
        
    }

}
