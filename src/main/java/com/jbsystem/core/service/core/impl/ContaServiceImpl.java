package com.jbsystem.core.service.core.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.jbsystem.core.model.categoria.Categoria;
import com.jbsystem.core.model.conta.Conta;
import com.jbsystem.core.repository.ContaRepository;
import com.jbsystem.core.service.core.ContaService;

import jakarta.transaction.Transactional;

@Service
public class ContaServiceImpl implements ContaService {

    private ContaRepository repository;

    public ContaServiceImpl(ContaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Conta> listarTodas() {
        return repository.findAll();
    }

    @Override
    public Optional<Conta> buscarPorId(Long id) {
        return repository.findById(id);
    }

    @Override
    @Transactional
    public Conta salvar(Conta conta) {
        return repository.save(conta);
    }

    @Override
    @Transactional
    public Conta atualizar(Long id, Conta contaAtualizada) {
        return repository.findById(id)
                .map(conta -> {
                    conta.setNome(contaAtualizada.getNome());
                    conta.setSaldo(contaAtualizada.getSaldo());
                    return repository.save(conta);
                })
                .orElseThrow(() -> new RuntimeException("Conta não encontrada"));
    }

    @Override
    @Transactional
    public void deletar(Long id) {
        repository.deleteById(id);
    }

    @Override
    public Page<Conta> getAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Override
    public Conta findByNome(String nome) {
        return repository.findByNome(nome);
    }

}
