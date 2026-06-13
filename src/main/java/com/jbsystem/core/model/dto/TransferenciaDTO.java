package com.jbsystem.core.model.dto;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import com.jbsystem.core.model.transferencia.Transferencia;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransferenciaDTO {
    private String data;
    private String valor;
    private String contaOrigem;
    private String contaDestino;
    private String observacao;

    // construtor
    public TransferenciaDTO(Transferencia t) {
        this.data = t.getDataTransferencia().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        this.valor = NumberFormat.getCurrencyInstance(new Locale("pt", "BR")).format(t.getValor());
        this.contaOrigem = t.getContaOrigem().getNome();
        this.contaDestino = t.getContaDestino().getNome();
        this.observacao = t.getObservacao();
    }

    // getters...
}
