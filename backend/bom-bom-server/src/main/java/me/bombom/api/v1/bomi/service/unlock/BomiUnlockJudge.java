package me.bombom.api.v1.bomi.service.unlock;

import java.util.Collection;
import java.util.List;
import me.bombom.api.v1.bomi.domain.BomiUnlockType;

/**
 * 해금 조건 종류 하나의 달성 여부를 판단한다. 종류를 추가하면 구현체를 하나 추가한다.
 */
public interface BomiUnlockJudge {

    BomiUnlockType type();

    List<Long> findQualifiedMemberIds(Collection<Long> memberIds, int threshold);
}
