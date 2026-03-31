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
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Set;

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

    /**
     * VoteType -> Set of voter IDs who voted with that type.
     * PRO/AGAINST/ABSTAIN represent the voter's position on this election.
     */
    @Builder.Default
    private EnumMap<VoteType, Set<String>> votes = new EnumMap<>(VoteType.class);

    /**
     * Flat set of all voter IDs that have cast a vote in this election.
     * Used for O(1) duplicate-vote detection.
     */
    @Builder.Default
    private Set<String> votedUserIds = new HashSet<>();

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    @Version
    private long version;
}
