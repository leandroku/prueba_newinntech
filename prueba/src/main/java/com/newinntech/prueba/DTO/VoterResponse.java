package com.newinntech.prueba.DTO;

import com.newinntech.prueba.models.Voter;

public class VoterResponse {

    private Long id;
    private String name;
    private String email;
    private boolean hasVoted;

    public VoterResponse() {
    }

    public static VoterResponse from(Voter voter) {
        VoterResponse dto = new VoterResponse();
        dto.id = voter.getId();
        dto.name = voter.getName();
        dto.email = voter.getEmail();
        dto.hasVoted = voter.isHasVoted();
        return dto;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public boolean isHasVoted() {
        return hasVoted;
    }

}
