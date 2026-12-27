package me.bombom.api.v1.bomi.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 봄이 아이템을 착용하는 자리. 필수 슬롯은 항상 아이템이 있어야 하고, 선택 슬롯은 비워 둘 수 있다.
 * 착용 슬롯을 추가하려면 bomi 테이블에 컬럼도 추가해야 한다.
 * BODY는 착용 슬롯이 아니다. 모든 봄이 맨 아래에 항상 깔리는 맨몸이고, 회원이 고르거나 저장하지 않는다.
 */
@Getter
@RequiredArgsConstructor
public enum BomiSlot {

    HAIR(true),
    FACE(true),
    TOP(true),
    BOTTOM(true),
    SHOES(true),
    HEAD(false),
    NECK(false),
    BACK(false),
    BODY(false),
    ;

    private final boolean required;
}
