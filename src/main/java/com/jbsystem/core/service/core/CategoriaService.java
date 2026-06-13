package com.jbsystem.core.service.core;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.jbsystem.core.model.categoria.Categoria;
import com.jbsystem.core.model.enumeration.TipoCategoria;

public interface CategoriaService {

    List<Categoria> getAll();

    Page<Categoria> getAll(Pageable pageable);

    void save (Categoria categoria);

    void update (Categoria categoria);

    Optional<Categoria> getById(Long id);

    Categoria findByNome(String nome);

    Optional<Categoria> buscarPorNomeOptional(String nome);

    Categoria buscarOuCriarCategoria(String nome, TipoCategoria tipo);

    void deletById(Long id);

    // List<Categoria> saveAll(List<Categoria> categoriaList);

    // Page<Categoria> findByNomeIgnoreCase(String keyword, Pageable pageable);
}
