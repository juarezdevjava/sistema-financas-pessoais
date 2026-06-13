package com.jbsystem.core.service.core.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jbsystem.core.model.categoria.Categoria;
import com.jbsystem.core.model.enumeration.TipoCategoria;
import com.jbsystem.core.repository.CategoriaRepository;
import com.jbsystem.core.service.core.CategoriaService;
import com.jbsystem.web.exception.custom.ResourseNotFoundException;

@Service
public class CategoriaServiceImpl implements CategoriaService {

    private CategoriaRepository repository;

    public CategoriaServiceImpl(CategoriaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Categoria> getAll() {
        return repository.findAll();
    }

    @Override
    @Transactional
    public void save(Categoria categoria) {
        repository.save(categoria);
    }

    @Override
    @Transactional
    public void update(Categoria categoria) {
        repository.save(categoria);
    }

    @Override
    public Optional<Categoria> getById(Long id) {
        return repository.findById(id);
    }

    @Override
    @Transactional
    public void deletById(Long id) {
        repository.deleteById(id);
    }

    @Override
    public Categoria findByNome(String nome) {
        return repository.findByNome(nome);
    }

    @Override
    public Page<Categoria> getAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Override
    public Categoria buscarOuCriarCategoria(String nome, TipoCategoria tipo) {
        return repository.findOptionalByNome(nome)
            .orElseGet(() -> {
                Categoria nova = new Categoria();
                nova.setNome(nome);
                nova.setTipoCategoria(tipo); // <-- ajuste aqui
                return repository.save(nova);
            });
    }

    @Override
    public Optional<Categoria> buscarPorNomeOptional(String nome) {
        return repository.findOptionalByNome(nome);
    }

}
