package com.newinntech.prueba.controller;

import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;


import com.newinntech.prueba.DTO.VoterRequest;
import com.newinntech.prueba.DTO.VoterResponse;
import com.newinntech.prueba.service.VoterService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/voters")
public class VoterController {

    private final VoterService voterService;

    public VoterController(VoterService voterService) {
        this.voterService = voterService;
    }

    @PostMapping
    public ResponseEntity<VoterResponse> create(@Valid @RequestBody VoterRequest request) {
        VoterResponse created = voterService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<Page<VoterResponse>> list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email,
            // @PageableDefault: valores por defecto de paginación
            @PageableDefault(size = 10, sort = "name", direction = Sort.Direction.ASC)
            Pageable pageable) {

        Page<VoterResponse> page = voterService.list(name, email, pageable);
        return ResponseEntity.ok(page);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VoterResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(voterService.getById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        voterService.delete(id);
        return ResponseEntity.noContent().build();   // 204
    }

}
