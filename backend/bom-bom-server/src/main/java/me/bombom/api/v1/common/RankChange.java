package me.bombom.api.v1.common;

/**
 * 어제보다 오른 계단 수(내려가면 음수)와, 어제까지 순위에 없던 회원인지.
 */
public record RankChange(Long steps, boolean isNew) {

    public static final RankChange NONE = new RankChange(null, false);
    public static final RankChange NEW = new RankChange(null, true);
}
