package com.jbsystem.core.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.jbsystem.core.model.conta.Cartao;
import com.jbsystem.core.model.conta.Conta;
import com.jbsystem.core.model.lancamento.Lancamento;
// import com.jbsystem.core.model.lancamento.Cartao;
import com.jbsystem.core.model.lancamento.LancamentoCartao;

@Repository
public interface LancamentoRepository extends JpaRepository<Lancamento, Integer> , JpaSpecificationExecutor<Lancamento> {

    @Query("SELECT l FROM Lancamento l " +
       "WHERE (:dataInicio IS NULL OR l.dataLancamento >= :dataInicio) " +
       "AND (:dataFim IS NULL OR l.dataLancamento <= :dataFim) " +
       "AND (:texto IS NULL OR " +
       "LOWER(l.descricao) LIKE CONCAT('%', LOWER(:texto), '%') " +
       "OR LOWER(l.observacao) LIKE CONCAT('%', LOWER(:texto), '%') " +
       "OR LOWER(l.categoria.nome) LIKE CONCAT('%', LOWER(:texto), '%') " +
       "OR LOWER(l.conta.nome) LIKE CONCAT('%', LOWER(:texto), '%'))")
    List<Lancamento> filtrar(@Param("dataInicio") LocalDate dataInicio,
                            @Param("dataFim") LocalDate dataFim,
                            @Param("texto") String texto);


    // Exemplo de consulta polimórfica: busca por tipo
    List<Lancamento> findByTipoLancamento(String tipoLancamento);

    // Exemplo: buscar lançamentos por categoria
    List<Lancamento> findByCategoriaId(Long categoriaId);

    // Exemplo: buscar lançamentos por conta
    List<Lancamento> findByContaId(Long contaId);

    // Exemplo: buscar lançamentos entre datas
    List<Lancamento> findByDataLancamentoBetween(LocalDate inicio, LocalDate fim);

    // Busca todos os lançamentos vinculados a um cartão específico
    List<Cartao> findByConta(Cartao cartao);
    List<LancamentoCartao> findByConta(Conta conta);   // já existe para conta
}
