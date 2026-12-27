package me.bombom.api.v1.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorDetail {

    INVALID_RECAP_PERIOD(HttpStatus.BAD_REQUEST, "INVALID_RECAP_PERIOD", "리캡 조회 기간을 확인해 주세요."),
    RECAP_NOT_AVAILABLE(HttpStatus.NOT_FOUND, "RECAP_NOT_AVAILABLE", "조회할 수 있는 리캡이 없어요."),
    RECAP_TEMPORARILY_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "RECAP_TEMPORARILY_UNAVAILABLE", "잠시 후 다시 시도해 주세요."),

    /*
     * M : 모두 사용
     */
    INVALID_INPUT_VALUE(HttpStatus.BAD_REQUEST, "M001", "잘못된 입력값입니다."),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "M002", "허용되지 않는 접근입니다."),
    ENTITY_NOT_FOUND(HttpStatus.NOT_FOUND, "M003", "존재하지 않는 데이터입니다."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "M004", "서버에서 오류가 발생했습니다."),
    INVALID_TYPE_VALUE(HttpStatus.BAD_REQUEST, "M005", "잘못된 타입입니다."),
    INVALID_JSON_FORMAT(HttpStatus.BAD_REQUEST, "M006", "Json 형식과 맞지 않습니다."),
    HANDLE_ACCESS_DENIED(HttpStatus.FORBIDDEN, "M007", "권한이 없습니다."),
    INVALID_REQUEST_PARAMETER_VALIDATION(HttpStatus.BAD_REQUEST, "M008", "요청 파라미터 유효성이 맞지 않습니다."),
    DUPLICATED_DATA(HttpStatus.BAD_REQUEST, "M009", "이미 존재하는 데이터입니다."),
    BLANK_NOT_ALLOWED(HttpStatus.BAD_REQUEST, "M010", "공백은 허용하지 않습니다"),
    INVALID_REQUEST_BODY_VALIDATION(HttpStatus.BAD_REQUEST, "M011", "요청 바디 유효성이 맞지 않습니다."),
    PRECONDITION_FAILED(HttpStatus.BAD_REQUEST, "M012", "사전 조건을 만족하지 않습니다."),
    MISSING_REQUESTER_IDENTIFIER(HttpStatus.BAD_REQUEST, "M013", "회원 또는 게스트 식별값이 필요합니다."),
    MULTIPART_SIZE_EXCEEDED(HttpStatus.PAYLOAD_TOO_LARGE, "M014", "업로드 가능한 파일 크기를 초과했습니다."),
    IMAGE_UPLOAD_RATE_LIMIT_EXCEEDED(HttpStatus.TOO_MANY_REQUESTS, "M015", "이미지 업로드 횟수 제한을 초과했습니다. 잠시 후 다시 시도해주세요."),
    LITERACY_QUIZ_START_RATE_LIMIT_EXCEEDED(HttpStatus.TOO_MANY_REQUESTS, "M016", "문해력 평가 시작 횟수 제한을 초과했습니다. 잠시 후 다시 시도해주세요."),
    INVALID_INQUIRY_IMAGE(HttpStatus.BAD_REQUEST, "M017", "유효하지 않은 이미지입니다. 이미지를 다시 업로드해주세요."),

    /*
     * J : 인증
     */
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "J001", "로그인이 필요합니다."),
    INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "J002", "유효하지 않은 인증 정보입니다. 다시 로그인 해주세요."),
    EXPIRED_TOKEN(HttpStatus.UNAUTHORIZED, "J003", "유효하지 않은 인증 정보입니다. 다시 로그인 해주세요."),
    MISSING_OAUTH_DATA(HttpStatus.UNAUTHORIZED, "J004", "회원가입에 필요한 인증 정보가 없습니다. 다시 로그인 해주세요."),
    DUPLICATE_NICKNAME(HttpStatus.BAD_REQUEST, "J005", "이미 사용 중인 닉네임입니다."),
    UNSUPPORTED_OAUTH2_PROVIDER(HttpStatus.BAD_REQUEST, "J006", "지원하지 않는 소셜 로그인 입니다."),
    DUPLICATE_EMAIL(HttpStatus.BAD_REQUEST, "J007", "이미 사용 중인 이메일입니다."),
    WITHDRAWN_MEMBER(HttpStatus.BAD_REQUEST, "J008", "이미 탈퇴한 회원입니다."),
    INVALID_NICKNAME_FORMAT(HttpStatus.BAD_REQUEST, "J009", "잘못된 닉네임 형식입니다."),
    INVALID_EMAIL_FORMAT(HttpStatus.BAD_REQUEST, "J009", "잘못된 이메일 형식입니다."),

    /*
     * L : 문해력 평가
     */
    LITERACY_QUIZ_ALREADY_SUBMITTED(HttpStatus.CONFLICT, "L001", "이미 제출한 도전입니다."),
    LITERACY_QUIZ_NICKNAME_NOT_ALLOWED(HttpStatus.CONFLICT, "L002", "제출을 마친 첫 도전만 랭킹에 등록할 수 있습니다."),
    INVALID_LITERACY_QUIZ_NICKNAME(HttpStatus.BAD_REQUEST, "L003", "사용할 수 없는 닉네임입니다."),

    /*
     * G : 인가
     */
    FORBIDDEN_RESOURCE(HttpStatus.FORBIDDEN, "A001", "접근 권한이 없는 리소스입니다."),
    ;

    private final HttpStatus status;
    private final String code;
    private final String message;
}
