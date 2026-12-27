package me.bombom.api.v1.recap.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.IntSummaryStatistics;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.bombom.api.v1.challenge.domain.ChallengeGrade;
import me.bombom.api.v1.challenge.domain.CompletedChallengeSummary;
import me.bombom.api.v1.challenge.dto.ChallengeParticipationFlat;
import me.bombom.api.v1.challenge.dto.CompletedChallengeFlat;
import me.bombom.api.v1.challenge.repository.ChallengeDailyResultRepository;
import me.bombom.api.v1.challenge.repository.ChallengeParticipantRepository;
import me.bombom.api.v1.recap.domain.RecapPeriod;
import me.bombom.api.v1.recap.dto.response.RecapChallenge;
import me.bombom.api.v1.recap.dto.response.RecapChallenge.Medal;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
class RecapChallengeService {

    private final ChallengeParticipantRepository participantRepository;
    private final ChallengeDailyResultRepository dailyResultRepository;

    RecapChallenge summarizeChallenges(long member, RecapPeriod period) {
        var entries = participantRepository.findParticipationsInPeriod(
                member, period.start(), period.end(), period.endExclusive());
        if (entries.isEmpty()) {
            return new RecapChallenge(0, 0, 0, 0, List.of());
        }

        List<Long> participantIds = entries.stream().map(ChallengeParticipationFlat::participantId).toList();
        int days = dailyResultRepository.countAttendanceDays(participantIds, period.start(), period.end());
        LocalDate today = period.now().toLocalDate();
        IntSummaryStatistics rates = new IntSummaryStatistics();
        List<Medal> medals = new ArrayList<>();
        for (var entry : entries) {
            if (entry.endDate().isAfter(period.end()) || !entry.endDate().isBefore(today)) {
                continue;
            }
            var summary = CompletedChallengeSummary.from(new CompletedChallengeFlat(
                    entry.challengeId(), entry.title(), entry.startDate(), entry.endDate(),
                    entry.completedDays(), entry.totalDays(), entry.isSurvived()));
            if (summary.grade() == ChallengeGrade.FAIL) {
                continue;
            }
            rates.accept(summary.attendanceRate());
            if (entry.badgeGrade() != null) {
                medals.add(new Medal(entry.challengeId(), entry.title(), entry.badgeGrade()));
            }
        }
        return new RecapChallenge(entries.size(), Math.toIntExact(rates.getCount()), days,
                (int) Math.round(rates.getAverage()), medals);
    }
}
