package me.bombom.api.v1.bomi.domain;

/**
 * 봄이 포즈. 포즈를 추가하려면 모든 아이템에 새 포즈의 이미지가 필요하다.
 */
public enum BomiPose {

    STANDING,
    BOMBOM,
    ;

    public static final BomiPose DEFAULT = STANDING;
}
