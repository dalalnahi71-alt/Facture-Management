
package com.dalal.controller;

import com.dalal.dto.PaiementRequest;
import com.dalal.entity.Paiement;
import com.dalal.service.PaiementService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/paiements")
public class PaiementController {

    private final PaiementService service;

    public PaiementController(PaiementService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Paiement> creer(
            @Valid @RequestBody PaiementRequest request) {

        Paiement paiement = service.creerPaiement(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(paiement);
    }

    @GetMapping
    public List<Paiement> getAll() {
        return service.getAllPaiements();
    }

    @GetMapping("/{id}")
    public Paiement getById(@PathVariable Long id) {
        return service.getPaiementById(id);
    }

    @PutMapping("/{id}")
    public Paiement modifier(
            @PathVariable Long id,
            @Valid @RequestBody PaiementRequest request) {

        return service.modifierPaiement(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {

        service.supprimerPaiement(id);

        return ResponseEntity.noContent().build();
    }
}
