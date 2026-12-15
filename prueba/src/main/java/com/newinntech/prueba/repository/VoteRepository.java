package com.newinntech.prueba.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.newinntech.prueba.models.Vote;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface VoteRepository extends JpaRepository<Vote, Long> {

    boolean existsByVoterId(Long voterId);

    boolean existsByCandidateId(Long candidateId);

    @Query("""
            SELECT c.id, c.name, c.party, COUNT(v)
            FROM Vote v
            JOIN v.candidate c
            GROUP BY c.id, c.name, c.party
            """)
    List<Object[]> countVotesByCandidate();

    Page<Vote> findAll(Pageable pageable);

}
