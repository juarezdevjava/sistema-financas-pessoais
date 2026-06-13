package com.jbsystem.core.model.enumeration;

public enum TipoInvestimento {

    POUPANCA("Poupanca"),
    RENDA_FIXA("Renda Fixa"),
    RENDA_VARIAVEL("Renda Variavel");

    private String descricao;

    private TipoInvestimento(String descricao) {
        this.descricao = descricao;
    }

}
