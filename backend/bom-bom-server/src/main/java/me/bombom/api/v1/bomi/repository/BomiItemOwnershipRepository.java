package me.bombom.api.v1.bomi.repository;

import java.util.List;
import me.bombom.api.v1.bomi.domain.BomiItemOwnership;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BomiItemOwnershipRepository extends JpaRepository<BomiItemOwnership, Long> {

    List<BomiItemOwnership> findAllByMemberId(Long memberId);
}
