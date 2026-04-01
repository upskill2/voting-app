package com.voting.app.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "elections")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor(onConstructor = @__(@PersistenceCreator))
public class Election {

    @Id
    private String id;

    @Indexed(unique = true)
    private String name;

    @Builder.Default
    private ElectionStatus status = ElectionStatus.DRAFT;

    @Builder.Default
    private List<ElectionCandidate> candidates = new ArrayList<>();

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    @Version
    private long version;

    public boolean hasVoted(String voterId) {
        return candidates.stream().anyMatch(c -> c.hasVotedBy(voterId));
    }

    public int getTotalVoteCount() {
        return candidates.stream().mapToInt(ElectionCandidate::getTotalVoteCount).sum();
    }

    public List<String> getCandidateIds() {
        return candidates.stream().map(ElectionCandidate::getCandidateId).toList();
    }
}
