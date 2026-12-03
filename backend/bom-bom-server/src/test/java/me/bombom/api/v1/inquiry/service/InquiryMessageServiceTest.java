package me.bombom.api.v1.inquiry.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import me.bombom.api.v1.TestFixture;
import me.bombom.api.v1.common.exception.CIllegalArgumentException;
import me.bombom.api.v1.common.exception.ErrorDetail;
import me.bombom.api.v1.inquiry.domain.InquiryRoom;
import me.bombom.api.v1.inquiry.dto.InquiryRequester;
import me.bombom.api.v1.inquiry.dto.request.SendInquiryMessageRequest;
import me.bombom.api.v1.inquiry.dto.response.InquiryMessageResponse;
import me.bombom.api.v1.inquiry.event.InquiryMessageSentEvent;
import me.bombom.api.v1.inquiry.repository.InquiryRoomRepository;
import me.bombom.api.v1.member.domain.Member;
import me.bombom.api.v1.member.repository.MemberRepository;
import me.bombom.support.integration.IntegrationTest;
import me.bombom.support.s3.FakeS3ImageUploader;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.web.multipart.MultipartFile;

@RecordApplicationEvents
@IntegrationTest
class InquiryMessageServiceTest {

    @Autowired
    private InquiryMessageService inquiryMessageService;

    @Autowired
    private InquiryRoomRepository inquiryRoomRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ApplicationEvents applicationEvents;

    @Autowired
    private InquiryImageService inquiryImageService;

    @Autowired
    private FakeS3ImageUploader fakeS3ImageUploader;

    @Value("${spring.cloud.aws.s3.inquiry-bucket}")
    private String inquiryBucketName;

    @Test
    void 메시지를_삭제하면_물리적으로_삭제되지_않고_deletedAt만_채워진다() {
        InquiryRoom room = inquiryRoomRepository.save(InquiryRoom.createMemberInquiryRoom(1L, 1L));
        InquiryRequester requester = new InquiryRequester(1L, null);
        InquiryMessageResponse sent = inquiryMessageService.sendMessage(
                requester, room.getId(), new SendInquiryMessageRequest("삭제될 메시지", List.of()));

        inquiryMessageService.deleteMessage(requester, room.getId(), sent.id());

        Integer physicalCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM inquiry_message WHERE id = ?", Integer.class, sent.id());
        Timestamp deletedAt = jdbcTemplate.queryForObject(
                "SELECT deleted_at FROM inquiry_message WHERE id = ?", Timestamp.class, sent.id());
        assertSoftly(softly -> {
            softly.assertThat(physicalCount).isEqualTo(1);
            softly.assertThat(deletedAt).isNotNull();
        });
    }

    @Test
    void 메시지를_전송하면_담당자_정보를_담은_이벤트가_발행된다() {
        InquiryRoom room = inquiryRoomRepository.save(InquiryRoom.createMemberInquiryRoom(1L, 1L));
        jdbcTemplate.update("UPDATE inquiry_room SET assignee_id = ? WHERE id = ?", 99L, room.getId());
        InquiryRequester requester = new InquiryRequester(1L, null);

        inquiryMessageService.sendMessage(requester, room.getId(), new SendInquiryMessageRequest("문의합니다", List.of()));

        List<InquiryMessageSentEvent> events = applicationEvents.stream(InquiryMessageSentEvent.class).toList();
        assertSoftly(softly -> {
            softly.assertThat(events).hasSize(1);
            softly.assertThat(events.get(0).content()).isEqualTo("문의합니다");
            softly.assertThat(events.get(0).assigneeId()).isEqualTo(99L);
        });
    }

    @Test
    void 내용과_이미지가_모두_없으면_메시지를_전송할_수_없다() {
        InquiryRoom room = inquiryRoomRepository.save(InquiryRoom.createMemberInquiryRoom(1L, 1L));
        InquiryRequester requester = new InquiryRequester(1L, null);
        SendInquiryMessageRequest request = new SendInquiryMessageRequest("", List.of());

        assertThatThrownBy(() -> inquiryMessageService.sendMessage(requester, room.getId(), request))
                .isInstanceOf(CIllegalArgumentException.class)
                .hasFieldOrPropertyWithValue("errorDetail", ErrorDetail.INVALID_INPUT_VALUE);
    }

    @Test
    void 이미지_없이_공백만_있는_메시지는_전송할_수_없다() {
        InquiryRoom room = inquiryRoomRepository.save(InquiryRoom.createMemberInquiryRoom(1L, 1L));
        InquiryRequester requester = new InquiryRequester(1L, null);
        SendInquiryMessageRequest request = new SendInquiryMessageRequest(" \n\t ", List.of());

        assertThatThrownBy(() -> inquiryMessageService.sendMessage(requester, room.getId(), request))
                .isInstanceOf(CIllegalArgumentException.class)
                .hasFieldOrPropertyWithValue("errorDetail", ErrorDetail.INVALID_INPUT_VALUE);
    }

    @Test
    void 이미지를_포함한_메시지를_전송하면_이미지가_순서대로_저장된다() {
        InquiryRoom room = inquiryRoomRepository.save(InquiryRoom.createMemberInquiryRoom(1L, 1L));
        InquiryRequester requester = new InquiryRequester(1L, null);
        List<String> imageUrls = uploadImages(requester, 2);

        InquiryMessageResponse sent = inquiryMessageService.sendMessage(
                requester, room.getId(), new SendInquiryMessageRequest("사진 첨부", imageUrls));

        List<String> savedImageUrls = jdbcTemplate.queryForList(
                "SELECT image_url FROM inquiry_message_image WHERE message_id = ? ORDER BY sort_order",
                String.class, sent.id());
        assertSoftly(softly -> {
            softly.assertThat(sent.imageUrls()).containsExactlyElementsOf(imageUrls);
            softly.assertThat(savedImageUrls).containsExactlyElementsOf(imageUrls);
        });
    }

    @Test
    void 업로드한_이미지는_메시지에_첨부되기_전까지_pending_상태다() {
        InquiryRequester requester = new InquiryRequester(1L, null);

        List<String> imageUrls = uploadImages(requester, 1);

        assertThat(tagsOf(imageUrls.getFirst())).containsEntry("status", "pending");
    }

    @Test
    void 메시지에_첨부된_이미지는_linked_상태로_확정된다() {
        InquiryRoom room = inquiryRoomRepository.save(InquiryRoom.createMemberInquiryRoom(1L, 1L));
        InquiryRequester requester = new InquiryRequester(1L, null);
        List<String> imageUrls = uploadImages(requester, 2);

        inquiryMessageService.sendMessage(
                requester, room.getId(), new SendInquiryMessageRequest("사진 첨부", imageUrls));

        assertSoftly(softly -> imageUrls.forEach(imageUrl ->
                softly.assertThat(tagsOf(imageUrl)).containsEntry("status", "linked")));
    }

    @Test
    void 다른_사람이_업로드한_이미지는_첨부할_수_없다() {
        InquiryRoom room = inquiryRoomRepository.save(InquiryRoom.createMemberInquiryRoom(1L, 1L));
        InquiryRequester requester = new InquiryRequester(1L, null);
        List<String> othersImageUrls = uploadImages(new InquiryRequester(2L, null), 1);
        SendInquiryMessageRequest request = new SendInquiryMessageRequest("남의 사진", othersImageUrls);

        assertThatThrownBy(() -> inquiryMessageService.sendMessage(requester, room.getId(), request))
                .isInstanceOf(CIllegalArgumentException.class)
                .hasFieldOrPropertyWithValue("errorDetail", ErrorDetail.INVALID_INQUIRY_IMAGE);
        assertSoftly(softly -> {
            softly.assertThat(countMessages(room.getId())).isZero();
            softly.assertThat(tagsOf(othersImageUrls.getFirst())).containsEntry("status", "pending");
        });
    }

    @Test
    void 업로드하지_않은_외부_이미지_URL은_첨부할_수_없다() {
        InquiryRoom room = inquiryRoomRepository.save(InquiryRoom.createMemberInquiryRoom(1L, 1L));
        InquiryRequester requester = new InquiryRequester(1L, null);
        SendInquiryMessageRequest request = new SendInquiryMessageRequest(
                "외부 사진", List.of("https://evil.example.com/inquiry/202612/image.png"));

        assertThatThrownBy(() -> inquiryMessageService.sendMessage(requester, room.getId(), request))
                .isInstanceOf(CIllegalArgumentException.class)
                .hasFieldOrPropertyWithValue("errorDetail", ErrorDetail.INVALID_INQUIRY_IMAGE);
        assertThat(countMessages(room.getId())).isZero();
    }

    @Test
    void 버킷에_존재하지_않는_이미지는_첨부할_수_없다() {
        InquiryRoom room = inquiryRoomRepository.save(InquiryRoom.createMemberInquiryRoom(1L, 1L));
        InquiryRequester requester = new InquiryRequester(1L, null);
        String notUploadedImageUrl = fakeS3ImageUploader.getUrl(inquiryBucketName, "inquiry/202612/not-uploaded.png");
        SendInquiryMessageRequest request = new SendInquiryMessageRequest("없는 사진", List.of(notUploadedImageUrl));

        assertThatThrownBy(() -> inquiryMessageService.sendMessage(requester, room.getId(), request))
                .isInstanceOf(CIllegalArgumentException.class)
                .hasFieldOrPropertyWithValue("errorDetail", ErrorDetail.INVALID_INQUIRY_IMAGE);
        assertThat(countMessages(room.getId())).isZero();
    }

    @Test
    void 삭제된_메시지는_조회되지_않는다() {
        InquiryRoom room = inquiryRoomRepository.save(InquiryRoom.createMemberInquiryRoom(1L, 1L));
        InquiryRequester requester = new InquiryRequester(1L, null);
        InquiryMessageResponse sent = inquiryMessageService.sendMessage(
                requester, room.getId(), new SendInquiryMessageRequest("삭제될 메시지", List.of()));

        inquiryMessageService.deleteMessage(requester, room.getId(), sent.id());

        List<InquiryMessageResponse> messages = inquiryMessageService
                .getMessagesAndMarkAsRead(requester, room.getId(), null, 20)
                .messages();
        assertThat(messages).isEmpty();
    }

    @Test
    void cursor가_없으면_조회된_메시지_중_최신_id로_읽음_처리된다() {
        InquiryRoom room = inquiryRoomRepository.save(InquiryRoom.createMemberInquiryRoom(1L, 1L));
        InquiryRequester requester = new InquiryRequester(1L, null);
        inquiryMessageService.sendMessage(requester, room.getId(), new SendInquiryMessageRequest("메시지1", List.of()));
        InquiryMessageResponse last = inquiryMessageService.sendMessage(
                requester, room.getId(), new SendInquiryMessageRequest("메시지2", List.of()));

        inquiryMessageService.getMessagesAndMarkAsRead(requester, room.getId(), null, 20);

        Long lastReadMessageIdByUser = jdbcTemplate.queryForObject(
                "SELECT last_read_message_id_by_user FROM inquiry_room WHERE id = ?", Long.class, room.getId());
        assertThat(lastReadMessageIdByUser).isEqualTo(last.id());
    }

    @Test
    void cursor가_있으면_읽음_처리되지_않는다() {
        InquiryRoom room = inquiryRoomRepository.save(InquiryRoom.createMemberInquiryRoom(1L, 1L));
        InquiryRequester requester = new InquiryRequester(1L, null);
        InquiryMessageResponse first = inquiryMessageService.sendMessage(
                requester, room.getId(), new SendInquiryMessageRequest("메시지1", List.of()));
        inquiryMessageService.sendMessage(requester, room.getId(), new SendInquiryMessageRequest("메시지2", List.of()));

        inquiryMessageService.getMessagesAndMarkAsRead(requester, room.getId(), first.id(), 20);

        Long lastReadMessageIdByUser = jdbcTemplate.queryForObject(
                "SELECT last_read_message_id_by_user FROM inquiry_room WHERE id = ?", Long.class, room.getId());
        assertThat(lastReadMessageIdByUser).isNull();
    }

    @Test
    void 어드민_메시지에_작성자_닉네임이_함께_조회된다() {
        Member admin = memberRepository.save(TestFixture.createUniqueMember("상담봄봄", "admin-nickname-1"));
        InquiryRoom room = inquiryRoomRepository.save(InquiryRoom.createMemberInquiryRoom(1L, 1L));
        InquiryRequester requester = new InquiryRequester(1L, null);
        insertAdminMessage(room.getId(), admin.getId(), "답변드립니다");

        List<InquiryMessageResponse> messages = inquiryMessageService
                .getMessagesAndMarkAsRead(requester, room.getId(), null, 20)
                .messages();

        assertSoftly(softly -> {
            softly.assertThat(messages).hasSize(1);
            softly.assertThat(messages.get(0).adminNickname()).isEqualTo("상담봄봄");
        });
    }

    @Test
    void 유저_메시지의_작성자_닉네임은_null이다() {
        InquiryRoom room = inquiryRoomRepository.save(InquiryRoom.createMemberInquiryRoom(1L, 1L));
        InquiryRequester requester = new InquiryRequester(1L, null);
        inquiryMessageService.sendMessage(requester, room.getId(), new SendInquiryMessageRequest("문의합니다", List.of()));

        List<InquiryMessageResponse> messages = inquiryMessageService
                .getMessagesAndMarkAsRead(requester, room.getId(), null, 20)
                .messages();

        assertSoftly(softly -> {
            softly.assertThat(messages).hasSize(1);
            softly.assertThat(messages.get(0).adminNickname()).isNull();
        });
    }

    @Test
    void 작성자_회원이_존재하지_않으면_닉네임은_null이다() {
        InquiryRoom room = inquiryRoomRepository.save(InquiryRoom.createMemberInquiryRoom(1L, 1L));
        InquiryRequester requester = new InquiryRequester(1L, null);
        insertAdminMessage(room.getId(), 999_999L, "탈퇴한 담당자의 답변");

        List<InquiryMessageResponse> messages = inquiryMessageService
                .getMessagesAndMarkAsRead(requester, room.getId(), null, 20)
                .messages();

        assertSoftly(softly -> {
            softly.assertThat(messages).hasSize(1);
            softly.assertThat(messages.get(0).adminNickname()).isNull();
        });
    }

    private List<String> uploadImages(InquiryRequester requester, int count) {
        List<MultipartFile> images = IntStream.range(0, count)
                .mapToObj(i -> (MultipartFile) new MockMultipartFile(
                        "images", i + ".png", "image/png", ("image" + i).getBytes()))
                .toList();
        return inquiryImageService.uploadImages(requester, images);
    }

    private Map<String, String> tagsOf(String imageUrl) {
        return fakeS3ImageUploader.getTags(inquiryBucketName, objectKeyOf(imageUrl)).orElseThrow();
    }

    private String objectKeyOf(String imageUrl) {
        return imageUrl.substring(imageUrl.indexOf("inquiry/"));
    }

    private Integer countMessages(Long roomId) {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM inquiry_message WHERE room_id = ?", Integer.class, roomId);
    }

    private void insertAdminMessage(Long roomId, Long adminId, String content) {
        jdbcTemplate.update("""
                INSERT INTO inquiry_message (room_id, sender_type, admin_id, content, created_at, updated_at)
                VALUES (?, 'ADMIN', ?, ?, NOW(6), NOW(6))
                """, roomId, adminId, content);
    }
}
