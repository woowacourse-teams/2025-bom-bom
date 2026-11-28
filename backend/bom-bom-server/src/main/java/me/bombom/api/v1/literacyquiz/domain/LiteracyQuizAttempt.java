package me.bombom.api.v1.literacyquiz.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Duration;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import me.bombom.api.v1.common.BaseEntity;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import me.bombom.api.v1.common.exception.ErrorDetail;

/**
 * 문해력 평가 한 번의 도전. 시작할 때 만들고, 제출하면 점수를, 랭킹에 등록하면 닉네임을 채운다.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(uniqueConstraints = {
        @UniqueConstraint(name = "uk_literacy_quiz_attempt_attempt_code", columnNames = "attempt_code")
})
public class LiteracyQuizAttempt extends BaseEntity {

    public static final int MAX_ELAPSED_SECONDS = 3600;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = LiteracyQuizAttemptCode.LENGTH)
    private String attemptCode;

    @Column(nullable = false, length = 64)
    private String visitorId;

    private Long memberId;

    @Column(length = LiteracyQuizAttemptCode.LENGTH)
    private String invitedByCode;

    @Column(length = 50)
    private String entrySource;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private LiteracyQuizPlatform platform;

    @Column(nullable = false)
    private boolean ranked;

    /**
     * 운영자가 SQL로만 바꾼다. true면 순위·참여자 수·랭킹에서 빠진다.
     */
    @Column(nullable = false)
    private boolean hidden;

    @Column(nullable = false)
    private LocalDateTime startedAt;

    private LocalDateTime submittedAt;

    private Integer correctCount;

    private Integer elapsedSeconds;

    @Column(length = 50)
    private String answers;

    @Column(length = 20)
    private String nickname;

    private LocalDateTime nicknameRegisteredAt;

    @Builder
    public LiteracyQuizAttempt(
            Long id,
            @NonNull String attemptCode,
            @NonNull String visitorId,
            Long memberId,
            String invitedByCode,
            String entrySource,
            @NonNull LiteracyQuizPlatform platform,
            boolean ranked,
            @NonNull LocalDateTime startedAt
    ) {
        this.id = id;
        this.attemptCode = attemptCode;
        this.visitorId = visitorId;
        this.memberId = memberId;
        this.invitedByCode = invitedByCode;
        this.entrySource = entrySource;
        this.platform = platform;
        this.ranked = ranked;
        this.startedAt = startedAt;
    }

    public boolean isSubmitted() {
        return submittedAt != null;
    }

    public boolean hasNickname() {
        return nickname != null;
    }

    public boolean isOwnedBy(String visitorId) {
        return this.visitorId.equals(visitorId);
    }

    /**
     * 다른 사람에게 보이는 랭킹 목록에 드는지. 숨긴 기록은 본인 화면에서만 순위가 보인다.
     */
    public boolean isListed() {
        return ranked && !hidden && nickname != null;
    }

    /**
     * 걸린 시간은 서버가 시작 시각부터 제출 시각까지로 계산하고 최대 1시간으로 자른다.
     * minRankedSeconds보다 빨리 제출하면 정상 풀이로 보기 어려워 순위에서 뺀다.
     */
    public void submit(
            @NonNull LiteracyQuizAnswers literacyQuizAnswers,
            @NonNull LocalDateTime now,
            int minRankedSeconds
    ) {
        if (isSubmitted()) {
            throw new CIllegalArgumentException(ErrorDetail.LITERACY_QUIZ_ALREADY_SUBMITTED)
                    .addContext("attemptCode", attemptCode);
        }
        long seconds = Duration.between(startedAt, now).getSeconds();
        this.elapsedSeconds = (int) Math.min(MAX_ELAPSED_SECONDS, Math.max(0, seconds));
        this.correctCount = literacyQuizAnswers.countCorrect();
        this.answers = literacyQuizAnswers.toStoredValue();
        this.submittedAt = now;
        if (elapsedSeconds < minRankedSeconds) {
            this.ranked = false;
        }
    }

    /**
     * 제출을 마친 순위 대상 시도만 등록할 수 있다. 다시 부르면 이름만 바꾸고 처음 등록 시각은 유지한다.
     */
    public void registerNickname(@NonNull String nickname, @NonNull LocalDateTime now) {
        if (!isSubmitted() || !ranked) {
            throw new CIllegalArgumentException(ErrorDetail.LITERACY_QUIZ_NICKNAME_NOT_ALLOWED)
                    .addContext("attemptCode", attemptCode)
                    .addContext("submitted", isSubmitted())
                    .addContext("ranked", ranked);
        }
        this.nickname = nickname;
        if (nicknameRegisteredAt == null) {
            this.nicknameRegisteredAt = now;
        }
    }
}
