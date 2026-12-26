package me.bombom.api.v1.league.interceptor;

import java.time.LocalDate;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/**
 * 오늘 접속 XP를 이미 처리한 회원. 요청마다 DB를 확인하지 않으려고 서버 메모리에 하루치만 담는다.
 * 서버가 여러 대이거나 다시 켜져서 기억이 없어도, 하루 한 번은 DB의 요일 비트가 지킨다.
 */
@Component
public class LeagueVisitCache {

    private volatile VisitedMembers visitedMembers = new VisitedMembers(LocalDate.MIN);

    /**
     * @return 오늘 처음 온 회원이면 true
     */
    public boolean addIfAbsent(LocalDate today, Long memberId) {
        return membersOf(today).memberIds().add(memberId);
    }

    public void remove(LocalDate today, Long memberId) {
        membersOf(today).memberIds().remove(memberId);
    }

    public void clear() {
        visitedMembers = new VisitedMembers(LocalDate.MIN);
    }

    private VisitedMembers membersOf(LocalDate today) {
        VisitedMembers current = visitedMembers;
        if (current.date().equals(today)) {
            return current;
        }
        return replaceWith(today);
    }

    private synchronized VisitedMembers replaceWith(LocalDate today) {
        if (!visitedMembers.date().equals(today)) {
            visitedMembers = new VisitedMembers(today);
        }
        return visitedMembers;
    }

    private record VisitedMembers(
            LocalDate date,
            Set<Long> memberIds
    ) {

        private VisitedMembers(LocalDate date) {
            this(date, ConcurrentHashMap.newKeySet());
        }
    }
}
