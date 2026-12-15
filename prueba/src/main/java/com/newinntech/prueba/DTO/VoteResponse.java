package com.newinntech.prueba.DTO;

import com.newinntech.prueba.models.Vote;

public class VoteResponse {

    private Long id;
    private Long voterId;
    private String voterName;
    private Long candidateId;
    private String candidateName;
    private String votedAt;  

    public VoteResponse() {
    }

    public static VoteResponse from(Vote vote) {
        VoteResponse dto = new VoteResponse();
        dto.id = vote.getId();
        dto.voterId = vote.getVoter().getId();
        dto.voterName = vote.getVoter().getName();
        dto.candidateId = vote.getCandidate().getId();
        dto.candidateName = vote.getCandidate().getName();
        dto.votedAt = vote.getVotedAt() != null ? vote.getVotedAt().toString() : null;
        return dto;
    }

    public Long getId() {
        return id;
    }

    public Long getVoterId() {
        return voterId;
    }

    public String getVoterName() {
        return voterName;
    }

    public Long getCandidateId() {
        return candidateId;
    }

    public String getCandidateName() {
        return candidateName;
    }

    public String getVotedAt() {
        return votedAt;
    }

}
