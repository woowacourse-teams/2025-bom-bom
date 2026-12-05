package me.bombom.api.v1.literacyquiz.repository;

import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import me.bombom.api.v1.literacyquiz.domain.LiteracyQuizAttempt;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * 랭킹 순서: 맞힌 개수 내림차순 → 걸린 시간 오름차순 → 먼저 제출한 순 → id 오름차순.
 * 랭킹에 드는 시도는 닉네임을 등록했고 숨기지 않은(hidden=false) 순위 대상(ranked) 시도뿐이다.
 * 순위 비교 조건의 마지막 동률 조건(id 비교)이 기준 시도 자신을 빼 주므로 id 제외 조건은 따로 두지 않는다.
 */
public interface LiteracyQuizAttemptRepository extends JpaRepository<LiteracyQuizAttempt, Long> {

    Optional<LiteracyQuizAttempt> findByAttemptCode(String attemptCode);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM LiteracyQuizAttempt a WHERE a.attemptCode = :attemptCode")
    Optional<LiteracyQuizAttempt> findByAttemptCodeForUpdate(@Param("attemptCode") String attemptCode);

    boolean existsByAttemptCode(String attemptCode);

    boolean existsByVisitorId(String visitorId);

    boolean existsByMemberId(Long memberId);

    long countByRankedTrueAndHiddenFalseAndSubmittedAtIsNotNull();

    long countByRankedTrueAndHiddenFalse();

    @Query("""
            SELECT a FROM LiteracyQuizAttempt a
            WHERE a.ranked = true AND a.hidden = false AND a.nickname IS NOT NULL
            ORDER BY a.correctCount DESC, a.elapsedSeconds ASC, a.submittedAt ASC, a.id ASC
            """)
    List<LiteracyQuizAttempt> findRegisteredInRankOrder(Pageable pageable);

    /**
     * 기준 기록보다 순위가 높은 등록 시도 수.
     */
    @Query("""
            SELECT COUNT(a) FROM LiteracyQuizAttempt a
            WHERE a.ranked = true AND a.hidden = false AND a.nickname IS NOT NULL
              AND (a.correctCount > :correctCount
                OR (a.correctCount = :correctCount AND a.elapsedSeconds < :elapsedSeconds)
                OR (a.correctCount = :correctCount AND a.elapsedSeconds = :elapsedSeconds AND a.submittedAt < :submittedAt)
                OR (a.correctCount = :correctCount AND a.elapsedSeconds = :elapsedSeconds AND a.submittedAt = :submittedAt
                    AND a.id < :id))
            """)
    long countRegisteredAhead(
            @Param("id") Long id,
            @Param("correctCount") int correctCount,
            @Param("elapsedSeconds") int elapsedSeconds,
            @Param("submittedAt") LocalDateTime submittedAt
    );

    /**
     * 기준 기록 바로 위의 등록 시도들을 가까운 순서(순위 역순)로 돌려준다.
     */
    @Query("""
            SELECT a FROM LiteracyQuizAttempt a
            WHERE a.ranked = true AND a.hidden = false AND a.nickname IS NOT NULL
              AND (a.correctCount > :correctCount
                OR (a.correctCount = :correctCount AND a.elapsedSeconds < :elapsedSeconds)
                OR (a.correctCount = :correctCount AND a.elapsedSeconds = :elapsedSeconds AND a.submittedAt < :submittedAt)
                OR (a.correctCount = :correctCount AND a.elapsedSeconds = :elapsedSeconds AND a.submittedAt = :submittedAt
                    AND a.id < :id))
            ORDER BY a.correctCount ASC, a.elapsedSeconds DESC, a.submittedAt DESC, a.id DESC
            """)
    List<LiteracyQuizAttempt> findRegisteredAhead(
            @Param("id") Long id,
            @Param("correctCount") int correctCount,
            @Param("elapsedSeconds") int elapsedSeconds,
            @Param("submittedAt") LocalDateTime submittedAt,
            Pageable pageable
    );

    /**
     * 기준 기록 바로 아래의 등록 시도들을 순위 순서로 돌려준다.
     */
    @Query("""
            SELECT a FROM LiteracyQuizAttempt a
            WHERE a.ranked = true AND a.hidden = false AND a.nickname IS NOT NULL
              AND (a.correctCount < :correctCount
                OR (a.correctCount = :correctCount AND a.elapsedSeconds > :elapsedSeconds)
                OR (a.correctCount = :correctCount AND a.elapsedSeconds = :elapsedSeconds AND a.submittedAt > :submittedAt)
                OR (a.correctCount = :correctCount AND a.elapsedSeconds = :elapsedSeconds AND a.submittedAt = :submittedAt
                    AND a.id > :id))
            ORDER BY a.correctCount DESC, a.elapsedSeconds ASC, a.submittedAt ASC, a.id ASC
            """)
    List<LiteracyQuizAttempt> findRegisteredBehind(
            @Param("id") Long id,
            @Param("correctCount") int correctCount,
            @Param("elapsedSeconds") int elapsedSeconds,
            @Param("submittedAt") LocalDateTime submittedAt,
            Pageable pageable
    );

    @Modifying(clearAutomatically = true)
    @Query("""
            UPDATE LiteracyQuizAttempt a
            SET a.memberId = :memberId
            WHERE a.visitorId = :visitorId AND a.memberId IS NULL
            """)
    int assignMemberByVisitorId(@Param("visitorId") String visitorId, @Param("memberId") Long memberId);

    @Modifying(clearAutomatically = true)
    @Query("""
            UPDATE LiteracyQuizAttempt a
            SET a.memberId = NULL
            WHERE a.memberId = :memberId
            """)
    void clearMemberId(@Param("memberId") Long memberId);
}
