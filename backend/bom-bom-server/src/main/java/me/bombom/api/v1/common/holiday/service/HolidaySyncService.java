package me.bombom.api.v1.common.holiday.service;

import java.time.LocalDate;
import java.time.Year;
import java.util.LinkedHashMap;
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
     * 수동 등록한 날짜는 유지하고 API에서 등록한 날짜만 갱신하거나 삭제한다.
     * 같은 날짜에 공휴일이 겹치면(예: 어린이날, 부처님오신날) 이름을 합쳐 저장한다.
     */
    @Transactional
    public void sync(Year year) {
        Map<LocalDate, String> fetchedHolidays = holidayApiClient.getHolidays(year).stream()
                .collect(Collectors.toMap(
                        Holiday::getDate,
                        Holiday::getName,
                        (first, second) -> first + ", " + second,
                        LinkedHashMap::new
                ));
        Map<LocalDate, Holiday> savedHolidays = holidayRepository
                .findAllByDateBetween(year.atDay(1), year.atMonth(12).atEndOfMonth()).stream()
                .collect(Collectors.toMap(Holiday::getDate, Function.identity()));

        if (fetchedHolidays.isEmpty() && savedHolidays.values().stream().anyMatch(Holiday::isApiManaged)) {
            throw new IllegalStateException(year + "년 공휴일 API 조회 결과가 비어 기존 공휴일을 유지합니다.");
        }

        fetchedHolidays.forEach((date, name) -> {
            Holiday savedHoliday = savedHolidays.remove(date);
            if (savedHoliday == null) {
                holidayRepository.save(Holiday.builder()
                        .apiManaged(true)
                        .date(date)
                        .name(name)
                        .build());
                return;
            }
            if (savedHoliday.isApiManaged()) {
                savedHoliday.updateName(name);
            }
        });
        savedHolidays.values().stream()
                .filter(Holiday::isApiManaged)
                .forEach(holidayRepository::delete);
        log.info("{}년 공휴일 동기화 완료 - {}건", year, fetchedHolidays.size());
    }
}
