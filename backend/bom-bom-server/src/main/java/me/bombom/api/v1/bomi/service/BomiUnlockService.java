package me.bombom.api.v1.bomi.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import me.bombom.api.v1.bomi.domain.BomiItemUnlockCondition;
import me.bombom.api.v1.bomi.domain.BomiUnlockType;
import me.bombom.api.v1.bomi.repository.BomiItemOwnershipRepository;
import me.bombom.api.v1.bomi.repository.BomiItemUnlockConditionRepository;
import me.bombom.api.v1.bomi.repository.BomiItemUnlockRepository;
import me.bombom.api.v1.bomi.service.unlock.BomiUnlockJudge;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BomiUnlockService {

    private final Map<BomiUnlockType, BomiUnlockJudge> judges;
    private final BomiItemUnlockConditionRepository bomiItemUnlockConditionRepository;
    private final BomiItemUnlockRepository bomiItemUnlockRepository;
    private final BomiItemOwnershipRepository bomiItemOwnershipRepository;
    private final Clock clock;

    public BomiUnlockService(
            List<BomiUnlockJudge> judges,
            BomiItemUnlockConditionRepository bomiItemUnlockConditionRepository,
            BomiItemUnlockRepository bomiItemUnlockRepository,
            BomiItemOwnershipRepository bomiItemOwnershipRepository,
            Clock clock
    ) {
        this.judges = judges.stream()
                .collect(Collectors.toMap(BomiUnlockJudge::type, Function.identity()));
        this.bomiItemUnlockConditionRepository = bomiItemUnlockConditionRepository;
        this.bomiItemUnlockRepository = bomiItemUnlockRepository;
        this.bomiItemOwnershipRepository = bomiItemOwnershipRepository;
        this.clock = clock;
    }

    @Transactional
    public void unlock(BomiUnlockType type, Collection<Long> memberIds) {
        if (memberIds.isEmpty()) {
            return;
        }
        BomiUnlockJudge judge = judges.get(type);
        LocalDateTime now = LocalDateTime.now(clock);
        for (BomiItemUnlockCondition condition : bomiItemUnlockConditionRepository.findAllOfVisibleItemsByType(type)) {
            List<Long> qualifiedMemberIds = judge.findQualifiedMemberIds(memberIds, condition.getThreshold());
            if (qualifiedMemberIds.isEmpty()) {
                continue;
            }
            bomiItemUnlockRepository.insertIgnore(condition.getItemId(), qualifiedMemberIds, now);
            bomiItemOwnershipRepository.insertIgnore(condition.getItemId(), qualifiedMemberIds, now);
        }
    }
}
