package com.ttadak.e2e;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.member.domain.Consent;
import com.ttadak.member.domain.Member;
import com.ttadak.member.domain.SocialAccount;
import com.ttadak.member.domain.SocialProvider;
import com.ttadak.member.domain.TermsType;
import com.ttadak.member.infrastructure.ConsentRepository;
import com.ttadak.member.infrastructure.MemberRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.E2ETest;
import com.ttadak.shared.FakeSocialAuthClient;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

@E2ETest
@ExtendWith(OutputCaptureExtension.class)
class SignUpScenarioTest {

    private final RestClient client;
    private final MemberRepository memberRepository;
    private final ConsentRepository consentRepository;
    private final JdbcTemplate jdbcTemplate;

    SignUpScenarioTest(
        @LocalServerPort int port,
        MemberRepository memberRepository,
        ConsentRepository consentRepository,
        JdbcTemplate jdbcTemplate
    ) {
        this.client = RestClient.create("http://localhost:" + port);
        this.memberRepository = memberRepository;
        this.consentRepository = consentRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Covers({"41:AC-1", "41:AC-12"})
    @Test
    void 처음_온_사람이_가입하면_회원과_로그인_계정과_약관_동의가_저장되고_토큰을_받는다() {
        JsonNode response = signUp(FakeSocialAuthClient.idToken("google-subject-1"), "따닥이");

        assertThat(response.path("data").path("accessToken").asString()).isNotBlank();
        assertThat(response.path("data").path("refreshToken").asString()).isNotBlank();
        Member member = memberRepository.findAll().getFirst();
        assertThat(member.getNickname().value()).isEqualTo("따닥이");
        assertThat(member.getEmail()).isEqualTo(FakeSocialAuthClient.emailOf("google-subject-1"));
        assertThat(member.getSocialAccount()).isEqualTo(new SocialAccount(SocialProvider.GOOGLE, "google-subject-1"));
        assertThat(consentRepository.findAll()).extracting(Consent::getTermsType)
            .containsExactlyInAnyOrderElementsOf(EnumSet.allOf(TermsType.class));
        assertThat(consentRepository.findAll())
            .allSatisfy(
                consent -> assertThat(consent.getTermsVersion())
                    .isEqualTo(consent.getTermsType().currentVersion())
            );
    }

    @Covers("41:AC-3")
    @Test
    void 가입으로_받은_리프레시_토큰의_원문은_DB에_없다() {
        JsonNode response = signUp(FakeSocialAuthClient.idToken("google-subject-1"), "따닥이");
        String refreshToken = response.path("data").path("refreshToken").asString();

        List<Map<String, Object>> rows = jdbcTemplate.queryForList("SELECT * FROM refresh_token");

        assertThat(rows).singleElement()
            .satisfies(
                row -> assertThat(row.values()).noneMatch(value -> String.valueOf(value).contains(refreshToken))
            );
    }

    @Covers("41:AC-11")
    @Test
    void 가입하면_ID_토큰과_액세스_토큰과_리프레시_토큰이_로그에_남지_않는다(CapturedOutput output) {
        String idToken = FakeSocialAuthClient.idToken("google-subject-1");

        JsonNode response = signUp(idToken, "따닥이");

        assertThat(output.getAll())
            .contains("[MemberManager] 가입")
            .doesNotContain(idToken)
            .doesNotContain(response.path("data").path("accessToken").asString())
            .doesNotContain(response.path("data").path("refreshToken").asString());
    }

    @Covers("74:AC-1")
    @Test
    void 가입한_회원이_받은_액세스_토큰으로_닉네임을_바꾸면_응답과_저장된_닉네임이_바뀐다() {
        JsonNode signUp = signUp(FakeSocialAuthClient.idToken("google-subject-1"), "따닥이");
        String accessToken = signUp.path("data").path("accessToken").asString();

        JsonNode response = client.patch()
            .uri("/api/members/me/nickname")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
            .contentType(MediaType.APPLICATION_JSON)
            .body("""
                {
                  "nickname": "새따닥이"
                }
                """)
            .retrieve()
            .body(JsonNode.class);

        assertThat(response.path("data").path("nickname").asString()).isEqualTo("새따닥이");
        Member member = memberRepository.findAll().getFirst();
        assertThat(member.getNickname().value()).isEqualTo("새따닥이");
    }

    private JsonNode signUp(String idToken, String nickname) {
        return client.post()
            .uri("/api/members")
            .contentType(MediaType.APPLICATION_JSON)
            .body("""
                {
                  "provider": "GOOGLE",
                  "idToken": "%s",
                  "nickname": "%s",
                  "consents": ["AGE_14_OR_OVER", "TERMS_OF_SERVICE", "PRIVACY_COLLECTION"]
                }
                """.formatted(idToken, nickname))
            .retrieve()
            .body(JsonNode.class);
    }

}
