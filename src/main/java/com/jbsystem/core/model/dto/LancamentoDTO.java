package com.jbsystem.core.model.dto;

// import org.springframework.format.annotation.NumberFormat;
// import org.springframework.format.annotation.NumberFormat.Style;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import com.jbsystem.core.model.lancamento.Lancamento;
import com.jbsystem.core.model.lancamento.LancamentoCartao;
import com.jbsystem.core.model.lancamento.LancamentoContaCorrente;
import com.jbsystem.core.model.lancamento.LancamentoInvestimento;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LancamentoDTO {
    private Integer id;
    private String descricao;
    private BigDecimal valor;
    private String valorFormatado;              // valor já formatado em R$ pt-BR
    private String dataLancamento;              // ISO yyyy-MM-dd para input
    private String dataLancamentoFormatado;     // dd/MM/yyyy para exibição
    private String tipoLancamento;
    private String observacao;

    
    // Nome e ID separados
    private Long categoriaId;
    private String categoriaNome;
    
    private Long contaId;
    private String contaNome;
    
    // Campos extras dependendo do tipo
    // private String dataVencimento;
    private String quantidadeParcela;
    private String parcelaAtual;
    private String pago;
    private String tipoInvestimento;
    private String tipoCategoria;
    
    // Construtor antigo mantido para compatibilidade
    public LancamentoDTO(Lancamento lancamento) {
        this.id = lancamento.getId();
        this.descricao = lancamento.getDescricao();
        this.valor = lancamento.getValor();

        // Formata o valor em moeda brasileira
        this.valorFormatado = lancamento.getValor() != null
            ? NumberFormat.getCurrencyInstance(new Locale("pt", "BR")).format(lancamento.getValor())
            : "";

        // Data em dois formatos
        this.dataLancamento = lancamento.getDataLancamento() != null
            ? lancamento.getDataLancamento().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
            : "";
        this.dataLancamentoFormatado = lancamento.getDataLancamento() != null
            ? lancamento.getDataLancamento().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
            : "";

        this.tipoLancamento = lancamento.getTipoLancamento();
        this.observacao = lancamento.getObservacao();

        // Nome e ID separados
        this.categoriaId = lancamento.getCategoria() != null ? lancamento.getCategoria().getId() : null;
        this.categoriaNome = lancamento.getCategoria() != null ? lancamento.getCategoria().getNome() : "";
        
        this.contaId = lancamento.getConta() != null ? lancamento.getConta().getId() : null;
        this.contaNome = lancamento.getConta() != null ? lancamento.getConta().getNome() : "";

        this.tipoCategoria = lancamento.getCategoria() != null ? lancamento.getCategoria().getTipoCategoria().name() : "";

        if (lancamento instanceof LancamentoCartao cartao) {
            // this.dataVencimento = cartao.getDataVencimento() != null
            //     ? cartao.getDataVencimento().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
            //     : "";
            this.quantidadeParcela = cartao.getQuantidadeParcela() != null ? cartao.getQuantidadeParcela().toString() : "";
            this.parcelaAtual = cartao.getParcelaAtual() != null ? cartao.getParcelaAtual().toString() : "";
            this.pago = cartao.getPago() != null ? cartao.getPago().toString() : "";
        }

        if (lancamento instanceof LancamentoContaCorrente corrente) {
            // this.dataVencimento = corrente.getDataVencimento() != null
            //     ? corrente.getDataVencimento().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
            //     : "";
            this.pago = corrente.getPago() != null ? corrente.getPago().toString() : "";
        }

        if (lancamento instanceof LancamentoInvestimento inv) {
            this.tipoInvestimento = inv.getTipoInvestimento() != null ? inv.getTipoInvestimento().name() : "";
        }
    }
}