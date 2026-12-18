package com.dalal.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class LigneFactureRequest {
    @NotBlank
    private String designation;

    @Positive(message = "La quantité doit être supérieure à zéro")
    private int quantite;

    @NotNull
    @DecimalMin(value = "0.01", message = "Le prix unitaire HT doit être supérieur à zéro")
    private BigDecimal prixHT;

    @Min(0)
    @Max(100)
    private int tva;

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }
    public BigDecimal getPrixHT() { return prixHT; }
    public void setPrixHT(BigDecimal prixHT) { this.prixHT = prixHT; }
    public int getTva() { return tva; }
    public void setTva(int tva) { this.tva = tva; }
}
