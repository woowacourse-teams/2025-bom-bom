package me.bombom.api.v1.league.domain;

import java.time.DayOfWeek;
import java.util.Arrays;
import java.util.List;
import lombok.NonNull;

/**
 * 월요일부터 일요일까지 하루에 읽은 뉴스레터 수를 일곱 자리 숫자로 적은 값. "3100000"이면 월 3개, 화 1개다.
 *
 * <p>읽기 이벤트는 비동기라 자정 앞뒤로 순서가 바뀔 수 있다. 마지막 날짜 하나가 아니라 요일별로 세야
 * 늦게 온 어제 읽기에도 맞는 XP를 줄 수 있다. XP는 하루 3개까지만 주므로 9개를 넘으면 9로 둔다.
 */
public record WeeklyReadCounts(
        @NonNull String value
) {

    public static final int DAYS = 7;

    private static final int MAX_COUNT = 9;
    private static final char NONE = '0';

    public static WeeklyReadCounts of(String value) {
        return new WeeklyReadCounts(value);
    }

    public static WeeklyReadCounts empty() {
        return new WeeklyReadCounts(String.valueOf(NONE).repeat(DAYS));
    }

    public int on(@NonNull DayOfWeek dayOfWeek) {
        return value.charAt(dayOfWeek.ordinal()) - NONE;
    }

    public WeeklyReadCounts increase(@NonNull DayOfWeek dayOfWeek) {
        StringBuilder counts = new StringBuilder(value);
        int increased = Math.min(on(dayOfWeek) + 1, MAX_COUNT);
        counts.setCharAt(dayOfWeek.ordinal(), (char) (NONE + increased));
        return new WeeklyReadCounts(counts.toString());
    }

    public List<DayOfWeek> readDays() {
        return Arrays.stream(DayOfWeek.values())
                .filter(dayOfWeek -> on(dayOfWeek) > 0)
                .toList();
    }
}
