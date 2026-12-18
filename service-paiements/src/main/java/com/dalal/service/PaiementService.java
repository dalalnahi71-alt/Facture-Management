
package com.dalal.service;

import com.dalal.dto.FactureInfo;
import com.dalal.dto.PaiementRequest;
import com.dalal.entity.Paiement;
import com.dalal.repository.PaiementRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@Transactional
public class PaiementService {

    private final PaiementRepository repository;
    private final RestClient factureClient;

    public PaiementService(
            PaiementRepository repository,
            RestClient.Builder builder,
            @Value("${facture.service.url}") String factureServiceUrl) {

        this.repository = repository;

        this.factureClient = builder
                .baseUrl(factureServiceUrl)
                .build();
    }

    // CREATE PAYMENT
    public Paiement creerPaiement(PaiementRequest request) {

        BigDecimal montant = arrondir(request.getMontant());

        FactureInfo facture = obtenirFacture(request.getIdFacture());

        verifierFacturePayable(facture);

        BigDecimal dejaPaye = totalPaye(request.getIdFacture());

        verifierPlafond(
                dejaPaye.add(montant),
                facture.getTotalTTC()
        );

        Paiement paiement = new Paiement();

        paiement.setMontant(montant);
        paiement.setDatePaiement(request.getDatePaiement());
        paiement.setMode(request.getMode());
        paiement.setIdFacture(request.getIdFacture());

        Paiement enregistre = repository.save(paiement);

        synchroniserStatutFacture(request.getIdFacture());

        return enregistre;
    }

    // GET ALL PAYMENTS
    @Transactional(readOnly = true)
    public List<Paiement> getAllPaiements() {
        return repository.findAll();
    }

    // GET PAYMENT BY ID
    @Transactional(readOnly = true)
    public Paiement getPaiementById(Long id) {

        return repository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Paiement introuvable : " + id
                        )
                );
    }

    // UPDATE PAYMENT
    public Paiement modifierPaiement(
            Long id,
            PaiementRequest request) {

        Paiement existant = getPaiementById(id);

        Long ancienneFactureId = existant.getIdFacture();
        Long nouvelleFactureId = request.getIdFacture();

        FactureInfo nouvelleFacture = obtenirFacture(nouvelleFactureId);

        boolean memeFacture =
                ancienneFactureId.equals(nouvelleFactureId);

        // A paid invoice can be edited only when modifying
        // an existing payment on that same invoice.
        if (!memeFacture || !"PAYEE".equals(nouvelleFacture.getStatut())) {
            verifierFacturePayable(nouvelleFacture);
        }

        BigDecimal ancienMontant = existant.getMontant();
        BigDecimal nouveauMontant = arrondir(request.getMontant());

        BigDecimal totalDejaPaye = totalPaye(nouvelleFactureId);

        if (memeFacture) {
            totalDejaPaye = totalDejaPaye.subtract(ancienMontant);
        }

        verifierPlafond(
                totalDejaPaye.add(nouveauMontant),
                nouvelleFacture.getTotalTTC()
        );

        existant.setMontant(nouveauMontant);
        existant.setDatePaiement(request.getDatePaiement());
        existant.setMode(request.getMode());
        existant.setIdFacture(nouvelleFactureId);

        Paiement modifie = repository.save(existant);

        // Recalculate the old invoice status.
        synchroniserStatutFacture(ancienneFactureId);

        // If the payment was moved, recalculate the new invoice too.
        if (!memeFacture) {
            synchroniserStatutFacture(nouvelleFactureId);
        }

        return modifie;
    }

    // DELETE PAYMENT
    public void supprimerPaiement(Long id) {

        Paiement paiement = getPaiementById(id);

        Long factureId = paiement.getIdFacture();

        repository.delete(paiement);

        // Recalculate invoice status after deletion.
        synchroniserStatutFacture(factureId);
    }

    // GET INVOICE FROM FACTURE SERVICE
    private FactureInfo obtenirFacture(Long idFacture) {

        FactureInfo facture = factureClient.get()
                .uri("/factures/{id}", idFacture)
                .retrieve()
                .body(FactureInfo.class);

        if (facture == null
                || facture.getTotalTTC() == null
                || facture.getStatut() == null) {

            throw new IllegalStateException(
                    "Facture ou informations de paiement introuvables."
            );
        }

        return facture;
    }

    // VERIFY THAT THE INVOICE CAN RECEIVE A PAYMENT
    private void verifierFacturePayable(FactureInfo facture) {

        String statut = facture.getStatut();

        if ("BROUILLON".equals(statut)) {
            throw new IllegalStateException(
                    "Impossible de payer une facture BROUILLON. Émettez-la d'abord."
            );
        }

        if ("PAYEE".equals(statut)) {
            throw new IllegalStateException(
                    "Cette facture est déjà entièrement payée."
            );
        }

        if (!"EMISE".equals(statut) && !"EN_RETARD".equals(statut)) {
            throw new IllegalStateException(
                    "Statut de facture non autorisé pour un paiement : " + statut
            );
        }
    }

    // CHECK THAT PAYMENTS DO NOT EXCEED TOTAL TTC
    private void verifierPlafond(
            BigDecimal totalApresPaiement,
            BigDecimal totalTTC) {

        BigDecimal total = arrondir(totalApresPaiement);
        BigDecimal factureTotal = arrondir(totalTTC);

        if (total.compareTo(factureTotal) > 0) {
            throw new IllegalArgumentException(
                    "Le paiement dépasse le montant restant à payer."
            );
        }
    }

    // CALCULATE TOTAL ALREADY PAID
    private BigDecimal totalPaye(Long idFacture) {

        BigDecimal total = repository.calculerTotalPaye(idFacture);

        return total == null
                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : arrondir(total);
    }

    // ROUND MONEY TO TWO DECIMAL PLACES
    private BigDecimal arrondir(BigDecimal montant) {
        return montant.setScale(2, RoundingMode.HALF_UP);
    }

    // SYNCHRONIZE PAYMENT STATUS WITH FACTURE SERVICE
    private void synchroniserStatutFacture(Long idFacture) {

        BigDecimal total = totalPaye(idFacture);

        factureClient.put()
                .uri(uriBuilder -> uriBuilder
                        .path("/factures/{id}/paiement")
                        .queryParam("totalPaye", total.toPlainString())
                        .build(idFacture))
                .retrieve()
                .toBodilessEntity();
    }
}
