package me.bombom.api.v1.bomi.service.unlock;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class SecretUnlockJudgeTest {

    @Test
    void 비공개_조건은_누구도_달성하지_않는다() {
        List<Long> memberIds = new SecretUnlockJudge().findQualifiedMemberIds(List.of(1L, 2L), 0);

        assertThat(memberIds).isEmpty();
    }
}
