package com.jbsystem.core.service.core;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.jbsystem.core.model.lancamento.Lancamento;

public interface LancamentoService {

    public Lancamento salvar(Lancamento lancamento);

    public Lancamento atualizar(Integer id, Lancamento novoLancamento);

    public Page<Lancamento> getAll(Pageable pageable);

    public Optional<Lancamento> getById(Integer id);

    public void deletar(Integer id);

    public List<Lancamento> filtrar(LocalDate dataInicio, LocalDate dataFim, String texto);
}
