package me.bombom.api.v1.notice.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import me.bombom.api.v1.notice.domain.Notice;
import me.bombom.api.v1.notice.domain.NoticeTranslation;
import org.springframework.util.StringUtils;

public record NoticeResponse(

        @NotNull
        Long noticeId,

        @NotNull
        String categoryName,

        @NotNull
        String title,

        @NotNull
        String content,

        @NotNull
        LocalDateTime createdAt
) {

    public static NoticeResponse from(Notice notice) {
        return from(notice, null);
    }

    public static NoticeResponse from(Notice notice, NoticeTranslation translation) {
        return new NoticeResponse(
                notice.getId(),
                notice.getNoticeCategory().getValue(),
                translation == null || !StringUtils.hasLength(translation.getTitle()) ? notice.getTitle() : translation.getTitle(),
                translation == null || !StringUtils.hasLength(translation.getContent()) ? notice.getContent() : translation.getContent(),
                notice.getCreatedAt()
        );
    }
}
