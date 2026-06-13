package com.jbsystem.core.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jbsystem.core.model.conta.Conta;
import com.jbsystem.core.model.lancamento.LancamentoCartao;

public interface LancamentoCartaoRepository extends JpaRepository<LancamentoCartao, Long> {
    List<LancamentoCartao> findByConta(Conta conta);
}
