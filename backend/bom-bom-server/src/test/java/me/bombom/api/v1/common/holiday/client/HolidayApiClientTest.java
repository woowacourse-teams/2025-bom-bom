package me.bombom.api.v1.common.holiday.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import me.bombom.api.v1.common.holiday.domain.Holiday;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestClient;

class HolidayApiClientTest {

    private HttpServer server;
    private HolidayApiClient holidayApiClient;

    @BeforeEach
    void setUp() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.start();
        holidayApiClient = new HolidayApiClient(RestClient.builder(), new ObjectMapper());
        ReflectionTestUtils.setField(holidayApiClient, "url",
                "http://localhost:" + server.getAddress().getPort() + "/getRestDeInfo");
        ReflectionTestUtils.setField(holidayApiClient, "serviceKey", "service-key");
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    @Test
    void 여러_건_응답에서_쉬는_날만_조회한다() {
        // given
        respond("""
                {"response":{"header":{"resultCode":"00","resultMsg":"NORMAL SERVICE."},
                "body":{"items":{"item":[
                  {"dateKind":"01","dateName":"삼일절","isHoliday":"Y","locdate":20260301,"seq":1},
                  {"dateKind":"01","dateName":"대체공휴일(삼일절)","isHoliday":"Y","locdate":20260302,"seq":1},
                  {"dateKind":"01","dateName":"식목일","isHoliday":"N","locdate":20260305,"seq":1}
                ]},"numOfRows":100,"pageNo":1,"totalCount":3}}}
                """);

        // when
        List<Holiday> holidays = holidayApiClient.getMonthlyHolidays(YearMonth.of(2026, 3));

        // then
        assertThat(holidays)
                .extracting(Holiday::getDate, Holiday::getName)
                .containsExactly(
                        tuple(LocalDate.of(2026, 3, 1), "삼일절"),
                        tuple(LocalDate.of(2026, 3, 2), "대체공휴일(삼일절)")
                );
    }

    @Test
    void 한_건이면_item이_객체로_와도_조회한다() {
        // given
        respond("""
                {"response":{"header":{"resultCode":"00","resultMsg":"NORMAL SERVICE."},
                "body":{"items":{"item":
                  {"dateKind":"01","dateName":"제헌절","isHoliday":"Y","locdate":20260717,"seq":1}
                },"numOfRows":100,"pageNo":1,"totalCount":1}}}
                """);

        // when
        List<Holiday> holidays = holidayApiClient.getMonthlyHolidays(YearMonth.of(2026, 7));

        // then
        assertThat(holidays)
                .extracting(Holiday::getDate, Holiday::getName)
                .containsExactly(tuple(LocalDate.of(2026, 7, 17), "제헌절"));
    }

    @Test
    void 결과가_없으면_빈_목록을_반환한다() {
        // given
        respond("""
                {"response":{"header":{"resultCode":"00","resultMsg":"NORMAL SERVICE."},
                "body":{"items":"","numOfRows":100,"pageNo":1,"totalCount":0}}}
                """);

        // when
        List<Holiday> holidays = holidayApiClient.getMonthlyHolidays(YearMonth.of(2027, 1));

        // then
        assertThat(holidays).isEmpty();
    }

    @Test
    void resultCode가_00이_아니면_예외가_발생한다() {
        // given
        respond("""
                {"response":{"header":{"resultCode":"30","resultMsg":"SERVICE_KEY_IS_NOT_REGISTERED_ERROR"}}}
                """);

        // when & then
        assertThatThrownBy(() -> holidayApiClient.getMonthlyHolidays(YearMonth.of(2026, 1)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("등록되지 않은 인증키 (API 코드 30)");
    }

    @Test
    void 만료된_인증키는_원문_없이_오류_코드와_사유를_전달한다() {
        respond("""
                {"response":{"header":{"resultCode":"31","resultMsg":"sensitive response detail"}}}
                """);

        assertThatThrownBy(() -> holidayApiClient.getMonthlyHolidays(YearMonth.of(2027, 1)))
                .isInstanceOf(HolidayApiException.class)
                .hasMessage("인증키 사용 기간 만료 (API 코드 31)");
    }

    @Test
    void 데이터가_누락된_응답은_정상적인_빈_목록으로_처리하지_않는다() {
        respond("""
                {"response":{"header":{"resultCode":"00"},"body":{"totalCount":1,"items":""}}}
                """);

        assertThatThrownBy(() -> holidayApiClient.getMonthlyHolidays(YearMonth.of(2026, 1)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("건수");
    }

    @Test
    void 조회할_연도와_두_자리_월을_전달한다() {
        List<String> queries = new CopyOnWriteArrayList<>();
        server.createContext("/getRestDeInfo", exchange -> {
            queries.add(exchange.getRequestURI().getQuery());
            sendResponse(exchange, """
                    {"response":{"header":{"resultCode":"00"},"body":{"totalCount":0,"items":""}}}
                    """);
        });

        assertThat(holidayApiClient.getMonthlyHolidays(YearMonth.of(2026, 9))).isEmpty();
        assertThat(queries).containsExactly(
                "serviceKey=service-key&solYear=2026&solMonth=09&pageNo=1&numOfRows=100&_type=json"
        );
    }

    @Test
    void 조회한_월을_벗어난_날짜가_있으면_응답을_거부한다() {
        respond("""
                {"response":{"header":{"resultCode":"00"},"body":{"totalCount":1,"items":{"item":
                  {"dateName":"성탄절","isHoliday":"Y","locdate":20261225}
                }}}}
                """);

        assertThatThrownBy(() -> holidayApiClient.getMonthlyHolidays(YearMonth.of(2026, 11)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("조회 월을 벗어난");
    }

    private void respond(String body) {
        server.createContext("/getRestDeInfo", exchange -> sendResponse(exchange, body));
    }

    private void sendResponse(HttpExchange exchange, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json;charset=UTF-8");
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}
