package me.bombom.api.v1.league.domain;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

/**
 * 요청 경로의 단계. 웹이 보내는 오로라의 옛 이름도 받는다.
 */
@Component
public class LeagueTierConverter implements Converter<String, LeagueTier> {

    @Override
    public LeagueTier convert(String source) {
        return LeagueTier.from(source);
    }
}
