package com.newinntech.prueba.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.newinntech.prueba.DTO.StatisticsResponse;
import com.newinntech.prueba.DTO.VoteRequest;
import com.newinntech.prueba.DTO.VoteResponse;
import com.newinntech.prueba.exception.ConflictException;
import com.newinntech.prueba.models.Candidate;
import com.newinntech.prueba.models.Vote;
import com.newinntech.prueba.models.Voter;
import com.newinntech.prueba.repository.CandidateRepository;
import com.newinntech.prueba.repository.VoteRepository;
import com.newinntech.prueba.repository.VoterRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.newinntech.prueba.exception.NotFoundException;

import jakarta.transaction.Transactional;

@Service
public class VoteService {

    private final VoteRepository voteRepository;
    private final VoterRepository voterRepository;
    private final CandidateRepository candidateRepository;

    public VoteService(VoteRepository voteRepository,VoterRepository voterRepository,CandidateRepository candidateRepository) {
        this.voteRepository = voteRepository;
        this.voterRepository = voterRepository;
        this.candidateRepository = candidateRepository;
    }

    @Transactional
    public VoteResponse create(VoteRequest request) {

        Voter voter = voterRepository.findById(request.getVoterId())
                .orElseThrow(() -> new NotFoundException("Votante", request.getVoterId()));

        Candidate candidate = candidateRepository.findById(request.getCandidateId())
                .orElseThrow(() -> new NotFoundException("Candidato", request.getCandidateId()));

        if (voter.isHasVoted()) {
            throw new ConflictException(
                    "El votante " + voter.getId() + " (" + voter.getName()
                            + ") ya ha emitido su voto");
        }

        Vote vote = new Vote(voter, candidate);
        voteRepository.save(vote);

        voter.setHasVoted(true);
        voterRepository.save(voter);

        candidate.incrementVotes();
        candidateRepository.save(candidate);

        return VoteResponse.from(vote);
    }

    public Page<VoteResponse> list(Pageable pageable) {
        return voteRepository.findAll(pageable).map(VoteResponse::from);
    }

    public StatisticsResponse getStatistics() {


        long totalVotes = voteRepository.count();                    
        long totalVoters = voterRepository.count();                  
        long votersWhoVoted = voterRepository.countByHasVoted(true); 

        List<Object[]> rows = voteRepository.countVotesByCandidate();
        Map<Long, Long> votesByCandidateId = new HashMap<>();
        for (Object[] row : rows) {
            votesByCandidateId.put((Long) row[0], (Long) row[3]);
        }

        double participation = totalVoters == 0
                ? 0.0
                : round2((votersWhoVoted * 100.0) / totalVoters);

        List<StatisticsResponse.CandidateStatistic> results = new ArrayList<>();
        for (Candidate c : candidateRepository.findAll()) {
            long votes = votesByCandidateId.getOrDefault(c.getId(), 0L);
            double percentage = totalVotes == 0
                    ? 0.0
                    : round2((votes * 100.0) / totalVotes);
            results.add(new StatisticsResponse.CandidateStatistic(
                    c.getId(), c.getName(), c.getParty(), votes, percentage));
        }
        results.sort((a, b) -> Long.compare(b.getVotes(), a.getVotes()));

        StatisticsResponse stats = new StatisticsResponse();
        stats.setTotalVotes(totalVotes);
        stats.setTotalVoters(totalVoters);
        stats.setVotersWhoVoted(votersWhoVoted);
        stats.setParticipationPercentage(participation);
        stats.setResults(results);
        return stats;
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

}
