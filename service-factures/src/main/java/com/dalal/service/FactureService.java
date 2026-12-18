
package com.dalal.service;

import com.dalal.dto.ClientInfo;
import com.dalal.dto.FactureRequest;
import com.dalal.dto.LigneFactureRequest;
import com.dalal.entity.*;
import com.dalal.repository.FactureRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.HttpClientErrorException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class FactureService {

    private final FactureRepository repository;
    private final RestClient clientRestClient;

    public FactureService(
            FactureRepository repository,
            RestClient.Builder builder,
            @Value("${client.service.url}") String clientServiceUrl) {

        this.repository = repository;
        this.clientRestClient = builder
                .baseUrl(clientServiceUrl)
                .build();
    }

    private void verifierClientExiste(Long clientIce) {

        try {
            ClientInfo client = clientRestClient.get()
                    .uri("/clients/{ice}", clientIce)
                    .retrieve()
                    .body(ClientInfo.class);

            if (client == null || client.getICE() == null
                    || !clientIce.equals(client.getICE())) {
                throw new IllegalStateException(
                        "Client introuvable avec ICE : " + clientIce);
            }

        } catch (HttpClientErrorException.NotFound exception) {
            throw new IllegalArgumentException(
                    "Aucun client trouvé avec ICE : " + clientIce);

        } catch (RestClientException exception) {
            throw new IllegalStateException(
                    "Impossible de contacter Client Service. Vérifiez qu'il est démarré.",
                    exception);
        }
    }

    public Facture creerFacture(FactureRequest request) {

        // 1. Verify that the client exists
        verifierClientExiste(request.getClientIce());

        // 2. Create the invoice
        Facture facture = new Facture();
        facture.setClientIce(request.getClientIce());
        facture.setDateEcheance(request.getDateEcheance());
        facture.setStatut(StatutFacture.BROUILLON);

        // 3. Add invoice lines
        remplacerLignes(facture, request.getLignes());

        // 4. Calculate totals
        calculerTotaux(facture);

        // 5. Save invoice
        return repository.save(facture);
    }

    public List<Facture> getAllFactures() {
        List<Facture> factures = repository.findAll();
        factures.forEach(this::actualiserRetard);
        return factures;
    }

    public Facture getFactureById(Long id) {
        Facture facture = trouver(id);
        actualiserRetard(facture);
        return facture;
    }

    public Facture modifierFacture(Long id, FactureRequest request) {

        Facture facture = trouver(id);

        if (facture.getStatut() != StatutFacture.BROUILLON) {
            throw new IllegalStateException(
                    "Seules les factures BROUILLON peuvent être modifiées.");
        }

        // Verify the new client before modifying the invoice
        verifierClientExiste(request.getClientIce());

        facture.setClientIce(request.getClientIce());
        facture.setDateEcheance(request.getDateEcheance());

        remplacerLignes(facture, request.getLignes());
        calculerTotaux(facture);

        return repository.save(facture);
    }

    public Facture emettreFacture(Long id) {

        Facture facture = trouver(id);

        if (facture.getStatut() != StatutFacture.BROUILLON) {
            throw new IllegalStateException(
                    "Seule une facture BROUILLON peut être émise.");
        }

        if (facture.getLignes().isEmpty()) {
            throw new IllegalStateException(
                    "Une facture doit contenir au moins une ligne.");
        }

        facture.setDateEmission(LocalDate.now());

        // Unique invoice number assigned at issuance
        facture.setNumeroFacture(
                "FAC-" + String.format("%06d", facture.getId()));

        facture.setStatut(StatutFacture.EMISE);

        return repository.save(facture);
    }

    public Facture marquerPaiement(Long id, BigDecimal totalPaye) {

        Facture facture = trouver(id);

        if (facture.getStatut() == StatutFacture.BROUILLON) {
            throw new IllegalStateException(
                    "Une facture BROUILLON ne peut pas être payée.");
        }

        if (totalPaye == null || totalPaye.signum() < 0) {
            throw new IllegalArgumentException(
                    "Le total payé doit être positif ou nul.");
        }

        int comparaison = totalPaye.setScale(2, RoundingMode.HALF_UP)
                .compareTo(facture.getTotalTTC());

        if (comparaison > 0) {
            throw new IllegalArgumentException(
                    "Le total des paiements dépasse le total TTC.");
        }

        if (comparaison == 0) {
            facture.setStatut(StatutFacture.PAYEE);
        } else {
            facture.setStatut(
                    facture.getDateEcheance() != null
                    && facture.getDateEcheance().isBefore(LocalDate.now())
                    ? StatutFacture.EN_RETARD
                    : StatutFacture.EMISE);
        }

        return repository.save(facture);
    }

    public void supprimerFacture(Long id) {

        Facture facture = trouver(id);

        if (facture.getStatut() != StatutFacture.BROUILLON) {
            throw new IllegalStateException(
                    "Seules les factures BROUILLON peuvent être supprimées.");
        }

        repository.delete(facture);
    }

    private Facture trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Facture introuvable : " + id));
    }

    private void actualiserRetard(Facture facture) {

        if (facture.getStatut() == StatutFacture.EMISE
                && facture.getDateEcheance() != null
                && facture.getDateEcheance().isBefore(LocalDate.now())) {

            facture.setStatut(StatutFacture.EN_RETARD);
            repository.save(facture);
        }
    }

    private void remplacerLignes(
            Facture facture,
            List<LigneFactureRequest> requests) {

        facture.remplacerLignes(
                requests.stream().map(this::convertirLigne).toList());
    }

    private LigneFacture convertirLigne(LigneFactureRequest request) {

        LigneFacture ligne = new LigneFacture();

        ligne.setDesignation(request.getDesignation());
        ligne.setQuantite(request.getQuantite());
        ligne.setPrixHT(
                request.getPrixHT().setScale(2, RoundingMode.HALF_UP));
        ligne.setTva(request.getTva());

        return ligne;
    }

    private void calculerTotaux(Facture facture) {

        BigDecimal totalHT = BigDecimal.ZERO;
        BigDecimal totalTVA = BigDecimal.ZERO;

        for (LigneFacture ligne : facture.getLignes()) {

            BigDecimal ligneHT = ligne.getPrixHT()
                    .multiply(BigDecimal.valueOf(ligne.getQuantite()))
                    .setScale(2, RoundingMode.HALF_UP);

            BigDecimal ligneTVA = ligneHT
                    .multiply(BigDecimal.valueOf(ligne.getTva()))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

            totalHT = totalHT.add(ligneHT);
            totalTVA = totalTVA.add(ligneTVA);
        }

        facture.setTotalHT(totalHT.setScale(2, RoundingMode.HALF_UP));
        facture.setTotalTVA(totalTVA.setScale(2, RoundingMode.HALF_UP));
        facture.setTotalTTC(
                totalHT.add(totalTVA).setScale(2, RoundingMode.HALF_UP));
    }
}
