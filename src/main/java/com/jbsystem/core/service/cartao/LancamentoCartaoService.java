package com.jbsystem.core.service.cartao;

import java.time.YearMonth;
import java.util.List;

import com.jbsystem.core.model.conta.Cartao;
import com.jbsystem.core.model.conta.Conta;
import com.jbsystem.core.model.dto.FaturaDTO;
import com.jbsystem.core.model.lancamento.LancamentoCartao;

public interface LancamentoCartaoService {
    LancamentoCartao salvarComParcelas(LancamentoCartao cartao);

    List<FaturaDTO> gerarRelatorioFaturas(Cartao cartao);

    // public void pagarFatura(Cartao cartao, YearMonth mesAno);
    public void pagarFatura(Cartao cartao, YearMonth mesAno, Conta contaOrigem);
}
