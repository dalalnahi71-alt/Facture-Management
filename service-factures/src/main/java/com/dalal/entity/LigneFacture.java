package com.dalal.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "ligne_facture")
public class LigneFacture {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String designation;

    @Column(nullable = false)
    private int quantite;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal prixHT;

    @Column(nullable = false)
    private int tva;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "facture_id", nullable = false)
    @JsonIgnore
    private Facture facture;

    public LigneFacture() {}

    public Long getId() { return id; }
    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }
    public BigDecimal getPrixHT() { return prixHT; }
    public void setPrixHT(BigDecimal prixHT) { this.prixHT = prixHT; }
    public int getTva() { return tva; }
    public void setTva(int tva) { this.tva = tva; }
    public Facture getFacture() { return facture; }
    public void setFacture(Facture facture) { this.facture = facture; }
}
