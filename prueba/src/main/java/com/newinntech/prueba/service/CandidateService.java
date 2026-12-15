package com.newinntech.prueba.service;

import org.springframework.stereotype.Service;

import com.newinntech.prueba.DTO.CandidateRequest;
import com.newinntech.prueba.DTO.CandidateResponse;
import com.newinntech.prueba.exception.ConflictException;
import com.newinntech.prueba.models.Candidate;
import com.newinntech.prueba.repository.CandidateRepository;
import com.newinntech.prueba.repository.VoteRepository;
import com.newinntech.prueba.repository.VoterRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.newinntech.prueba.exception.NotFoundException;

import jakarta.transaction.Transactional;

@Service
public class CandidateService {

    private final CandidateRepository candidateRepository;
    private final VoterRepository voterRepository;
    private final VoteRepository voteRepository;

    public CandidateService(CandidateRepository candidateRepository,
                            VoterRepository voterRepository,
                            VoteRepository voteRepository) {
        this.candidateRepository = candidateRepository;
        this.voterRepository = voterRepository;
        this.voteRepository = voteRepository;
    }

    @Transactional
    public CandidateResponse create(CandidateRequest request) {

        if (voterRepository.existsByNameIgnoreCase(request.getName())) {
            throw new ConflictException(
                    "El nombre '" + request.getName() + "' ya está registrado como votante; "
                            + "un candidato no puede ser votante");
        }

        String party = (request.getParty() == null || request.getParty().isBlank())
                ? null : request.getParty().trim();

        Candidate candidate = new Candidate(request.getName().trim(), party);
        Candidate saved = candidateRepository.save(candidate);

        return CandidateResponse.from(saved);
    }


    public Page<CandidateResponse> list(String name, String party, Pageable pageable) {
        String nameFilter = (name == null || name.isBlank()) ? null : name.trim();
        String partyFilter = (party == null || party.isBlank()) ? null : party.trim();

        return candidateRepository.search(nameFilter, partyFilter, pageable)
                .map(CandidateResponse::from);
    }

    public CandidateResponse getById(Long id) {
        Candidate candidate = candidateRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Candidato", id));
        return CandidateResponse.from(candidate);
    }

    @Transactional
    public void delete(Long id) {
        Candidate candidate = candidateRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Candidato", id));

        // INTEGRIDAD DE DATOS: si ya tiene votos no se puede borrar,
        // porque quedarían votos "huérfanos" y las estadísticas se romperían.
        if (candidate.getVotes() > 0 || voteRepository.existsByCandidateId(id)) {
            throw new ConflictException(
                    "No se puede eliminar el candidato " + id
                            + " porque ya recibió votos (se perdería la estadística)");
        }

        candidateRepository.delete(candidate);
    }

}
