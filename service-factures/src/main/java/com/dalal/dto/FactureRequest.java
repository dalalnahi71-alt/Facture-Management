package com.dalal.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import java.util.List;

public class FactureRequest {
    @NotNull
    @Positive
    private Long clientIce;

    @NotNull
    private LocalDate dateEcheance;

    @NotEmpty
    @Valid
    private List<LigneFactureRequest> lignes;

    public Long getClientIce() { return clientIce; }
    public void setClientIce(Long clientIce) { this.clientIce = clientIce; }
    public LocalDate getDateEcheance() { return dateEcheance; }
    public void setDateEcheance(LocalDate dateEcheance) { this.dateEcheance = dateEcheance; }
    public List<LigneFactureRequest> getLignes() { return lignes; }
    public void setLignes(List<LigneFactureRequest> lignes) { this.lignes = lignes; }
}
