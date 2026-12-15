package com.newinntech.prueba.DTO;

import jakarta.validation.constraints.NotNull;

public class VoteRequest {

    @NotNull(message = "El voterId es obligatorio")
    private Long voterId;

    @NotNull(message = "El candidateId es obligatorio")
    private Long candidateId;

    public VoteRequest() {
    }

    public VoteRequest(Long voterId, Long candidateId) {
        this.voterId = voterId;
        this.candidateId = candidateId;
    }

    public Long getVoterId() {
        return voterId;
    }

    public void setVoterId(Long voterId) {
        this.voterId = voterId;
    }

    public Long getCandidateId() {
        return candidateId;
    }

    public void setCandidateId(Long candidateId) {
        this.candidateId = candidateId;
    }

}
