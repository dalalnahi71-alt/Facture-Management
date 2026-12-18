
package com.dalal.controller;

import com.dalal.dto.FactureRequest;
import com.dalal.entity.Facture;
import com.dalal.service.FactureService;
import com.dalal.service.FacturePdfService;

import jakarta.validation.Valid;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/factures")
public class FactureController {

    private final FactureService service;
    private final FacturePdfService pdfService;

    public FactureController(
            FactureService service,
            FacturePdfService pdfService) {
        this.service = service;
        this.pdfService = pdfService;
    }

    @PostMapping
    public ResponseEntity<Facture> creer(
            @Valid @RequestBody FactureRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.creerFacture(request));
    }

    @GetMapping
    public List<Facture> getAll() {
        return service.getAllFactures();
    }

    @GetMapping("/{id}")
    public Facture getById(@PathVariable Long id) {
        return service.getFactureById(id);
    }

    @PutMapping("/{id}")
    public Facture modifier(
            @PathVariable Long id,
            @Valid @RequestBody FactureRequest request) {
        return service.modifierFacture(id, request);
    }

    @PutMapping("/{id}/emettre")
    public Facture emettre(@PathVariable Long id) {
        return service.emettreFacture(id);
    }

    @PutMapping("/{id}/paiement")
    public Facture actualiserPaiement(
            @PathVariable Long id,
            @RequestParam BigDecimal totalPaye) {
        return service.marquerPaiement(id, totalPaye);
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<ByteArrayResource> genererPdf(
            @PathVariable Long id) {

        byte[] pdf = pdfService.genererFacturePdf(id);

        ByteArrayResource resource = new ByteArrayResource(pdf);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=facture-" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(pdf.length)
                .body(resource);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        service.supprimerFacture(id);
        return ResponseEntity.noContent().build();
    }
}
