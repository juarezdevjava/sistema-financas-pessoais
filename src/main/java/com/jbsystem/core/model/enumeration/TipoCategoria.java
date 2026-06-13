package com.jbsystem.core.model.enumeration;

public enum TipoCategoria {

    DESPESA("Despesa"),
	RECEITA("Receita");

    private String descricao;

    private TipoCategoria(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

}
