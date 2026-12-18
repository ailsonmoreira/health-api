package com.healthcare.api.controller;

import com.healthcare.api.dto.CitizenResponseDTO;
import com.healthcare.api.dto.ResidenceCreateDTO;
import com.healthcare.api.dto.ResidenceResponseDTO;
import com.healthcare.api.dto.ResidenceUpdateDTO;
import com.healthcare.api.service.ResidenceService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/residences")
public class ResidenceController {

    private final ResidenceService service;

    public ResidenceController(ResidenceService service) {
        this.service = service;
    }

    // CREATE
    @PostMapping
    public ResponseEntity<ResidenceResponseDTO> create(
            @RequestBody ResidenceCreateDTO dto
    ) {

        System.out.println("RESIDENCE CONTROLLER");
        ResidenceResponseDTO response = service.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<Page<ResidenceResponseDTO>> findAll(Pageable pageable) {
        return ResponseEntity.ok(service.findAll(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public ResponseEntity<ResidenceResponseDTO> findById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                service.findById(id)
        );
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<ResidenceResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody ResidenceUpdateDTO dto
    ) {
        return ResponseEntity.ok(service.update(id, dto));
    }
}