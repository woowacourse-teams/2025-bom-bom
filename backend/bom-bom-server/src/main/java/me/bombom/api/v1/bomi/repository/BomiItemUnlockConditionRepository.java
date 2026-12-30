package me.bombom.api.v1.bomi.repository;

import java.util.List;
import me.bombom.api.v1.bomi.domain.BomiItemUnlockCondition;
import me.bombom.api.v1.bomi.domain.BomiUnlockType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BomiItemUnlockConditionRepository extends JpaRepository<BomiItemUnlockCondition, Long> {

    @Query("""
            SELECT c FROM BomiItemUnlockCondition c
            JOIN BomiItem i ON i.id = c.itemId
            WHERE c.type = :type AND i.isVisible = true
            """)
    List<BomiItemUnlockCondition> findAllOfVisibleItemsByType(@Param("type") BomiUnlockType type);
}
