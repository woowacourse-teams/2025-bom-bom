package me.bombom.api.v1.member.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import me.bombom.api.v1.common.BaseEntity;
import me.bombom.api.v1.common.Language;
import me.bombom.api.v1.member.enums.Gender;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
        name = "member",
        uniqueConstraints = @UniqueConstraint(columnNames = {"provider", "providerId"})
)
public class Member extends BaseEntity implements Serializable {

    /** 부하 테스트용으로 만든 계정. 순위처럼 회원을 세는 곳에서 뺀다. */
    public static final String LOAD_TEST_PROVIDER = "loadtest";

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String provider;

    @Column(nullable = false)
    private String providerId;

    @Column(unique = true, length = 255)
    private String appleTransferSub;

    private LocalDateTime appleSubMigratedAt;

    @Column(nullable = false, length = 50)
    private String email;

    @Column(nullable = false, unique = true, length = 20)
    private String nickname;

    @Column(length = 2048)
    private String profileImageUrl;

    private LocalDate birthDate;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Gender gender;

    @Column(nullable = false, length = 10)
    @Enumerated(EnumType.STRING)
    private Language preferredLocale = Language.KO;

    @Column(nullable = false, columnDefinition = "BIGINT")
    private Long roleId = 1L;

    @Builder
    public Member(
            Long id,
            @NonNull String provider,
            @NonNull String providerId,
            @NonNull String email,
            @NonNull String nickname,
            String profileImageUrl,
            LocalDate birthDate,
            @NonNull Gender gender,
            Language preferredLocale,
            @NonNull Long roleId
    ) {
        this.id = id;
        this.provider = provider;
        this.providerId = providerId;
        this.email = email;
        this.nickname = nickname;
        this.profileImageUrl = profileImageUrl;
        this.birthDate = birthDate;
        this.gender = gender;
        if (preferredLocale != null) {
            this.preferredLocale = preferredLocale;
        }
        this.roleId = roleId;
    }

    public void updateProfile(
        String nickname,
        String profileImageUrl,
        LocalDate birthDate,
        Gender gender
    ) {
        if (nickname != null) {
            this.nickname = nickname;
        }
        if (profileImageUrl != null) {
            this.profileImageUrl = profileImageUrl;
        }
        if (birthDate != null) {
            this.birthDate = birthDate;
        }
        if (gender != null) {
            this.gender = gender;
        }
    }

    public boolean isSameNickname(String nickname) {
        return this.nickname.equals(nickname);
    }

    public void updateAppleTransferSub(String transferSub) {
        this.appleTransferSub = transferSub;
    }

    public void updateAppleSubMigration(String newProviderId, LocalDateTime migratedAt) {
        this.providerId = newProviderId;
        this.appleSubMigratedAt = migratedAt;
    }
}
