package com.newinntech.prueba.DTO;

import jakarta.validation.constraints.NotBlank;

public class CandidateRequest {
    @NotBlank(message = "El nombre es obligatorio")
    private String name;

    private String party;

    public CandidateRequest() {
    }

    public CandidateRequest(String name, String party) {
        this.name = name;
        this.party = party;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getParty() {
        return party;
    }

    public void setParty(String party) {
        this.party = party;
    }
}
