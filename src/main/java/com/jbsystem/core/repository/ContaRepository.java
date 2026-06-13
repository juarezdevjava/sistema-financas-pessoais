package com.jbsystem.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jbsystem.core.model.conta.Conta;

public interface ContaRepository extends JpaRepository<Conta, Long> {

    Conta findByNome(String nome);

}
