package me.bombom.api.v1.bomi.repository;

import me.bombom.api.v1.bomi.domain.BomiItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BomiItemRepository extends JpaRepository<BomiItem, Long> {
}
