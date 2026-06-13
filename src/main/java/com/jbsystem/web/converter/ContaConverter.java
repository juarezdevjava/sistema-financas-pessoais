package com.jbsystem.web.converter;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

import com.jbsystem.core.model.conta.Conta;
import com.jbsystem.core.service.core.ContaService;

@Component
public class ContaConverter implements Converter<String, Conta> {

    private final ContaService contaService;

    public ContaConverter(ContaService contaService) {
        this.contaService = contaService;
    }

    @Override
    public Conta convert(String id) {
        return contaService.buscarPorId(Long.valueOf(id)).get();
    }
}
