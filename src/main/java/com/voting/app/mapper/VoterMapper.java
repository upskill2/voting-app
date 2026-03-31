package com.voting.app.mapper;

import com.voting.app.domain.Voter;
import com.voting.app.dto.response.VoterResponse;
import org.springframework.stereotype.Component;

@Component
public class VoterMapper {

    public VoterResponse toResponse(Voter voter) {
        return VoterResponse.builder()
                .id(voter.getId())
                .firstName(voter.getFirstName())
                .lastName(voter.getLastName())
                .email(voter.getEmail())
                .blocked(voter.isBlocked())
                .build();
    }
}
