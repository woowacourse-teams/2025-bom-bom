package me.bombom.api.v1.bomi.domain;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import me.bombom.api.v1.common.exception.CServerErrorException;
import me.bombom.api.v1.common.exception.ErrorContextKeys;
import me.bombom.api.v1.common.exception.ErrorDetail;

/**
 * 전체 봄이 아이템 목록. 꾸민 적 없는 회원의 기본 모습을 정하고, 저장하려는 모습이 올바른지 검사한다. 아이템 표가 작아(수십 행) 요청마다 전체를 읽어 만든다.
 */
public class BomiCatalog {

    private final List<BomiItem> items;
    private final Map<Long, BomiItem> itemsById;

    public BomiCatalog(List<BomiItem> items) {
        this.items = List.copyOf(items);
        this.itemsById = items.stream()
                .collect(Collectors.toMap(BomiItem::getId, Function.identity()));
    }

    /**
     * 필수 슬롯마다 기본 아이템을 하나씩 입힌 서있기 모습. 기본 아이템이 없거나 여러 개면 데이터 오류다.
     */
    public BomiLook defaultLook() {
        Map<BomiSlot, Long> itemIds = new EnumMap<>(BomiSlot.class);
        for (BomiSlot slot : BomiSlot.values()) {
            if (slot.isRequired()) {
                itemIds.put(slot, findDefaultItem(slot).getId());
            }
        }
        return BomiLook.of(BomiPose.DEFAULT, itemIds);
    }

    /**
     * 착용한 아이템이 카탈로그에 있고, 공개돼 있고, 제자리에 들어갔고, 기본 아이템이거나 보유한 것인지 검사한다.
     */
    public void validate(Long memberId, BomiLook look, Set<Long> ownedItemIds) {
        look.equippedItemIds().forEach((slot, itemId) -> {
            BomiItem item = itemsById.get(itemId);
            if (item == null) {
                throw new CIllegalArgumentException(ErrorDetail.INVALID_INPUT_VALUE)
                        .addContext(ErrorContextKeys.MEMBER_ID, memberId)
                        .addContext("slot", slot)
                        .addContext("itemId", itemId)
                        .addContext("reason", "존재하지 않는 아이템입니다");
            }
            if (!item.isVisible()) {
                throw new CIllegalArgumentException(ErrorDetail.INVALID_INPUT_VALUE)
                        .addContext(ErrorContextKeys.MEMBER_ID, memberId)
                        .addContext("slot", slot)
                        .addContext("itemId", itemId)
                        .addContext("reason", "비공개 아이템은 착용할 수 없습니다");
            }
            if (item.getSlot() != slot) {
                throw new CIllegalArgumentException(ErrorDetail.INVALID_INPUT_VALUE)
                        .addContext(ErrorContextKeys.MEMBER_ID, memberId)
                        .addContext("slot", slot)
                        .addContext("itemId", itemId)
                        .addContext("itemSlot", item.getSlot());
            }
            if (!item.isBasic() && !ownedItemIds.contains(itemId)) {
                throw new CIllegalArgumentException(ErrorDetail.FORBIDDEN_RESOURCE)
                        .addContext(ErrorContextKeys.MEMBER_ID, memberId)
                        .addContext(ErrorContextKeys.OPERATION, "BomiCatalog.validate")
                        .addContext("itemId", itemId)
                        .addContext("reason", "기본 아이템이 아니고 회원이 보유하지 않은 아이템입니다");
            }
        });
    }

    private BomiItem findDefaultItem(BomiSlot slot) {
        List<BomiItem> defaults = items.stream()
                .filter(item -> item.getSlot() == slot && item.isDefault())
                .toList();
        if (defaults.size() != 1) {
            throw new CServerErrorException(ErrorDetail.INTERNAL_SERVER_ERROR)
                    .addContext("slot", slot)
                    .addContext("defaultItemCount", defaults.size())
                    .addContext(ErrorContextKeys.OPERATION, "BomiCatalog.defaultLook");
        }
        return defaults.getFirst();
    }
}
