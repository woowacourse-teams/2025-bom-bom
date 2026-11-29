package me.bombom.api.v1.common.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

class ClientIpResolverTest {

    private static final String REMOTE_ADDRESS = "10.0.0.5";

    @Test
    void ALB로_바로_들어오면_X_Forwarded_For의_마지막_값을_쓴다() {
        MockHttpServletRequest request = request("6.6.6.6, 203.0.113.9");

        assertThat(ClientIpResolver.resolve(request)).isEqualTo("203.0.113.9");
    }

    @Test
    void CloudFront를_거치면_끝에서_두_번째_값을_쓴다() {
        MockHttpServletRequest request = request("6.6.6.6, 203.0.113.9, 130.176.1.1");
        request.addHeader("X-Origin-Verify", "secret");

        assertThat(ClientIpResolver.resolve(request)).isEqualTo("203.0.113.9");
    }

    @Test
    void IPv6_문자_형식도_받는다() {
        MockHttpServletRequest request = request("2001:db8::1");

        assertThat(ClientIpResolver.resolve(request)).isEqualTo("2001:db8::1");
    }

    @Test
    void IP_형식이_아니면_접속한_주소를_쓴다() {
        assertThat(ClientIpResolver.resolve(request("1.1.1.1, evil.example.com"))).isEqualTo(REMOTE_ADDRESS);
        assertThat(ClientIpResolver.resolve(request("1.1.1.1, <script>"))).isEqualTo(REMOTE_ADDRESS);
        assertThat(ClientIpResolver.resolve(request("1.1.1.1, abcdef"))).isEqualTo(REMOTE_ADDRESS);
        assertThat(ClientIpResolver.resolve(request("1.1.1.1, " + "1".repeat(46) + "."))).isEqualTo(REMOTE_ADDRESS);
        assertThat(ClientIpResolver.resolve(request("1.1.1.1, "))).isEqualTo(REMOTE_ADDRESS);
    }

    @Test
    void X_Forwarded_For가_없으면_접속한_주소를_쓴다() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr(REMOTE_ADDRESS);

        assertThat(ClientIpResolver.resolve(request)).isEqualTo(REMOTE_ADDRESS);
    }

    private MockHttpServletRequest request(String forwardedFor) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr(REMOTE_ADDRESS);
        request.addHeader("X-Forwarded-For", forwardedFor);
        return request;
    }
}
