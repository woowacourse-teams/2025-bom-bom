package me.bombom.api.v1.inquiry.dto;

import java.util.List;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import me.bombom.api.v1.common.exception.ErrorDetail;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

public record InquiryMessageContent(String content, List<String> imageUrls) {

    public InquiryMessageContent(String content, List<String> imageUrls) {
        if (!StringUtils.hasText(content) && CollectionUtils.isEmpty(imageUrls)) {
            throw new CIllegalArgumentException(ErrorDetail.INVALID_INPUT_VALUE)
                    .addContext("reason", "content_or_images_required");
        }
        this.content = content;
        this.imageUrls = imageUrls;
    }
}
