package me.bombom.api.v1.notice.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import me.bombom.api.v1.common.exception.ErrorContextKeys;
import me.bombom.api.v1.common.exception.ErrorDetail;
import me.bombom.api.v1.newsletter.domain.NewsletterLanguage;
import me.bombom.api.v1.notice.domain.Notice;
import me.bombom.api.v1.notice.domain.NoticeTranslation;
import me.bombom.api.v1.notice.domain.NoticeVisibility;
import me.bombom.api.v1.notice.dto.NoticeResponse;
import me.bombom.api.v1.notice.repository.NoticeRepository;
import me.bombom.api.v1.notice.repository.NoticeTranslationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NoticeService {

    private final NoticeRepository noticeRepository;
    private final NoticeTranslationRepository noticeTranslationRepository;

    public Page<NoticeResponse> getNotices(Pageable pageable, NewsletterLanguage language) {
        Page<Notice> notices = noticeRepository.findAllByVisibility(NoticeVisibility.PUBLIC, pageable);
        Map<Long, NoticeTranslation> translations = findTranslations(notices.getContent(), language);
        return notices.map(notice -> NoticeResponse.from(notice, translations.get(notice.getId())));
    }

    public Optional<NoticeResponse> getRepresentativeNotice(NewsletterLanguage language) {
        return noticeRepository.findRepresentativeByVisibility(NoticeVisibility.PUBLIC)
                .map(notice -> NoticeResponse.from(notice, findTranslation(notice, language)));
    }

    public NoticeResponse getNotice(Long noticeId, NewsletterLanguage language) {
        Notice notice = noticeRepository.findByIdAndVisibility(noticeId, NoticeVisibility.PUBLIC)
                .orElseThrow(() -> new CIllegalArgumentException(ErrorDetail.ENTITY_NOT_FOUND)
                        .addContext("noticeId", noticeId)
                        .addContext(ErrorContextKeys.ENTITY_TYPE, "Notice"));
        return NoticeResponse.from(notice, findTranslation(notice, language));
    }

    private NoticeTranslation findTranslation(Notice notice, NewsletterLanguage language) {
        return findTranslations(List.of(notice), language).get(notice.getId());
    }

    private Map<Long, NoticeTranslation> findTranslations(List<Notice> notices, NewsletterLanguage language) {
        if (language == null || notices.isEmpty()) {
            return Map.of();
        }
        return noticeTranslationRepository.findAllByNoticeIdInAndLanguage(
                        notices.stream().map(Notice::getId).toList(), language.code())
                .stream()
                .collect(Collectors.toMap(NoticeTranslation::getNoticeId, Function.identity()));
    }
}
