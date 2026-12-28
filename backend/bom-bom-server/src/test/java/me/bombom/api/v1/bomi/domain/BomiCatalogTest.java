package me.bombom.api.v1.bomi.domain;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import me.bombom.api.v1.common.exception.CServerErrorException;
import me.bombom.api.v1.common.exception.ErrorDetail;
import org.junit.jupiter.api.Test;

class BomiCatalogTest {

    private static final Long MEMBER_ID = 1L;

    private static final BomiItem FEMALE_HAIR = item(1L, BomiSlot.HAIR, true, true);
    private static final BomiItem MALE_HAIR = item(2L, BomiSlot.HAIR, true, false);
    private static final BomiItem SMILE = item(3L, BomiSlot.FACE, true, true);
    private static final BomiItem SWEATER = item(5L, BomiSlot.TOP, true, true);
    private static final BomiItem PANTS = item(6L, BomiSlot.BOTTOM, true, true);
    private static final BomiItem SHOES = item(7L, BomiSlot.SHOES, true, true);
    private static final BomiItem MEDAL = item(9L, BomiSlot.NECK, false, false);
    private static final BomiItem BODY = item(13L, BomiSlot.BODY, true, true);

    private static final List<BomiItem> ITEMS = List.of(FEMALE_HAIR, MALE_HAIR, SMILE, SWEATER, PANTS, SHOES, MEDAL, BODY);

    @Test
    void 기본_모습은_필수_슬롯의_기본_아이템과_서있기_포즈다() {
        BomiLook look = new BomiCatalog(ITEMS).defaultLook();

        assertSoftly(softly -> {
            softly.assertThat(look.getPose()).isEqualTo(BomiPose.STANDING);
            softly.assertThat(look.itemIdOf(BomiSlot.HAIR)).isEqualTo(1L);
            softly.assertThat(look.itemIdOf(BomiSlot.FACE)).isEqualTo(3L);
            softly.assertThat(look.itemIdOf(BomiSlot.TOP)).isEqualTo(5L);
            softly.assertThat(look.itemIdOf(BomiSlot.BOTTOM)).isEqualTo(6L);
            softly.assertThat(look.itemIdOf(BomiSlot.SHOES)).isEqualTo(7L);
            softly.assertThat(look.itemIdOf(BomiSlot.NECK)).isNull();
        });
    }

    @Test
    void 맨몸은_기본_아이템이어도_착용_모습에_들어가지_않는다() {
        BomiLook look = new BomiCatalog(ITEMS).defaultLook();

        assertSoftly(softly -> {
            softly.assertThat(look.itemIdOf(BomiSlot.BODY)).isNull();
            softly.assertThat(look.equippedItemIds()).doesNotContainKey(BomiSlot.BODY);
        });
    }

    @Test
    void 필수_슬롯에_기본_아이템이_없으면_예외가_발생한다() {
        List<BomiItem> items = new ArrayList<>(ITEMS);
        items.remove(SHOES);

        assertThatThrownBy(() -> new BomiCatalog(items).defaultLook())
                .isInstanceOf(CServerErrorException.class);
    }

    @Test
    void 필수_슬롯에_기본_아이템이_여러_개면_예외가_발생한다() {
        List<BomiItem> items = new ArrayList<>(ITEMS);
        items.add(item(11L, BomiSlot.HAIR, true, true));

        assertThatThrownBy(() -> new BomiCatalog(items).defaultLook())
                .isInstanceOf(CServerErrorException.class);
    }

    @Test
    void 기본_아이템은_보유하지_않아도_착용할_수_있다() {
        BomiLook look = look(2L, null);

        assertThatCode(() -> new BomiCatalog(ITEMS).validate(MEMBER_ID, look, Set.of()))
                .doesNotThrowAnyException();
    }

    @Test
    void 보유한_아이템을_착용할_수_있다() {
        BomiLook look = look(1L, 9L);

        assertThatCode(() -> new BomiCatalog(ITEMS).validate(MEMBER_ID, look, Set.of(9L)))
                .doesNotThrowAnyException();
    }

    @Test
    void 보유하지_않은_아이템을_착용하면_예외가_발생한다() {
        BomiLook look = look(1L, 9L);

        assertThatThrownBy(() -> new BomiCatalog(ITEMS).validate(MEMBER_ID, look, Set.of()))
                .isInstanceOf(CIllegalArgumentException.class)
                .extracting("errorDetail")
                .isEqualTo(ErrorDetail.FORBIDDEN_RESOURCE);
    }

    @Test
    void 비공개_아이템을_착용하면_예외가_발생한다() {
        List<BomiItem> items = new ArrayList<>(ITEMS);
        items.add(BomiItem.builder()
                .id(30L)
                .name("숨긴 헤어")
                .slot(BomiSlot.HAIR)
                .isBasic(true)
                .isDefault(false)
                .isVisible(false)
                .build());
        BomiLook look = look(30L, null);

        assertThatThrownBy(() -> new BomiCatalog(items).validate(MEMBER_ID, look, Set.of()))
                .isInstanceOf(CIllegalArgumentException.class)
                .extracting("errorDetail")
                .isEqualTo(ErrorDetail.INVALID_INPUT_VALUE);
    }

    @Test
    void 없는_아이템을_착용하면_예외가_발생한다() {
        BomiLook look = look(1L, 999L);

        assertThatThrownBy(() -> new BomiCatalog(ITEMS).validate(MEMBER_ID, look, Set.of(999L)))
                .isInstanceOf(CIllegalArgumentException.class)
                .extracting("errorDetail")
                .isEqualTo(ErrorDetail.INVALID_INPUT_VALUE);
    }

    @Test
    void 아이템을_다른_슬롯에_넣으면_예외가_발생한다() {
        BomiLook look = look(3L, null);

        assertThatThrownBy(() -> new BomiCatalog(ITEMS).validate(MEMBER_ID, look, Set.of()))
                .isInstanceOf(CIllegalArgumentException.class)
                .extracting("errorDetail")
                .isEqualTo(ErrorDetail.INVALID_INPUT_VALUE);
    }

    private static BomiLook look(Long hairItemId, Long neckItemId) {
        return BomiLook.builder()
                .pose(BomiPose.STANDING)
                .hairItemId(hairItemId)
                .faceItemId(SMILE.getId())
                .topItemId(SWEATER.getId())
                .bottomItemId(PANTS.getId())
                .shoesItemId(SHOES.getId())
                .neckItemId(neckItemId)
                .build();
    }

    private static BomiItem item(Long id, BomiSlot slot, boolean isBasic, boolean isDefault) {
        return BomiItem.builder()
                .id(id)
                .name("아이템" + id)
                .slot(slot)
                .isBasic(isBasic)
                .isDefault(isDefault)
                .build();
    }
}
