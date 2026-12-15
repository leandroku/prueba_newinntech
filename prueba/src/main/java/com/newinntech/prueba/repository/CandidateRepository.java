package com.newinntech.prueba.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.newinntech.prueba.models.Candidate;

@Repository
public interface CandidateRepository extends JpaRepository<Candidate, Long> {

   boolean existsByNameIgnoreCase(String name);
   @Query("""
            SELECT c FROM Candidate c
            WHERE (:name IS NULL OR LOWER(c.name) LIKE LOWER(CONCAT('%', :name, '%')))
            AND (:party IS NULL OR LOWER(c.party) LIKE LOWER(CONCAT('%', :party, '%')))
            """)
    Page<Candidate> search(@Param("name") String name,
                        @Param("party") String party,
                        Pageable pageable); 

}
