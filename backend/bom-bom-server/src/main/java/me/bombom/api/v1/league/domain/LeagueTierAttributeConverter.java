package me.bombom.api.v1.league.domain;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * 오로라의 DB 값을 VIBRANIUM에서 AURORA로 바꾸는 동안 두 값을 모두 읽는다. 저장은 새 이름으로 한다.
 */
@Converter
public class LeagueTierAttributeConverter implements AttributeConverter<LeagueTier, String> {

    @Override
    public String convertToDatabaseColumn(LeagueTier tier) {
        return tier == null ? null : tier.name();
    }

    @Override
    public LeagueTier convertToEntityAttribute(String name) {
        return LeagueTier.ofNullable(name);
    }
}
