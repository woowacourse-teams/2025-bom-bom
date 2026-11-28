package me.bombom.api.v1.literacyquiz.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * @param webBaseUrl               도전장 미리보기 HTML이 가리키는 웹 주소(끝에 / 없이)
 * @param startLimitPerHour        같은 IP(IPv6는 /64)가 한 시간에 시작할 수 있는 횟수
 * @param startLimitMaxTrackedIps  시작 횟수를 세는 IP 수 상한. 넘으면 새 IP는 세지 않고 통과시킨다.
 * @param minRankedSeconds         이보다 빨리 제출한 시도는 순위에서 뺀다
 */
@ConfigurationProperties("bombom.literacy-quiz")
public record LiteracyQuizProperties(

        @DefaultValue("https://www.bombom.news") String webBaseUrl,
        @DefaultValue("30") int startLimitPerHour,
        @DefaultValue("100000") int startLimitMaxTrackedIps,
        @DefaultValue("30") int minRankedSeconds
) {
}
