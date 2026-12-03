package me.bombom.api.v1.common.holiday.service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.bombom.api.v1.common.holiday.client.HolidayApiClient;
import me.bombom.api.v1.common.holiday.domain.Holiday;
import me.bombom.api.v1.common.holiday.repository.HolidayRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class HolidaySyncService {

    private final HolidayApiClient holidayApiClient;
    private final HolidayRepository holidayRepository;

    /**
     * 기준일부터 그달 말일까지 공휴일을 API 결과와 날짜 기준으로 맞춘다.
     * 같은 날짜에 공휴일이 겹치면 이름을 합쳐 저장한다.
     */
    @Transactional
    public void syncMonthFrom(LocalDate startDate) {
        YearMonth month = YearMonth.from(startDate);
        LocalDate endDate = month.atEndOfMonth();
        List<Holiday> holidays = holidayApiClient.getMonthlyHolidays(month);
        Map<LocalDate, String> fetchedHolidays = holidays.stream()
                .filter(holiday -> !holiday.getDate().isBefore(startDate))
                .collect(Collectors.toMap(
                        Holiday::getDate,
                        Holiday::getName,
                        (first, second) -> first + ", " + second,
                        LinkedHashMap::new
                ));
        Map<LocalDate, Holiday> savedHolidays = holidayRepository
                .findAllByDateBetween(startDate, endDate).stream()
                .collect(Collectors.toMap(Holiday::getDate, Function.identity()));

        if (fetchedHolidays.isEmpty() && !savedHolidays.isEmpty()) {
            throw new IllegalStateException(
                    "공휴일 API 조회 결과가 비어 기존 공휴일을 유지합니다. 조회 기간: " + startDate + " ~ " + endDate
            );
        }

        fetchedHolidays.forEach((date, name) -> {
            Holiday savedHoliday = savedHolidays.remove(date);
            if (savedHoliday == null) {
                holidayRepository.save(Holiday.builder()
                        .date(date)
                        .name(name)
                        .build());
                return;
            }
            savedHoliday.updateName(name);
        });
        holidayRepository.deleteAll(savedHolidays.values());
        log.info("{} ~ {} 공휴일 동기화 완료 - {}건", startDate, endDate, fetchedHolidays.size());
    }
}
