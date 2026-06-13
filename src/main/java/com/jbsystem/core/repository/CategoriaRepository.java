package com.jbsystem.core.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jbsystem.core.model.categoria.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    Categoria findByNome(String nome);

    Optional<Categoria> findOptionalByNome(String nome);

}
