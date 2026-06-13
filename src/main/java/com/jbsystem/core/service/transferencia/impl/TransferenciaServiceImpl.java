package com.jbsystem.core.service.transferencia.impl;

import com.jbsystem.core.service.core.impl.ContaServiceImpl;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jbsystem.core.model.conta.Conta;
import com.jbsystem.core.model.transferencia.Transferencia;
import com.jbsystem.core.repository.ContaRepository;
import com.jbsystem.core.repository.TransferenciaRepository;
import com.jbsystem.core.service.transferencia.TransferenciaService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TransferenciaServiceImpl implements TransferenciaService {

    private final ContaServiceImpl contaServiceImpl;
    private final TransferenciaRepository transferenciaRepository;
    private final ContaRepository contaRepository; // supondo que você já tenha esse repo

    public TransferenciaServiceImpl(TransferenciaRepository transferenciaRepository, ContaRepository contaRepository, ContaServiceImpl contaServiceImpl) {
        this.transferenciaRepository = transferenciaRepository;
        this.contaRepository = contaRepository;
        this.contaServiceImpl = contaServiceImpl;
    }

    @Override
    @Transactional
    public Transferencia registrarTransferencia(LocalDate data, BigDecimal valor, Conta contaOrigem, Conta contaDestino,
            String observacao) {

        log.info("Registrando transferência: origem={}, destino={}, valor={}",
                 contaOrigem.getNome(), contaDestino.getNome(), valor);

        // Atualiza saldos
        contaOrigem.setSaldo(contaOrigem.getSaldo().subtract(valor));
        contaDestino.setSaldo(contaDestino.getSaldo().add(valor));

        contaRepository.save(contaOrigem);
        contaRepository.save(contaDestino);

        // Cria registro da transferência
        Transferencia transferencia = Transferencia.builder()
                .dataTransferencia(data)
                .valor(valor)
                .contaOrigem(contaOrigem)
                .contaDestino(contaDestino)
                .observacao(observacao)
                .build();

        return transferenciaRepository.save(transferencia);
    }

    @Override
    public List<Transferencia> findAll() {
        return transferenciaRepository.findAll();
    }

    @Override
    public List<Transferencia> findByPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        if (dataInicio != null && dataFim != null) {
            return transferenciaRepository.findByDataTransferenciaBetween(dataInicio, dataFim);
        } else if (dataInicio != null) {
            return transferenciaRepository.findByDataTransferenciaGreaterThanEqual(dataInicio);
        } else if (dataFim != null) {
            return transferenciaRepository.findByDataTransferenciaLessThanEqual(dataFim);
        } else {
            return transferenciaRepository.findAll();
        }
    }

}
