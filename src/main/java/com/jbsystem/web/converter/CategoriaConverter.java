package com.jbsystem.web.converter;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

import com.jbsystem.core.model.categoria.Categoria;
import com.jbsystem.core.service.core.CategoriaService;

import jakarta.persistence.EntityNotFoundException;

@Component
public class CategoriaConverter implements Converter<String, Categoria> {

    private final CategoriaService categoriaService;

    public CategoriaConverter(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @Override
    public Categoria convert(String id) {
        return categoriaService.getById(Long.valueOf(id))
        .orElseThrow(() -> new EntityNotFoundException("Categoria não encontrada"));
    }
}
