package com.newinntech.prueba.controller;

import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;


import com.newinntech.prueba.DTO.StatisticsResponse;
import com.newinntech.prueba.DTO.VoteRequest;
import com.newinntech.prueba.DTO.VoteResponse;
import com.newinntech.prueba.service.VoteService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/votes")
public class VoteController {

    private final VoteService voteService;

    public VoteController(VoteService voteService) {
        this.voteService = voteService;
    }

    @PostMapping
    public ResponseEntity<VoteResponse> create(@Valid @RequestBody VoteRequest request) {
        VoteResponse created = voteService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);   // 201
    }

    @GetMapping("/statistics")
    public ResponseEntity<StatisticsResponse> statistics() {
        return ResponseEntity.ok(voteService.getStatistics());
    }

    @GetMapping
    public ResponseEntity<Page<VoteResponse>> list(
            @PageableDefault(size = 10, sort = "votedAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
        Page<VoteResponse> page = voteService.list(pageable);
        return ResponseEntity.ok(page);
    }

}
