package com.jbsystem.core.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jbsystem.core.model.transferencia.Transferencia;

public interface TransferenciaRepository extends JpaRepository<Transferencia, Long> {
    List<Transferencia> findByDataTransferenciaBetween(LocalDate inicio, LocalDate fim);
    List<Transferencia> findByDataTransferenciaGreaterThanEqual(LocalDate inicio);
    List<Transferencia> findByDataTransferenciaLessThanEqual(LocalDate fim);
}
