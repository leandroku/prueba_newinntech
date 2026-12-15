package com.newinntech.prueba.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.newinntech.prueba.models.Voter;

@Repository
public interface VoterRepository extends JpaRepository<Voter, Long> {

    boolean existsByEmail(String email);

        @Query("""
            SELECT v FROM Voter v
            WHERE (:name IS NULL OR LOWER(v.name) LIKE LOWER(CONCAT('%', :name, '%')))
              AND (:email IS NULL OR LOWER(v.email) LIKE LOWER(CONCAT('%', :email, '%')))
            """)
    Page<Voter> search(@Param("name") String name,
                       @Param("email") String email,
                       Pageable pageable);

    long countByHasVoted(boolean hasVoted);

    boolean existsByNameIgnoreCase(String name);

}
