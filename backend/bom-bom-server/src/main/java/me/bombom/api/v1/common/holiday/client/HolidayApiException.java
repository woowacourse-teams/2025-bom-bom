package me.bombom.api.v1.common.holiday.client;

public class HolidayApiException extends IllegalStateException {

    public HolidayApiException(String code) {
        super(describe(code));
    }

    private static String describe(String code) {
        String reason = switch (code) {
            case "30" -> "등록되지 않은 인증키";
            case "31" -> "인증키 사용 기간 만료";
            case "22" -> "일일 호출 한도 초과";
            default -> "공휴일 API 오류";
        };
        return code.matches("[0-9]{2}") ? reason + " (API 코드 " + code + ")" : reason;
    }
}
