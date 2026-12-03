package me.bombom.api.v1.common;

import io.awspring.cloud.s3.ObjectMetadata;
import io.awspring.cloud.s3.S3Exception;
import io.awspring.cloud.s3.S3Resource;
import io.awspring.cloud.s3.S3Template;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import me.bombom.api.v1.common.exception.CServerErrorException;
import me.bombom.api.v1.common.exception.ErrorDetail;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.awscore.AwsRequestOverrideConfiguration;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.Tag;

@Component
@RequiredArgsConstructor
public class S3ImageUploader {

    private static final Duration TAGGING_API_CALL_TIMEOUT = Duration.ofSeconds(3);

    private final S3Template s3Template;
    private final S3Client s3Client;

    public String upload(String bucketName, String key, InputStream inputStream) {
        return upload(bucketName, key, inputStream, Map.of());
    }

    public String upload(String bucketName, String key, InputStream inputStream, Map<String, String> tags) {
        try {
            S3Resource uploaded = s3Template.upload(bucketName, key, inputStream, toMetadata(tags));
            return uploaded.getURL().toString();
        } catch (S3Exception e) {
            throw new CServerErrorException(ErrorDetail.INTERNAL_SERVER_ERROR)
                    .addContext("operation", "s3Upload")
                    .addContext("bucketName", bucketName)
                    .addContext("key", key)
                    .addContext("message", e.getMessage());
        } catch (SdkException | IOException e) {
            throw new CServerErrorException(ErrorDetail.INTERNAL_SERVER_ERROR)
                    .addContext("operation", "s3GetImageUrl")
                    .addContext("bucketName", bucketName)
                    .addContext("key", key)
                    .addContext("message", e.getMessage());
        }
    }

    public String getUrl(String bucketName, String key) {
        return s3Client.utilities()
                .getUrl(request -> request.bucket(bucketName).key(key))
                .toString();
    }

    public Optional<Map<String, String>> getTags(String bucketName, String key) {
        try {
            Map<String, String> tags = s3Client.getObjectTagging(request -> request.bucket(bucketName)
                            .key(key)
                            .overrideConfiguration(this::applyTaggingTimeout))
                    .tagSet()
                    .stream()
                    .collect(Collectors.toMap(Tag::key, Tag::value));
            return Optional.of(tags);
        } catch (NoSuchKeyException e) {
            return Optional.empty();
        } catch (SdkException e) {
            throw new CServerErrorException(ErrorDetail.INTERNAL_SERVER_ERROR)
                    .addContext("operation", "s3GetObjectTagging")
                    .addContext("bucketName", bucketName)
                    .addContext("key", key)
                    .addContext("message", e.getMessage());
        }
    }

    public void putTags(String bucketName, String key, Map<String, String> tags) {
        try {
            s3Client.putObjectTagging(request -> request.bucket(bucketName)
                    .key(key)
                    .tagging(tagging -> tagging.tagSet(toTagSet(tags)))
                    .overrideConfiguration(this::applyTaggingTimeout));
        } catch (SdkException e) {
            throw new CServerErrorException(ErrorDetail.INTERNAL_SERVER_ERROR)
                    .addContext("operation", "s3PutObjectTagging")
                    .addContext("bucketName", bucketName)
                    .addContext("key", key)
                    .addContext("message", e.getMessage());
        }
    }

    private void applyTaggingTimeout(AwsRequestOverrideConfiguration.Builder configuration) {
        configuration.apiCallTimeout(TAGGING_API_CALL_TIMEOUT);
    }

    private ObjectMetadata toMetadata(Map<String, String> tags) {
        if (tags.isEmpty()) {
            return null;
        }
        String tagging = tags.entrySet()
                .stream()
                .map(tag -> encode(tag.getKey()) + "=" + encode(tag.getValue()))
                .collect(Collectors.joining("&"));
        return ObjectMetadata.builder()
                .tagging(tagging)
                .build();
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private List<Tag> toTagSet(Map<String, String> tags) {
        return tags.entrySet()
                .stream()
                .map(tag -> Tag.builder().key(tag.getKey()).value(tag.getValue()).build())
                .toList();
    }
}
