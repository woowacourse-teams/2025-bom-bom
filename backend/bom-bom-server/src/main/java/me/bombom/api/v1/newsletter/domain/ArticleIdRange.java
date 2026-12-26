package me.bombom.api.v1.newsletter.domain;

/**
 * @param startId 이 번호부터(포함)
 * @param endId   이 번호 앞까지(미포함)
 */
public record ArticleIdRange(long startId, long endId) {
}
