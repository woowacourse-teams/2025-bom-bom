package me.bombom.api.v1.league.domain;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * 오로라의 DB 값을 VIBRANIUM에서 AURORA로 바꾸는 동안 두 값을 모두 읽는다.
 * 옛 서버는 AURORA를 읽지 못하므로, 두 값을 읽는 서버만 남은 뒤에 저장하는 값을 바꾼다.
 */
@Converter
public class LeagueTierAttributeConverter implements AttributeConverter<LeagueTier, String> {

    @Override
    public String convertToDatabaseColumn(LeagueTier tier) {
        if (tier == LeagueTier.AURORA) {
            return LeagueTier.LEGACY_AURORA_NAME;
        }
        return tier == null ? null : tier.name();
    }

    @Override
    public LeagueTier convertToEntityAttribute(String name) {
        return LeagueTier.ofNullable(name);
    }
}
