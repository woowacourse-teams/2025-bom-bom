package me.bombom.api.v1.inquiry.repository;

import static me.bombom.api.v1.inquiry.domain.QInquiryMessage.inquiryMessage;
import static me.bombom.api.v1.inquiry.domain.QInquiryRoom.inquiryRoom;
import static me.bombom.api.v1.member.domain.QMember.member;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import me.bombom.api.v1.inquiry.domain.InquirySenderType;
import me.bombom.api.v1.inquiry.domain.QInquiryMessage;
import me.bombom.api.v1.inquiry.dto.InquiryRoomWithAssignee;
import me.bombom.api.v1.inquiry.dto.QInquiryRoomWithAssignee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;

@RequiredArgsConstructor
public class InquiryRoomRepositoryImpl implements CustomInquiryRoomRepository {

    private final JPAQueryFactory jpaQueryFactory;

    // TODO: 커서 기반 페이지네이션으로 수정
    @Override
    public Page<InquiryRoomWithAssignee> findRoomsByRequester(
            Long memberId,
            String guestId,
            LocalDateTime visibleSince,
            Pageable pageable
    ) {
        BooleanExpression requesterEq = requesterEq(memberId, guestId);
        BooleanExpression hasMessageSince = hasMessageSince(visibleSince);

        List<InquiryRoomWithAssignee> content = selectRoomWithAssignee()
                .leftJoin(inquiryMessage).on(inquiryMessage.roomId.eq(inquiryRoom.id))
                .where(requesterEq, hasMessageSince)
                .groupBy(inquiryRoom.id, member.id)
                .orderBy(inquiryMessage.id.max().desc(), inquiryRoom.id.desc())
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        JPAQuery<Long> countQuery = jpaQueryFactory
                .select(inquiryRoom.count())
                .from(inquiryRoom)
                .where(requesterEq, hasMessageSince);

        return PageableExecutionUtils.getPage(content, pageable, countQuery::fetchOne);
    }

    @Override
    public Optional<InquiryRoomWithAssignee> findRoomWithAssigneeById(Long roomId) {
        return Optional.ofNullable(selectRoomWithAssignee()
                .where(inquiryRoom.id.eq(roomId))
                .fetchFirst());
    }

    @Override
    public boolean existsUnreadAdminMessage(Long memberId, String guestId, LocalDateTime visibleSince) {
        Integer result = jpaQueryFactory
                .selectOne()
                .from(inquiryRoom)
                .join(inquiryMessage).on(inquiryMessage.roomId.eq(inquiryRoom.id))
                .where(
                        requesterEq(memberId, guestId),
                        hasMessageSince(visibleSince),
                        inquiryMessage.senderType.eq(InquirySenderType.ADMIN),
                        inquiryRoom.lastReadMessageIdByUser.isNull()
                                .or(inquiryMessage.id.gt(inquiryRoom.lastReadMessageIdByUser))
                )
                .fetchFirst();

        return result != null;
    }

    private BooleanExpression requesterEq(Long memberId, String guestId) {
        return memberId != null
                ? inquiryRoom.memberId.eq(memberId)
                : inquiryRoom.guestId.eq(guestId);
    }

    private BooleanExpression hasMessageSince(LocalDateTime visibleSince) {
        if (visibleSince == null) {
            return null;
        }
        QInquiryMessage recentMessage = new QInquiryMessage("recentMessage");
        return JPAExpressions.selectOne()
                .from(recentMessage)
                .where(
                        recentMessage.roomId.eq(inquiryRoom.id),
                        recentMessage.createdAt.goe(visibleSince)
                )
                .exists();
    }

    private JPAQuery<InquiryRoomWithAssignee> selectRoomWithAssignee() {
        return jpaQueryFactory
                .select(new QInquiryRoomWithAssignee(inquiryRoom, member.nickname))
                .from(inquiryRoom)
                .leftJoin(member).on(member.id.eq(inquiryRoom.assigneeId));
    }
}
