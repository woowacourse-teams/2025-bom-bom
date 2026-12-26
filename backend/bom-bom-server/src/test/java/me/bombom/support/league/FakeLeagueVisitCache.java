package me.bombom.support.league;

import me.bombom.api.v1.league.interceptor.LeagueVisitCache;
import me.bombom.support.testdouble.ResettableTestDouble;

/**
 * 실제와 똑같이 동작하고, 테스트마다 접속 기억을 비워 같은 날짜와 회원을 쓰는 다른 테스트의 영향을 받지 않게 한다.
 */
public class FakeLeagueVisitCache extends LeagueVisitCache implements ResettableTestDouble {

    @Override
    public void reset() {
        clear();
    }
}
