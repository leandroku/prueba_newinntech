package com.newinntech.prueba.DTO;

import com.newinntech.prueba.models.Candidate;

public class CandidateResponse {

    private Long id;
    private String name;
    private String party;   
    private int votes;      

    public CandidateResponse() {
    }

    public static CandidateResponse from(Candidate candidate) {
        CandidateResponse dto = new CandidateResponse();
        dto.id = candidate.getId();
        dto.name = candidate.getName();
        dto.party = candidate.getParty();
        dto.votes = candidate.getVotes();
        return dto;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getParty() {
        return party;
    }

    public int getVotes() {
        return votes;
    }

}
