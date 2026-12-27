package me.bombom.api.v1.member.dto;

public record CategoryReadCount(
        Long id,
        String originalName,
        String name,
        long count
) {
}
