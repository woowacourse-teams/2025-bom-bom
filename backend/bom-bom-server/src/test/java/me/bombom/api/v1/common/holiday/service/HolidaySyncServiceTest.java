package me.bombom.api.v1.common.holiday.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import me.bombom.api.v1.common.holiday.domain.Holiday;
import me.bombom.api.v1.common.holiday.repository.HolidayRepository;
import me.bombom.support.holiday.FakeHolidayApiClient;
import me.bombom.support.integration.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

@IntegrationTest
class HolidaySyncServiceTest {

    private static final LocalDate MONTH_START = LocalDate.of(2030, 3, 1);
    private static final YearMonth MARCH = YearMonth.from(MONTH_START);

    @Autowired
    private HolidaySyncService holidaySyncService;

    @Autowired
    private HolidayRepository holidayRepository;

    @Autowired
    private FakeHolidayApiClient fakeHolidayApiClient;

    @Test
    void API에서_조회한_공휴일을_저장한다() {
        // given
        fakeHolidayApiClient.respond(MARCH, List.of(
                holiday(LocalDate.of(2030, 3, 1), "삼일절"),
                holiday(LocalDate.of(2030, 3, 4), "대체공휴일(삼일절)")
        ));

        // when
        holidaySyncService.syncMonthFrom(MONTH_START);

        // then
        assertThat(holidayRepository.findAll())
                .extracting(Holiday::getDate, Holiday::getName)
                .containsExactlyInAnyOrder(
                        tuple(LocalDate.of(2030, 3, 1), "삼일절"),
                        tuple(LocalDate.of(2030, 3, 4), "대체공휴일(삼일절)")
                );
    }

    @Test
    void 이미_저장된_날짜는_이름을_갱신한다() {
        // given
        fakeHolidayApiClient.respond(MARCH, List.of(holiday(LocalDate.of(2030, 3, 4), "삼일절 대체공휴일")));
        holidaySyncService.syncMonthFrom(MONTH_START);
        fakeHolidayApiClient.respond(MARCH, List.of(holiday(LocalDate.of(2030, 3, 4), "대체공휴일(삼일절)")));

        // when
        holidaySyncService.syncMonthFrom(MONTH_START);

        // then
        assertThat(holidayRepository.findAll())
                .extracting(Holiday::getDate, Holiday::getName)
                .containsExactly(tuple(LocalDate.of(2030, 3, 4), "대체공휴일(삼일절)"));
    }

    @Test
    @Sql("/db/migration/V33.3.2__seed_2026_holidays.sql")
    void API에_맞춰_2026년_seed의_이름과_날짜를_갱신하고_다른_달은_보존한다() {
        LocalDate oldElectionDate = LocalDate.of(2026, 6, 3);
        LocalDate newElectionDate = oldElectionDate.plusDays(1);
        LocalDate memorialDay = LocalDate.of(2026, 6, 6);
        Long memorialDayId = holidayRepository.findAllByDateBetween(memorialDay, memorialDay).getFirst().getId();
        fakeHolidayApiClient.respond(YearMonth.from(oldElectionDate), List.of(
                holiday(newElectionDate, "선거일"),
                holiday(memorialDay, "공식 현충일 명칭")
        ));

        holidaySyncService.syncMonthFrom(oldElectionDate);

        assertThat(holidayRepository.findAllByDateBetween(oldElectionDate, LocalDate.of(2026, 6, 30)))
                .extracting(Holiday::getDate, Holiday::getName)
                .containsExactlyInAnyOrder(tuple(newElectionDate, "선거일"), tuple(memorialDay, "공식 현충일 명칭"));
        assertThat(holidayRepository.findAllByDateBetween(memorialDay, memorialDay).getFirst().getId())
                .isEqualTo(memorialDayId);
        assertThat(holidayRepository.existsByDate(LocalDate.of(2026, 5, 5))).isTrue();
        assertThat(holidayRepository.existsByDate(LocalDate.of(2026, 7, 17))).isTrue();
    }

    @Test
    @Sql("/db/migration/V33.3.2__seed_2026_holidays.sql")
    void 오늘부터_반영하고_이번_달의_지난_날짜는_수정하거나_삭제하지_않는다() {
        LocalDate today = LocalDate.of(2026, 2, 18);
        fakeHolidayApiClient.respond(YearMonth.from(today), List.of(
                holiday(today.minusDays(2), "과거 공휴일의 다른 이름"),
                holiday(today, "설날 마지막 연휴")
        ));

        holidaySyncService.syncMonthFrom(today);

        assertThat(holidayRepository.findAllByDateBetween(today.withDayOfMonth(1), today))
                .extracting(Holiday::getDate, Holiday::getName)
                .containsExactlyInAnyOrder(
                        tuple(today.minusDays(2), "설날 연휴"),
                        tuple(today.minusDays(1), "설날"),
                        tuple(today, "설날 마지막 연휴")
                );
    }

    @Test
    void 같은_날짜의_공휴일은_이름을_합쳐_저장한다() {
        // given
        fakeHolidayApiClient.respond(MARCH, List.of(
                holiday(LocalDate.of(2030, 3, 5), "어린이날"),
                holiday(LocalDate.of(2030, 3, 5), "부처님오신날")
        ));

        // when
        holidaySyncService.syncMonthFrom(MONTH_START);

        // then
        assertThat(holidayRepository.findAll())
                .extracting(Holiday::getDate, Holiday::getName)
                .containsExactly(tuple(LocalDate.of(2030, 3, 5), "어린이날, 부처님오신날"));
    }

    @Test
    void 일정이_변경되면_이전_날짜를_새_날짜로_교체한다() {
        LocalDate oldDate = MONTH_START.plusDays(1);
        LocalDate newDate = MONTH_START.plusDays(2);
        fakeHolidayApiClient.respond(MARCH, List.of(holiday(oldDate, "임시공휴일")));
        holidaySyncService.syncMonthFrom(MONTH_START);

        fakeHolidayApiClient.respond(MARCH, List.of(holiday(newDate, "임시공휴일")));
        holidaySyncService.syncMonthFrom(MONTH_START);

        assertThat(holidayRepository.findAll())
                .extracting(Holiday::getDate, Holiday::getName)
                .containsExactly(tuple(newDate, "임시공휴일"));
    }

    @Test
    @Sql("/db/migration/V33.3.2__seed_2026_holidays.sql")
    void 빈_응답이면_기존_seed를_그대로_보존한다() {
        LocalDate today = LocalDate.of(2026, 1, 1);
        List<Holiday> original = holidayRepository.findAll();
        fakeHolidayApiClient.respond(YearMonth.from(today), List.of());

        assertThatThrownBy(() -> holidaySyncService.syncMonthFrom(today))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("조회 결과가 비어");
        assertThat(holidayRepository.findAll())
                .extracting(Holiday::getId)
                .containsExactlyInAnyOrderElementsOf(original.stream().map(Holiday::getId).toList());
    }

    @Test
    void 다음_해_1월_동기화는_다른_달의_공휴일을_건드리지_않는다() {
        YearMonth nextJanuary = YearMonth.of(2031, 1);
        LocalDate december = nextJanuary.minusMonths(1).atDay(25);
        LocalDate february = nextJanuary.plusMonths(1).atDay(1);
        holidayRepository.saveAll(List.of(holiday(december, "성탄절"), holiday(february, "설날")));
        fakeHolidayApiClient.respond(nextJanuary, List.of(holiday(nextJanuary.atDay(1), "신정")));

        holidaySyncService.syncMonthFrom(nextJanuary.atDay(1));

        assertThat(holidayRepository.findAll()).extracting(Holiday::getDate)
                .containsExactlyInAnyOrder(december, nextJanuary.atDay(1), february);
    }

    private Holiday holiday(LocalDate date, String name) {
        return Holiday.builder()
                .date(date)
                .name(name)
                .build();
    }
}
