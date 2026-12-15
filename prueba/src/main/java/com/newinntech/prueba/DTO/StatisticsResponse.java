package com.newinntech.prueba.DTO;

import java.util.List;

public class StatisticsResponse {

    private long totalVotes;

    private long totalVoters;

    private long votersWhoVoted;

    private double participationPercentage;

    private List<CandidateStatistic> results;

    public StatisticsResponse() {
    }


    public static class CandidateStatistic {
        private Long candidateId;
        private String name;
        private String party;
        private long votes;
        private double percentage;

        public CandidateStatistic() {
        }

        public CandidateStatistic(Long candidateId, String name, String party,long votes, double percentage) {
            this.candidateId = candidateId;
            this.name = name;
            this.party = party;
            this.votes = votes;
            this.percentage = percentage;
        }

        public Long getCandidateId() {
            return candidateId;
        }

        public String getName() {
            return name;
        }

        public String getParty() {
            return party;
        }

        public long getVotes() {
            return votes;
        }

        public double getPercentage() {
            return percentage;
        }
    }

    public long getTotalVotes() {
        return totalVotes;
    }

    public void setTotalVotes(long totalVotes) {
        this.totalVotes = totalVotes;
    }

    public long getTotalVoters() {
        return totalVoters;
    }

    public void setTotalVoters(long totalVoters) {
        this.totalVoters = totalVoters;
    }

    public long getVotersWhoVoted() {
        return votersWhoVoted;
    }

    public void setVotersWhoVoted(long votersWhoVoted) {
        this.votersWhoVoted = votersWhoVoted;
    }

    public double getParticipationPercentage() {
        return participationPercentage;
    }

    public void setParticipationPercentage(double participationPercentage) {
        this.participationPercentage = participationPercentage;
    }

    public List<CandidateStatistic> getResults() {
        return results;
    }

    public void setResults(List<CandidateStatistic> results) {
        this.results = results;
    }

}
