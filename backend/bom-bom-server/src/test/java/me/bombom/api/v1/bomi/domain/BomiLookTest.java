package me.bombom.api.v1.bomi.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import java.util.Map;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import me.bombom.api.v1.common.exception.ErrorDetail;
import org.junit.jupiter.api.Test;

class BomiLookTest {

    @Test
    void 필수_슬롯이_모두_있으면_생성되고_착용한_아이템만_슬롯_순서대로_돌려준다() {
        BomiLook look = BomiLook.builder()
                .pose(BomiPose.STANDING)
                .hairItemId(2L)
                .faceItemId(4L)
                .topItemId(5L)
                .bottomItemId(6L)
                .shoesItemId(7L)
                .neckItemId(9L)
                .build();

        assertSoftly(softly -> {
            softly.assertThat(look.getPose()).isEqualTo(BomiPose.STANDING);
            softly.assertThat(look.itemIdOf(BomiSlot.HAIR)).isEqualTo(2L);
            softly.assertThat(look.itemIdOf(BomiSlot.HEAD)).isNull();
            softly.assertThat(look.equippedItemIds()).containsExactly(
                    Map.entry(BomiSlot.HAIR, 2L),
                    Map.entry(BomiSlot.FACE, 4L),
                    Map.entry(BomiSlot.TOP, 5L),
                    Map.entry(BomiSlot.BOTTOM, 6L),
                    Map.entry(BomiSlot.SHOES, 7L),
                    Map.entry(BomiSlot.NECK, 9L)
            );
        });
    }

    @Test
    void 슬롯별_아이템_id로_만들_수_있다() {
        BomiLook look = BomiLook.of(BomiPose.STANDING, Map.of(
                BomiSlot.HAIR, 1L,
                BomiSlot.FACE, 3L,
                BomiSlot.TOP, 5L,
                BomiSlot.BOTTOM, 6L,
                BomiSlot.SHOES, 7L,
                BomiSlot.BACK, 10L
        ));

        assertThat(look.itemIdOf(BomiSlot.BACK)).isEqualTo(10L);
    }

    @Test
    void 필수_슬롯이_비면_예외가_발생한다() {
        assertThatThrownBy(() -> BomiLook.builder()
                .pose(BomiPose.STANDING)
                .hairItemId(1L)
                .faceItemId(3L)
                .topItemId(5L)
                .bottomItemId(6L)
                .build())
                .isInstanceOf(CIllegalArgumentException.class)
                .extracting("errorDetail")
                .isEqualTo(ErrorDetail.INVALID_INPUT_VALUE);
    }

    @Test
    void 포즈가_비면_예외가_발생한다() {
        assertThatThrownBy(() -> BomiLook.builder()
                .hairItemId(1L)
                .faceItemId(3L)
                .topItemId(5L)
                .bottomItemId(6L)
                .shoesItemId(7L)
                .build())
                .isInstanceOf(CIllegalArgumentException.class)
                .extracting("errorDetail")
                .isEqualTo(ErrorDetail.INVALID_INPUT_VALUE);
    }
}
