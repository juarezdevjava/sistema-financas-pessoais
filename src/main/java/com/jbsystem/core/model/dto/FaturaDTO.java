package com.jbsystem.core.model.dto;

import java.math.BigDecimal;
import java.time.YearMonth;

public class FaturaDTO {
    private YearMonth mesAno;
    private BigDecimal valorTotal;
    private boolean paga;

    public FaturaDTO(YearMonth mesAno, BigDecimal valorTotal, boolean paga) {
        this.mesAno = mesAno;
        this.valorTotal = valorTotal;
        this.paga = paga;
    }

    public YearMonth getMesAno() {
        return mesAno;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public boolean getPaga() {   // ? getter para boolean
        return paga;
    }

    public void setPaga(boolean paga) {
        this.paga = paga;
    }
}