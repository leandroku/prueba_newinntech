package com.newinntech.prueba.service;

import org.springframework.stereotype.Service;

import com.newinntech.prueba.DTO.VoterRequest;
import com.newinntech.prueba.DTO.VoterResponse;
import com.newinntech.prueba.exception.ConflictException;
import com.newinntech.prueba.models.Voter;
import com.newinntech.prueba.repository.CandidateRepository;
import com.newinntech.prueba.repository.VoteRepository;
import com.newinntech.prueba.repository.VoterRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.newinntech.prueba.exception.NotFoundException;

import jakarta.transaction.Transactional;

@Service
public class VoterService {

    private final VoterRepository voterRepository;
    private final CandidateRepository candidateRepository;
    private final VoteRepository voteRepository;

    public VoterService(VoterRepository voterRepository,
                        CandidateRepository candidateRepository,
                        VoteRepository voteRepository) {
        this.voterRepository = voterRepository;
        this.candidateRepository = candidateRepository;
        this.voteRepository = voteRepository;
    }

    @Transactional 
    public VoterResponse create(VoterRequest request) {

        if (voterRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException(
                    "Ya existe un votante registrado con el email: " + request.getEmail());
        }

        if (candidateRepository.existsByNameIgnoreCase(request.getName())) {
            throw new ConflictException(
                    "El nombre '" + request.getName() + "' ya está registrado como candidato; "
                            + "un votante no puede ser candidato");
        }

        Voter voter = new Voter(request.getName().trim(), request.getEmail().trim());
        Voter saved = voterRepository.save(voter);

        return VoterResponse.from(saved);
    }

    public Page<VoterResponse> list(String name, String email, Pageable pageable) {
        String nameFilter = (name == null || name.isBlank()) ? null : name.trim();
        String emailFilter = (email == null || email.isBlank()) ? null : email.trim();

        return voterRepository.search(nameFilter, emailFilter, pageable)
                .map(VoterResponse::from); 
    }

    public VoterResponse getById(Long id) {
        Voter voter = voterRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Votante", id));
        return VoterResponse.from(voter);
    }

    @Transactional
    public void delete(Long id) {
        Voter voter = voterRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Votante", id));

        if (voter.isHasVoted() || voteRepository.existsByVoterId(id)) {
            throw new ConflictException(
                    "No se puede eliminar el votante " + id
                            + " porque ya emitió su voto (se perdería la estadística)");
        }

        voterRepository.delete(voter);
    }

}
