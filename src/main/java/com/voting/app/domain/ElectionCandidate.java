package com.voting.app.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.EnumMap;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ElectionCandidate {

    private String candidateId;

    @Builder.Default
    private EnumMap<VoteType, Set<String>> votes = new EnumMap<>(VoteType.class);

    public boolean hasVotedBy(String voterId) {
        return votes.values().stream().anyMatch(voters -> voters.contains(voterId));
    }

    public int getTotalVoteCount() {
        return votes.values().stream().mapToInt(Set::size).sum();
    }
}

