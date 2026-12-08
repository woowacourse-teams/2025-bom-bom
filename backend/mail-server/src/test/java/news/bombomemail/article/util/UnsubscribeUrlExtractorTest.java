package news.bombomemail.article.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.regex.PatternSyntaxException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UnsubscribeUrlExtractorTest {

    private UnsubscribeUrlExtractor extractor;

    @BeforeEach
    void setUp() {
        extractor = new UnsubscribeUrlExtractor();
        extractor.reload(List.of("unsubscribe"), List.of(
                "unsubscribe", "unsubscription", "수신\\s*거부", "구독\\s*취소", "구독\\s*해지"
        ));
    }

    @Test
    void 새_정규식이_잘못되면_기존_URL_패턴을_유지한다() {
        assertThatThrownBy(() -> extractor.reload(List.of("cancel"), List.of("[")))
                .isInstanceOf(PatternSyntaxException.class);

        String html = "<a href=\"https://example.com/unsubscribe\">manage</a>";
        assertThat(extractor.extract(html)).isEqualTo("https://example.com/unsubscribe");
    }

    @Test
    void URL에_여러_키워드중_하나가_있으면_추출한다() {
        extractor.reload(List.of("unsubscribe", "cancel", "optout"), List.of(
                "unsubscribe", "unsubscription", "수신\\s*거부", "구독\\s*취소", "구독\\s*해지"
        ));

        String html = "<a href=\"https://example.com/cancel?id=123\">Manage</a>";
        assertThat(extractor.extract(html))
                .isEqualTo("https://example.com/cancel?id=123");
    }

    @Test
    void URL에_unsubscribe가_있으면_추출한다() {
        String html = "<a href=\"https://example.com/unsubscribe?id=123\">Unsubscribe</a>";
        assertThat(extractor.extract(html))
                .isEqualTo("https://example.com/unsubscribe?id=123");
    }

    @Test
    void 앵커_텍스트가_Unsubscribe이면_추출한다() {
        // theSkimm, Korean FE Article
        String html = "<a href=\"https://link.example.com/oc/abc123\">Unsubscribe or Update Your Preferences</a>";
        assertThat(extractor.extract(html))
                .isEqualTo("https://link.example.com/oc/abc123");
    }

    @Test
    void span_내부에_Unsubscribe가_있으면_추출한다() {
        // Substack
        String html = "<a href=\"https://substack.com/redirect/2/eyJl...\"><span>Unsubscribe</span></a>";
        assertThat(extractor.extract(html))
                .isEqualTo("https://substack.com/redirect/2/eyJl...");
    }

    @Test
    void 앵커_텍스트가_수신거부이면_추출한다() {
        // NHN Cloud, Careet
        String html = "<a href=\"http://mkt.nhncloud.com/u/NDg4...\">수신거부</a>";
        assertThat(extractor.extract(html))
                .isEqualTo("http://mkt.nhncloud.com/u/NDg4...");
    }

    @Test
    void 대괄호로_감싼_수신거부도_추출한다() {
        // Careet
        String html = "<a href=\"https://event.stibee.com/v2/click/abc\">[수신거부]</a>";
        assertThat(extractor.extract(html))
                .isEqualTo("https://event.stibee.com/v2/click/abc");
    }

    @Test
    void 앵커_텍스트가_Unsubscription이면_추출한다() {
        // NHN Cloud
        String html = "<a href=\"http://mkt.nhncloud.com/u/NDg4...\">Unsubscription)</a>";
        assertThat(extractor.extract(html))
                .isEqualTo("http://mkt.nhncloud.com/u/NDg4...");
    }

    @Test
    void 앵커_텍스트가_구독취소이면_추출한다() {
        String html = "<a href=\"https://example.com/cancel\">구독 취소</a>";
        assertThat(extractor.extract(html))
                .isEqualTo("https://example.com/cancel");
    }

    @Test
    void 앵커_텍스트가_구독해지이면_추출한다() {
        String html = "<a href=\"https://example.com/cancel\">구독 해지</a>";
        assertThat(extractor.extract(html))
                .isEqualTo("https://example.com/cancel");
    }

    @Test
    void 앵커_직전_텍스트에_unsubscribe_키워드가_있으면_추출한다() {
        // beehiiv: "Update your email preferences or unsubscribe <a href="...">here</a>"
        String html = "<p>Update your email preferences or unsubscribe <a href=\"https://link.mail.beehiiv.com/v1/c/abc\">here</a></p>";
        assertThat(extractor.extract(html))
                .isEqualTo("https://link.mail.beehiiv.com/v1/c/abc");
    }

    @Test
    void AI_Breakfast_실제_HTML에서_unsubscribe_url을_추출한다() {
        String html = "<tbody><tr><td align=\"center\" valign=\"top\">"
                + "<p style=\"font-family:'Arial',Helvetica,sans-serif;color:#222222!important;\">"
                + " Update your email preferences or unsubscribe "
                + "<a class=\"link\" href=\"https://link.mail.beehiiv.com/v1/c/fake%2Ftoken%0Aabc%3D%3D%0A/00000000\" "
                + "style=\"text-decoration:underline;text-decoration-color:#222222!important;color:#222222!important;\">"
                + "here</a></p></td></tr></tbody>";
        assertThat(extractor.extract(html))
                .isEqualTo("https://link.mail.beehiiv.com/v1/c/fake%2Ftoken%0Aabc%3D%3D%0A/00000000");
    }

    @Test
    void beehiiv_HTML에서_unsubscribe와_앵커_사이에_줄바꿈과_들여쓰기가_있어도_추출한다() {
        String html = """
                <tbody><tr><td align="center" valign="top">
                <p style="font-family:'Arial',Helvetica,sans-serif;color:#222222!important;">
                 Update your email preferences
                or unsubscribe
                        <a class="link" href="https://link.mail.beehiiv.com/v1/c/fake-token"
                        style="text-decoration:underline;text-decoration-color:#222222!important;color:#222222!important;">
                        here</a>
                </p></td></tr></tbody>
                """;

        assertThat(extractor.extract(html))
                .isEqualTo("https://link.mail.beehiiv.com/v1/c/fake-token");
    }

    @Test
    void 앵커_직전_텍스트에_수신거부_키워드가_있으면_추출한다() {
        String html = "<p>수신거부 <a href=\"https://example.com/u/abc\">여기</a></p>";
        assertThat(extractor.extract(html))
                .isEqualTo("https://example.com/u/abc");
    }

    @Test
    void 앵커_직전에_unsubscribe가_있어도_단어_사이라면_추출하지_않는다() {
        String html = "<p>unsubscribe rates matter</p><a href=\"https://blog.example.com/tips\">read more</a>";
        assertThat(extractor.extract(html)).isNull();
    }

    @Test
    void 본문_링크에_unsubscribe가_포함되어도_오탐하지_않는다() {
        String html = "<a href=\"https://blog.example.com/email-tips\">Why unsubscribe rates matter for marketers</a>";
        assertThat(extractor.extract(html)).isNull();
    }

    @Test
    void 수신거부_URL이_없으면_null을_반환한다() {
        String html = "<a href=\"https://example.com/subscribe\">Subscribe</a>";
        assertThat(extractor.extract(html)).isNull();
    }

    @Test
    void null_입력이면_null을_반환한다() {
        assertThat(extractor.extract(null)).isNull();
    }
}
