package com.jbsystem.core.service.core;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.jbsystem.core.model.conta.Conta;

public interface ContaService {

    public List<Conta> listarTodas();

    Page<Conta> getAll(Pageable pageable);

    public Optional<Conta> buscarPorId(Long id);

    public Conta findByNome(String nome);

    public Conta salvar(Conta conta);

    public Conta atualizar(Long id, Conta contaAtualizada);

    public void deletar(Long id);

}
