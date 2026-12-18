
package com.dalal.service;

import com.dalal.dto.ClientInfo;
import com.dalal.entity.Facture;
import com.dalal.entity.LigneFacture;
import com.dalal.entity.StatutFacture;
import com.dalal.repository.FactureRepository;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class FacturePdfService {

    private final FactureRepository repository;
    private final RestClient clientRestClient;

    private static final PDType1Font BOLD =
            new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

    private static final PDType1Font NORMAL =
            new PDType1Font(Standard14Fonts.FontName.HELVETICA);

    public FacturePdfService(
            FactureRepository repository,
            RestClient.Builder builder,
            @Value("${client.service.url}") String clientServiceUrl) {

        this.repository = repository;

        this.clientRestClient = builder
                .baseUrl(clientServiceUrl)
                .build();
    }

    @Transactional(readOnly = true)
    public byte[] genererFacturePdf(Long id) {

        Facture facture = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Facture introuvable : " + id));

        if (facture.getStatut() == StatutFacture.BROUILLON) {
            throw new IllegalStateException(
                    "Impossible de générer le PDF d'une facture BROUILLON.");
        }

        if (facture.getNumeroFacture() == null
                || facture.getDateEmission() == null) {
            throw new IllegalStateException(
                    "La facture doit être émise avant de générer son PDF.");
        }

        ClientInfo client = recupererClient(facture.getClientIce());

        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {

            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            try (PDPageContentStream content =
                         new PDPageContentStream(document, page)) {

                float y = 790;

                // Title
                writeText(content, BOLD, 22, 50, y, "FACTURE");
                y -= 35;

                // Invoice information
                writeText(content, BOLD, 11, 50, y,
                        "Numero : " + facture.getNumeroFacture());
                y -= 18;

                writeText(content, NORMAL, 10, 50, y,
                        "Date d'emission : " + facture.getDateEmission());
                y -= 18;

                writeText(content, NORMAL, 10, 50, y,
                        "Date d'echeance : "
                                + (facture.getDateEcheance() == null
                                ? "Non definie"
                                : facture.getDateEcheance().toString()));
                y -= 30;

                // Client information
                writeText(content, BOLD, 13, 50, y, "CLIENT");
                y -= 20;

                writeText(content, NORMAL, 10, 50, y,
                        "Raison sociale : " + safe(client.getRaisonSocial()));
                y -= 16;

                writeText(content, NORMAL, 10, 50, y,
                        "Nom : " + safe(client.getName()));
                y -= 16;

                writeText(content, NORMAL, 10, 50, y,
                        "ICE : " + safe(client.getICE()));
                y -= 16;

                writeText(content, NORMAL, 10, 50, y,
                        "Email : " + safe(client.getEmail()));
                y -= 16;

                writeText(content, NORMAL, 10, 50, y,
                        "Adresse : " + safe(client.getAdresse()));
                y -= 30;

                // Invoice lines heading
                writeText(content, BOLD, 12, 50, y, "DETAILS DE LA FACTURE");
                y -= 25;

                writeText(content, BOLD, 9, 50, y, "Designation");
                writeText(content, BOLD, 9, 280, y, "Qte");
                writeText(content, BOLD, 9, 325, y, "Prix HT");
                writeText(content, BOLD, 9, 405, y, "TVA");
                writeText(content, BOLD, 9, 475, y, "Total TTC");

                y -= 10;
                content.moveTo(50, y);
                content.lineTo(545, y);
                content.stroke();

                y -= 20;

                // Invoice lines
                for (LigneFacture ligne : facture.getLignes()) {

                    BigDecimal totalHT = ligne.getPrixHT()
                            .multiply(BigDecimal.valueOf(ligne.getQuantite()))
                            .setScale(2, RoundingMode.HALF_UP);

                    BigDecimal totalTVA = totalHT
                            .multiply(BigDecimal.valueOf(ligne.getTva()))
                            .divide(BigDecimal.valueOf(100), 2,
                                    RoundingMode.HALF_UP);

                    BigDecimal totalTTC = totalHT.add(totalTVA)
                            .setScale(2, RoundingMode.HALF_UP);

                    writeText(content, NORMAL, 9, 50, y,
                            safe(ligne.getDesignation()));

                    writeText(content, NORMAL, 9, 280, y,
                            String.valueOf(ligne.getQuantite()));

                    writeText(content, NORMAL, 9, 325, y,
                            format(ligne.getPrixHT()));

                    writeText(content, NORMAL, 9, 405, y,
                            ligne.getTva() + "%");

                    writeText(content, NORMAL, 9, 475, y,
                            format(totalTTC));

                    y -= 22;

                    if (y < 180) {
                        throw new IllegalStateException(
                                "La facture contient trop de lignes pour "
                                + "cette version du PDF.");
                    }
                }

                y -= 10;

                content.moveTo(350, y);
                content.lineTo(545, y);
                content.stroke();

                y -= 25;

                // Invoice totals
                writeText(content, BOLD, 11, 350, y,
                        "Total HT : " + format(facture.getTotalHT()));
                y -= 20;

                writeText(content, BOLD, 11, 350, y,
                        "Total TVA : " + format(facture.getTotalTVA()));
                y -= 20;

                writeText(content, BOLD, 13, 350, y,
                        "Total TTC : " + format(facture.getTotalTTC()));

                // Footer
                writeText(content, NORMAL, 9, 50, 45,
                        "Document genere automatiquement par Facture Management Platform.");
            }

            document.save(output);
            return output.toByteArray();

        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Erreur lors de la generation du PDF.", exception);
        }
    }

    private ClientInfo recupererClient(Long clientIce) {

        ClientInfo client = clientRestClient.get()
                .uri("/clients/{ice}", clientIce)
                .retrieve()
                .body(ClientInfo.class);

        if (client == null) {
            throw new IllegalStateException(
                    "Impossible de recuperer les informations du client.");
        }

        return client;
    }

    private void writeText(
            PDPageContentStream content,
            PDType1Font font,
            float size,
            float x,
            float y,
            String text) throws IOException {

        content.beginText();
        content.setFont(font, size);
        content.newLineAtOffset(x, y);
        content.showText(text);
        content.endText();
    }

    private String format(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP)
                .toPlainString()
                .replace(".", ",") + " MAD";
    }

    private String safe(Object value) {
        return value == null ? "-" : value.toString();
    }
}
