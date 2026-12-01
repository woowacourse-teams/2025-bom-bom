package me.bombom.api.v1.inquiry.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import me.bombom.api.v1.common.exception.ErrorDetail;
import me.bombom.api.v1.inquiry.domain.InquiryMessage;
import me.bombom.api.v1.inquiry.domain.InquiryMessageImage;
import me.bombom.api.v1.inquiry.domain.InquiryRoom;
import me.bombom.api.v1.inquiry.dto.InquiryMessageContent;
import me.bombom.api.v1.inquiry.dto.InquiryMessageWithAdmin;
import me.bombom.api.v1.inquiry.dto.InquiryRequester;
import me.bombom.api.v1.inquiry.dto.request.SendInquiryMessageRequest;
import me.bombom.api.v1.inquiry.dto.response.InquiryMessagePageResponse;
import me.bombom.api.v1.inquiry.dto.response.InquiryMessageResponse;
import me.bombom.api.v1.inquiry.event.InquiryMessageSentEvent;
import me.bombom.api.v1.inquiry.repository.InquiryMessageImageRepository;
import me.bombom.api.v1.inquiry.repository.InquiryMessageRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InquiryMessageService {

    private final InquiryMessageRepository inquiryMessageRepository;
    private final InquiryMessageImageRepository inquiryMessageImageRepository;
    private final InquiryRoomService inquiryRoomService;
    private final InquiryImageService inquiryImageService;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final Clock clock;

    @Transactional
    public InquiryMessageResponse sendMessage(InquiryRequester requester, Long roomId,
                                              SendInquiryMessageRequest request) {
        InquiryMessageContent messageContent = new InquiryMessageContent(request.content(), request.imageUrls());
        InquiryRoom room = inquiryRoomService.getOwnedRoom(roomId, requester);

        WrittenUserMessage written = writeUserMessage(room, messageContent);
        return InquiryMessageResponse.ofUserMessage(written.message(), written.images());
    }

    @Transactional
    public WrittenUserMessage writeUserMessage(InquiryRoom room, InquiryMessageContent messageContent) {
        InquiryMessage message = inquiryMessageRepository.save(
                InquiryMessage.createUserMessage(room.getId(), messageContent.content()));
        List<InquiryMessageImage> images = saveImages(message.getId(), messageContent.imageUrls());
        confirmImages(room, messageContent.imageUrls());

        applicationEventPublisher.publishEvent(
                new InquiryMessageSentEvent(message.getContent(), room.getAssigneeId()));

        return new WrittenUserMessage(message, images);
    }

    @Transactional
    public InquiryMessagePageResponse getMessagesAndMarkAsRead(
            InquiryRequester requester, Long roomId, Long cursor, int size
    ) {
        InquiryRoom room = inquiryRoomService.getOwnedRoom(roomId, requester);

        List<InquiryMessageWithAdmin> messages = inquiryMessageRepository.findMessagesByCursor(roomId, cursor,
                size + 1);
        boolean hasNext = messages.size() > size;
        List<InquiryMessageWithAdmin> pageMessages = hasNext ? messages.subList(0, size) : messages;

        if (cursor == null && !pageMessages.isEmpty()) {
            room.updateLastReadMessageIdByUser(pageMessages.get(0).message().getId());
        }

        List<Long> messageIds = pageMessages.stream().map(row -> row.message().getId()).toList();
        List<InquiryMessageImage> images = inquiryMessageImageRepository.findByMessageIdInOrderBySortOrderAsc(
                messageIds);
        Map<Long, List<InquiryMessageImage>> imagesByMessageId = images.stream()
                .collect(Collectors.groupingBy(InquiryMessageImage::getMessageId));

        return InquiryMessagePageResponse.of(pageMessages, imagesByMessageId, hasNext);
    }

    @Transactional
    public void deleteMessage(InquiryRequester requester, Long roomId, Long messageId) {
        inquiryRoomService.getOwnedRoom(roomId, requester);
        InquiryMessage message = getMessageInRoom(roomId, messageId);
        validateWrittenByUser(message);

        message.delete(LocalDateTime.now(clock));
    }

    private InquiryMessage getMessageInRoom(Long roomId, Long messageId) {
        InquiryMessage message = inquiryMessageRepository.findById(messageId)
                .orElseThrow(() -> new CIllegalArgumentException(ErrorDetail.ENTITY_NOT_FOUND)
                        .addContext("messageId", messageId));

        if (!message.getRoomId().equals(roomId)) {
            throw new CIllegalArgumentException(ErrorDetail.ENTITY_NOT_FOUND)
                    .addContext("messageId", messageId)
                    .addContext("roomId", roomId);
        }
        return message;
    }

    private void validateWrittenByUser(InquiryMessage message) {
        if (!message.isWrittenByUser()) {
            throw new CIllegalArgumentException(ErrorDetail.FORBIDDEN_RESOURCE)
                    .addContext("messageId", message.getId());
        }
    }

    private void confirmImages(InquiryRoom room, List<String> imageUrls) {
        if (CollectionUtils.isEmpty(imageUrls)) {
            return;
        }
        inquiryImageService.confirmImages(room, imageUrls);
    }

    private List<InquiryMessageImage> saveImages(Long messageId, List<String> imageUrls) {
        if (CollectionUtils.isEmpty(imageUrls)) {
            return List.of();
        }

        List<InquiryMessageImage> images = new ArrayList<>();
        for (int i = 0; i < imageUrls.size(); i++) {
            images.add(inquiryMessageImageRepository.save(new InquiryMessageImage(messageId, imageUrls.get(i), i)));
        }
        return images;
    }

    public record WrittenUserMessage(InquiryMessage message, List<InquiryMessageImage> images) {
    }
}
