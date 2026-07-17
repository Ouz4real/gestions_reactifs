package com.uasz.reactifs_management.controller;

import com.uasz.reactifs_management.dto.DemandeCompteRequest;
import com.uasz.reactifs_management.dto.DemandeCompteResponse;
import com.uasz.reactifs_management.entity.Role;
import com.uasz.reactifs_management.service.DemandeCompteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/demandes-compte")
@RequiredArgsConstructor
public class DemandeCompteController {

    private final DemandeCompteService service;

    // PUBLIC
    @PostMapping("/soumettre")
    public ResponseEntity<DemandeCompteResponse> soumettre(
            @Valid @RequestBody DemandeCompteRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.soumettre(req));
    }

    // ADMIN
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<DemandeCompteResponse>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/en-attente")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<DemandeCompteResponse>> getEnAttente() {
        return ResponseEntity.ok(service.getEnAttente());
    }

    @GetMapping("/en-attente/count")
    public ResponseEntity<Long> countEnAttente() {
        return ResponseEntity.ok((long) service.getEnAttente().size());
    }

    /**
     * Approuver avec rôle optionnel — si roleChoisi est fourni il remplace le rôle demandé
     */
    @PutMapping("/{id}/approuver")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DemandeCompteResponse> approuver(
            @PathVariable Long id,
            @RequestParam(required = false) Role roleChoisi) {
        return ResponseEntity.ok(service.approuver(id, roleChoisi));
    }

    @PutMapping("/{id}/rejeter")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DemandeCompteResponse> rejeter(
            @PathVariable Long id,
            @RequestParam(required = false) String commentaire) {
        return ResponseEntity.ok(service.rejeter(id, commentaire));
    }
}
