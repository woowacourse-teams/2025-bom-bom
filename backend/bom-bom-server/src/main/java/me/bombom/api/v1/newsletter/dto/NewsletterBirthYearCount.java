package me.bombom.api.v1.newsletter.dto;

/**
 * @param birthYear 회원의 출생 연도. 생년월일을 등록하지 않았으면 0
 */
public record NewsletterBirthYearCount(Long newsletterId, int birthYear, long count) {
}
