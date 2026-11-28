package me.bombom.api.v1.common.util;

import jakarta.servlet.http.HttpServletRequest;
import java.util.regex.Pattern;
import org.springframework.util.StringUtils;

/**
 * 요청한 클라이언트 IP를 구한다.
 * X-Forwarded-For의 맨 앞 값은 클라이언트가 마음대로 넣을 수 있어 믿지 않고, 우리 프록시가 붙인 값만 쓴다.
 * - ALB로 바로 들어온 요청(dev): ALB가 끝에 붙인 마지막 값이 접속한 IP다.
 * - CloudFront → ALB로 들어온 요청(운영 api.bombom.news): CloudFront가 사용자 IP를 붙이고 ALB가 CloudFront IP를 붙인다.
 *   CloudFront 원본 설정이 X-Origin-Verify 헤더를 붙이므로, 이 헤더가 있으면 끝에서 두 번째 값을 쓴다.
 * 고른 값이 IPv4/IPv6 문자 형식이 아니면 접속한 주소(remoteAddr)를 쓴다. 문자 형식만 보고 DNS는 조회하지 않는다.
 */
public final class ClientIpResolver {

    private static final String FORWARDED_FOR_HEADER = "X-Forwarded-For";
    private static final String CLOUDFRONT_ORIGIN_HEADER = "X-Origin-Verify";
    private static final Pattern IP_LITERAL = Pattern.compile("^[0-9a-fA-F:.]{1,45}$");

    private ClientIpResolver() {
    }

    public static String resolve(HttpServletRequest request) {
        String forwardedFor = request.getHeader(FORWARDED_FOR_HEADER);
        if (!StringUtils.hasText(forwardedFor)) {
            return request.getRemoteAddr();
        }
        String[] addresses = forwardedFor.split(",");
        int proxyHops = request.getHeader(CLOUDFRONT_ORIGIN_HEADER) == null ? 1 : 2;
        int index = Math.max(addresses.length - proxyHops, 0);
        String address = addresses[index].strip();
        if (isIpLiteral(address)) {
            return address;
        }
        return request.getRemoteAddr();
    }

    private static boolean isIpLiteral(String address) {
        return IP_LITERAL.matcher(address).matches() && (address.contains(".") || address.contains(":"));
    }
}
