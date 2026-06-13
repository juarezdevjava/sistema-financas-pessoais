package com.jbsystem.core.service.transferencia;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.jbsystem.core.model.conta.Conta;
import com.jbsystem.core.model.transferencia.Transferencia;

public interface TransferenciaService {
    Transferencia registrarTransferencia(LocalDate data, BigDecimal valor,
                                         Conta contaOrigem, Conta contaDestino, String observacao);

    List<Transferencia> findAll();

    List<Transferencia> findByPeriodo(LocalDate dataInicio, LocalDate dataFim);
}
