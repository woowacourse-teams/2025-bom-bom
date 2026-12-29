package me.bombom.api.v1.bomi.service.unlock;

import java.util.Collection;
import java.util.List;
import me.bombom.api.v1.bomi.domain.BomiUnlockType;
import org.springframework.stereotype.Component;

/**
 * 조건을 회원에게 공개하지 않는 아이템. 자동으로 열리지 않고, 어드민이 실제 조건으로 바꾸거나 직접 지급한다.
 */
@Component
public class SecretUnlockJudge implements BomiUnlockJudge {

    @Override
    public BomiUnlockType type() {
        return BomiUnlockType.SECRET;
    }

    @Override
    public List<Long> findQualifiedMemberIds(Collection<Long> memberIds, int threshold) {
        return List.of();
    }
}
