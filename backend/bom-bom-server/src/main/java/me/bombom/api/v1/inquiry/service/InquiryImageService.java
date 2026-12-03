package me.bombom.api.v1.inquiry.service;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import me.bombom.api.v1.common.S3ImageUploader;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import me.bombom.api.v1.common.exception.CServerErrorException;
import me.bombom.api.v1.common.exception.ErrorDetail;
import me.bombom.api.v1.image.domain.ImageUploadBucketKey;
import me.bombom.api.v1.image.service.ImageUploadTokenConsumeHandler;
import me.bombom.api.v1.inquiry.domain.InquiryRoom;
import me.bombom.api.v1.inquiry.dto.InquiryRequester;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class InquiryImageService {

    private static final String IMAGE_PREFIX = "inquiry";
    private static final DateTimeFormatter DATE_PATH_FORMATTER = DateTimeFormatter.ofPattern("yyyyMM");
    private static final int MAX_IMAGE_COUNT = 4;
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of("image/png", "image/jpeg", "image/gif",
            "image/webp");

    private static final String STATUS_TAG_NAME = "status";
    private static final String PENDING_STATUS = "pending";
    private static final String LINKED_STATUS = "linked";
    private static final String MEMBER_ID_TAG_NAME = "member-id";
    private static final String GUEST_ID_TAG_NAME = "guest-id";

    private final S3ImageUploader imageUploader;
    private final ImageUploadTokenConsumeHandler imageUploadTokenConsumeHandler;

    @Value("${spring.cloud.aws.s3.inquiry-bucket}")
    private String inquiryBucketName;

    public List<String> uploadImages(InquiryRequester requester, List<MultipartFile> images) {
        validateRequester(requester);
        validateImageCount(images);
        images.forEach(this::validateImageContentType);

        ImageUploadBucketKey bucketKey = ImageUploadBucketKey.ofRequester(
                requester.memberId(), requester.guestId());
        consumeTokens(bucketKey, images.size());

        Map<String, String> tags = createPendingTags(requester);
        try {
            return images.stream()
                    .map(image -> uploadImage(image, tags))
                    .toList();
        } catch (RuntimeException e) {
            imageUploadTokenConsumeHandler.refund(bucketKey, images.size());
            throw e;
        }
    }

    public void confirmImages(InquiryRoom room, List<String> imageUrls) {
        Map<String, Map<String, String>> tagsByObjectKey = new LinkedHashMap<>();
        for (String imageUrl : imageUrls) {
            String objectKey = toObjectKey(imageUrl);
            Map<String, String> tags = imageUploader.getTags(inquiryBucketName, objectKey)
                    .orElseThrow(() -> invalidImage(imageUrl, "image_not_found"));
            validateUploadedBy(room, imageUrl, tags);
            tagsByObjectKey.put(objectKey, tags);
        }
        tagsByObjectKey.forEach(this::markLinked);
    }

    private String toObjectKey(String imageUrl) {
        int keyStart = imageUrl.indexOf("/" + IMAGE_PREFIX + "/");
        if (keyStart < 0) {
            throw invalidImage(imageUrl, "not_inquiry_image");
        }
        String objectKey = imageUrl.substring(keyStart + 1);
        if (!imageUploader.getUrl(inquiryBucketName, objectKey).equals(imageUrl)) {
            throw invalidImage(imageUrl, "not_inquiry_image");
        }
        return objectKey;
    }

    private void validateUploadedBy(InquiryRoom room, String imageUrl, Map<String, String> tags) {
        Long uploaderMemberId =
                tags.containsKey(MEMBER_ID_TAG_NAME) ? Long.valueOf(tags.get(MEMBER_ID_TAG_NAME)) : null;
        String uploaderGuestId = tags.get(GUEST_ID_TAG_NAME);
        if (!room.isOwnedBy(uploaderMemberId, uploaderGuestId)) {
            throw invalidImage(imageUrl, "image_not_owned");
        }
    }

    private void markLinked(String objectKey, Map<String, String> tags) {
        Map<String, String> linkedTags = new HashMap<>(tags);
        linkedTags.put(STATUS_TAG_NAME, LINKED_STATUS);
        imageUploader.putTags(inquiryBucketName, objectKey, linkedTags);
    }

    private CIllegalArgumentException invalidImage(String image, String reason) {
        return new CIllegalArgumentException(ErrorDetail.INVALID_INQUIRY_IMAGE)
                .addContext("reason", reason)
                .addContext("image", image);
    }

    private Map<String, String> createPendingTags(InquiryRequester requester) {
        Map<String, String> tags = new HashMap<>();
        tags.put(STATUS_TAG_NAME, PENDING_STATUS);
        if (requester.memberId() != null) {
            tags.put(MEMBER_ID_TAG_NAME, String.valueOf(requester.memberId()));
        }
        if (requester.guestId() != null) {
            tags.put(GUEST_ID_TAG_NAME, requester.guestId());
        }
        return tags;
    }

    private void validateRequester(InquiryRequester requester) {
        if (requester.memberId() == null && requester.guestId() == null) {
            throw new CIllegalArgumentException(ErrorDetail.MISSING_REQUESTER_IDENTIFIER);
        }
    }

    private void consumeTokens(ImageUploadBucketKey bucketKey, int imageCount) {
        if (!imageUploadTokenConsumeHandler.consumeIfWithinRateLimit(bucketKey, imageCount)) {
            throw new CIllegalArgumentException(ErrorDetail.IMAGE_UPLOAD_RATE_LIMIT_EXCEEDED)
                    .addContext("imageCount", imageCount);
        }
    }

    private void validateImageCount(List<MultipartFile> images) {
        if (images.size() > MAX_IMAGE_COUNT) {
            throw new CIllegalArgumentException(ErrorDetail.INVALID_INPUT_VALUE)
                    .addContext("reason", "max_image_count_exceeded")
                    .addContext("imageCount", images.size());
        }
    }

    private void validateImageContentType(MultipartFile image) {
        String contentType = image.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new CIllegalArgumentException(ErrorDetail.INVALID_INPUT_VALUE)
                    .addContext("reason", "unsupported_image_content_type")
                    .addContext("contentType", contentType);
        }
    }

    private String uploadImage(MultipartFile image, Map<String, String> tags) {
        String objectKey = createObjectKey(image);
        try (InputStream inputStream = image.getInputStream()) {
            return imageUploader.upload(inquiryBucketName, objectKey, inputStream, tags);
        } catch (IOException e) {
            throw new CServerErrorException(ErrorDetail.INTERNAL_SERVER_ERROR)
                    .addContext("operation", "inquiryImageStreamRead");
        }
    }

    private String createObjectKey(MultipartFile image) {
        String ext = StringUtils.getFilenameExtension(image.getOriginalFilename());
        String fileName = StringUtils.hasText(ext) ? UUID.randomUUID() + "." + ext : UUID.randomUUID().toString();
        String datePath = LocalDate.now().format(DATE_PATH_FORMATTER);
        return IMAGE_PREFIX + "/" + datePath + "/" + fileName;
    }
}
