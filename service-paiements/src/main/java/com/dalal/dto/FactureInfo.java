package com.dalal.dto;

import java.math.BigDecimal;

public class FactureInfo {
    private Long id;
    private BigDecimal totalTTC;
    private String statut;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public BigDecimal getTotalTTC() { return totalTTC; }
    public void setTotalTTC(BigDecimal totalTTC) { this.totalTTC = totalTTC; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
}
