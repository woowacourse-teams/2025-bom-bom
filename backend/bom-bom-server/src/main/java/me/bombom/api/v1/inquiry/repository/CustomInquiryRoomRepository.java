package me.bombom.api.v1.inquiry.repository;

import java.time.LocalDateTime;
import java.util.Optional;
import me.bombom.api.v1.inquiry.dto.InquiryRoomWithAssignee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CustomInquiryRoomRepository {

    Page<InquiryRoomWithAssignee> findRoomsByRequester(
            Long memberId,
            String guestId,
            LocalDateTime visibleSince,
            Pageable pageable
    );

    Optional<InquiryRoomWithAssignee> findRoomWithAssigneeById(Long roomId);

    boolean existsUnreadAdminMessage(Long memberId, String guestId, LocalDateTime visibleSince);
}
