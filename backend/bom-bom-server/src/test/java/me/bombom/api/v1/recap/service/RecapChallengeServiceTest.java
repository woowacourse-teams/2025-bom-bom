package me.bombom.api.v1.recap.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import me.bombom.api.v1.challenge.dto.ChallengeParticipationFlat;
import me.bombom.api.v1.challenge.repository.ChallengeDailyResultRepository;
import me.bombom.api.v1.challenge.repository.ChallengeParticipantRepository;
import me.bombom.api.v1.recap.domain.RecapPeriod;
import me.bombom.api.v1.recap.dto.response.RecapChallenge;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RecapChallengeServiceTest {

    private static final RecapPeriod PERIOD = new RecapPeriod(
            LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 26), LocalDateTime.of(2026, 12, 27, 0, 0));

    @Mock
    private ChallengeParticipantRepository participants;

    @Mock
    private ChallengeDailyResultRepository results;

    @InjectMocks
    private RecapChallengeService service;

    @Test
    void 수료한_건이_있으면_진행_중과_미수료를_제외하고_각_출석률의_평균을_반올림한다() {
        givenParticipations(
                participation(1, "2026-03-27", 16, true),
                participation(2, "2026-06-26", 14, true),
                participation(3, "2026-09-25", 19, true),
                participation(4, "2026-12-31", 18, true)
        );

        var challenge = service.summarizeChallenges(1L, PERIOD);

        assertThat(challenge.participatedCount()).isEqualTo(4);
        assertThat(challenge.completedCount()).isEqualTo(2);
        assertThat(challenge.averageAttendanceRate()).isEqualTo(88);
        assertThat(challenge.medals()).isEmpty();
    }

    @Test
    void 참여하지_않으면_일별_기록을_조회하지_않고_빈_집계를_반환한다() {
        givenParticipations();

        assertThat(service.summarizeChallenges(1L, PERIOD)).isEqualTo(new RecapChallenge(0, 0, 0, 0, List.of()));
        verifyNoInteractions(results);
    }

    @Test
    void 마감_뒤_수료한_챌린지와_탈락한_챌린지는_참여로만_집계한다() {
        givenParticipations(
                participation(1, "2026-12-25", 20, false),
                participation(2, "2026-12-31", 20, true)
        );
        given(results.countAttendanceDays(List.of(1L, 2L), PERIOD.start(), PERIOD.end())).willReturn(17);

        assertThat(service.summarizeChallenges(1L, PERIOD)).isEqualTo(new RecapChallenge(2, 0, 17, 0, List.of()));
    }

    private void givenParticipations(ChallengeParticipationFlat... entries) {
        given(participants.findParticipationsInPeriod(1L, PERIOD.start(), PERIOD.end(), PERIOD.endExclusive()))
                .willReturn(List.of(entries));
    }

    private ChallengeParticipationFlat participation(long id, String endDate, int completedDays, boolean survived) {
        LocalDate end = LocalDate.parse(endDate);
        LocalDate start = end.minusDays(27);
        return new ChallengeParticipationFlat(id, id, "읽기 챌린지", start, end, completedDays, 20,
                survived, null);
    }
}
