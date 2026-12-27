package me.bombom.api.v1.bomi.service;

import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.mockito.BDDMockito.given;

import java.time.Clock;
import java.util.List;
import java.util.Map;
import me.bombom.api.v1.bomi.domain.Bomi;
import me.bombom.api.v1.bomi.domain.BomiItem;
import me.bombom.api.v1.bomi.domain.BomiLook;
import me.bombom.api.v1.bomi.domain.BomiPose;
import me.bombom.api.v1.bomi.domain.BomiSlot;
import me.bombom.api.v1.bomi.repository.BomiItemImageRepository;
import me.bombom.api.v1.bomi.repository.BomiItemOwnershipRepository;
import me.bombom.api.v1.bomi.repository.BomiItemRepository;
import me.bombom.api.v1.bomi.repository.BomiRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * 카탈로그 데이터 오류는 seed를 쓰는 통합 테스트에서 만들 수 없어 저장소를 대역으로 둔다.
 */
@ExtendWith(MockitoExtension.class)
class BomiServiceFindLooksTest {

    private static final long SAVED_MEMBER_ID = 1L;
    private static final long UNSAVED_MEMBER_ID = 2L;

    @InjectMocks
    private BomiService bomiService;

    @Mock
    private BomiRepository bomiRepository;

    @Mock
    private BomiItemRepository bomiItemRepository;

    @Mock
    private BomiItemImageRepository bomiItemImageRepository;

    @Mock
    private BomiItemOwnershipRepository bomiItemOwnershipRepository;

    @Mock
    private Clock clock;

    @Test
    void 기본_모습을_만들_수_없으면_저장한_적_없는_회원만_빼고_나머지_봄이는_돌려준다() {
        BomiLook savedLook = BomiLook.builder()
                .pose(BomiPose.STANDING)
                .hairItemId(2L)
                .faceItemId(4L)
                .topItemId(5L)
                .bottomItemId(6L)
                .shoesItemId(7L)
                .build();
        List<Long> memberIds = List.of(SAVED_MEMBER_ID, UNSAVED_MEMBER_ID);
        given(bomiRepository.findAllByMemberIdIn(memberIds)).willReturn(List.of(Bomi.builder()
                .memberId(SAVED_MEMBER_ID)
                .look(savedLook)
                .build()));
        given(bomiItemRepository.findAll()).willReturn(List.of(BomiItem.builder()
                .id(2L)
                .name("남자 기본 헤어 2")
                .slot(BomiSlot.HAIR)
                .isBasic(true)
                .isDefault(false)
                .build()));

        Map<Long, BomiLook> looks = bomiService.findLooks(memberIds);

        assertSoftly(softly -> {
            softly.assertThat(looks).containsOnlyKeys(SAVED_MEMBER_ID);
            softly.assertThat(looks.get(SAVED_MEMBER_ID)).isEqualTo(savedLook);
        });
    }
}
