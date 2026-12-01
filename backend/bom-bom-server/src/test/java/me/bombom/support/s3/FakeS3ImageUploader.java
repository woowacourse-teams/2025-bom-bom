package me.bombom.support.s3;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import me.bombom.api.v1.common.S3ImageUploader;
import me.bombom.support.testdouble.ResettableTestDouble;

/**
 * 이미지 업로드 통합 테스트에서 실제 S3에 접근하지 않고 업로드 요청 내역과 오브젝트 태그를 메모리에 기록하고
 * 고정된 형태의 URL을 반환한다.
 */
public class FakeS3ImageUploader extends S3ImageUploader implements ResettableTestDouble {

    private final List<UploadRequest> uploadRequests = new ArrayList<>();
    private final Map<String, Map<String, String>> tagsByLocation = new HashMap<>();

    public FakeS3ImageUploader() {
        super(null, null);
    }

    @Override
    public String upload(String bucketName, String key, InputStream inputStream, Map<String, String> tags) {
        uploadRequests.add(new UploadRequest(bucketName, key));
        tagsByLocation.put(location(bucketName, key), new HashMap<>(tags));
        return getUrl(bucketName, key);
    }

    @Override
    public String getUrl(String bucketName, String key) {
        return "https://" + bucketName + ".s3.amazonaws.com/" + key;
    }

    @Override
    public Optional<Map<String, String>> getTags(String bucketName, String key) {
        return Optional.ofNullable(tagsByLocation.get(location(bucketName, key)))
                .map(Map::copyOf);
    }

    @Override
    public void putTags(String bucketName, String key, Map<String, String> tags) {
        tagsByLocation.put(location(bucketName, key), new HashMap<>(tags));
    }

    public List<UploadRequest> getUploadRequests() {
        return List.copyOf(uploadRequests);
    }

    @Override
    public void reset() {
        uploadRequests.clear();
        tagsByLocation.clear();
    }

    private String location(String bucketName, String key) {
        return bucketName + "/" + key;
    }

    public record UploadRequest(String bucketName, String key) {
    }
}
