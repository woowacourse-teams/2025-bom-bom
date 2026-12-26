package me.bombom.api.v1.inquiry.repository;

import java.util.Optional;
import me.bombom.api.v1.inquiry.domain.InquirySetting;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InquirySettingRepository extends JpaRepository<InquirySetting, Long> {

    Optional<InquirySetting> findTopByOrderByIdAsc();
}
