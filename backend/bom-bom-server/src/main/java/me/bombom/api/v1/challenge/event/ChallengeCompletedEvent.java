package me.bombom.api.v1.challenge.event;

import java.util.List;

public record ChallengeCompletedEvent(
        Long challengeId,
        List<Long> memberIds
) {
}
