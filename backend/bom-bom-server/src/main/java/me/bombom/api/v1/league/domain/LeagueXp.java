package me.bombom.api.v1.league.domain;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * 리그 XP를 얼마나 주는지 정한 규칙. 하루 최대 58, 한 주 최대 606이다.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class LeagueXp {

    public static final int VISIT = 3;
    public static final int READ = 10;
    public static final int FIRST_READ_OF_DAY = 10;
    public static final int ARRIVAL_DAY_READ = 5;
    public static final int MAX_REWARDED_READS_PER_DAY = 3;
    public static final int KEEP_READ_DAYS = 3;

    private static final int THREE_READ_DAYS = 50;
    private static final int FIVE_READ_DAYS = 100;
    private static final int KEEP_WEEK = 10;
    private static final int MAX_KEEP_BONUS = 50;

    /**
     * @param readOrderOfDay 그날 몇 번째로 읽은 뉴스레터인지(1부터). 3개까지만 XP를 준다.
     * @param arrivalDay     도착한 날에 읽었는지
     */
    public static int ofRead(int readOrderOfDay, boolean arrivalDay) {
        if (readOrderOfDay > MAX_REWARDED_READS_PER_DAY) {
            return 0;
        }
        int firstReadBonus = readOrderOfDay == 1 ? FIRST_READ_OF_DAY : 0;
        int arrivalDayBonus = arrivalDay ? ARRIVAL_DAY_READ : 0;
        return READ + firstReadBonus + arrivalDayBonus;
    }

    /**
     * 읽은 날이 하루 늘어난 순간 받는 보너스. 3일째와 5일째에만 있고, 5일을 읽으면 둘 다 받는다.
     */
    public static int ofReadDays(int readDays) {
        return switch (readDays) {
            case 3 -> THREE_READ_DAYS;
            case 5 -> FIVE_READ_DAYS;
            default -> 0;
        };
    }

    /**
     * 꾸준함 보너스. 월요일에 이 점수를 받고 시작한다.
     */
    public static int ofKeepWeeks(int keepWeeks) {
        return Math.min(keepWeeks * KEEP_WEEK, MAX_KEEP_BONUS);
    }
}
