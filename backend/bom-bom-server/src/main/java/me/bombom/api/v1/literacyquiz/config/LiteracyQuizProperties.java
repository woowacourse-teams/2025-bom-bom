package me.bombom.api.v1.literacyquiz.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * @param webBaseUrl         도전장 미리보기 HTML이 가리키는 웹 주소(끝에 / 없이)
 * @param startLimitPerHour  같은 IP가 한 시간에 시작할 수 있는 횟수
 */
@ConfigurationProperties("bombom.literacy-quiz")
public record LiteracyQuizProperties(

        @DefaultValue("https://www.bombom.news") String webBaseUrl,
        @DefaultValue("30") int startLimitPerHour
) {
}
