package com.ttadak.auth.external;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.sun.net.httpserver.HttpServer;
import com.ttadak.auth.implement.SocialIdentity;
import com.ttadak.member.domain.SocialProvider;
import com.ttadak.shared.Covers;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GoogleIdTokenClientTest {

    private static final String CLIENT_ID = "ttadak-client-id";
    private static final String ISSUER = "https://accounts.google.com";

    private final RSAKey googleKey = rsaKey("google-key");
    private final AtomicInteger jwksRequests = new AtomicInteger();
    private HttpServer googleServer;
    private GoogleIdTokenClient client;

    @BeforeEach
    void startGoogleServer() throws IOException {
        byte[] jwks = new JWKSet(googleKey.toPublicJWK()).toString().getBytes(StandardCharsets.UTF_8);
        googleServer = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        googleServer.createContext("/oauth2/v3/certs", exchange -> {
            jwksRequests.incrementAndGet();
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, jwks.length);
            try (OutputStream body = exchange.getResponseBody()) {
                body.write(jwks);
            }
        });
        googleServer.start();

        String jwkSetUri = "http://localhost:" + googleServer.getAddress().getPort() + "/oauth2/v3/certs";
        client = new GoogleIdTokenClient(
            new GoogleProperties(CLIENT_ID, List.of(ISSUER, "accounts.google.com"), jwkSetUri)
        );
    }

    @AfterEach
    void stopGoogleServer() {
        googleServer.stop(0);
    }

    @Covers("41:AC-1")
    @Test
    void 확인되는_ID_토큰이면_Google_계정의_식별자와_이메일을_준다() {
        String idToken = sign(googleKey, claims().build());

        SocialIdentity identity = client.verify(idToken);

        assertThat(identity)
            .isEqualTo(new SocialIdentity(SocialProvider.GOOGLE, "google-subject-1", "ttadak@gmail.com"));
    }

    @Covers("41:AC-1")
    @Test
    void 발급자가_https_없이_적힌_ID_토큰도_확인된다() {
        String idToken = sign(googleKey, claims().issuer("accounts.google.com").build());

        SocialIdentity identity = client.verify(idToken);

        assertThat(identity.subject()).isEqualTo("google-subject-1");
    }

    @Covers("41:AC-4")
    @Test
    void Google의_키로_서명하지_않은_ID_토큰은_거절된다() {
        String idToken = sign(rsaKey("google-key"), claims().build());

        assertRejected(idToken);
    }

    @Covers("41:AC-4")
    @Test
    void 발급자가_Google이_아닌_ID_토큰은_거절된다() {
        String idToken = sign(googleKey, claims().issuer("https://evil.example.com").build());

        assertRejected(idToken);
    }

    @Covers("41:AC-4")
    @Test
    void 다른_앱에_발급된_ID_토큰은_거절된다() {
        String idToken = sign(googleKey, claims().audience("other-app-client-id").build());

        assertRejected(idToken);
    }

    @Covers("41:AC-4")
    @Test
    void 만료된_ID_토큰은_거절된다() {
        Instant issuedAt = Instant.now().minus(Duration.ofHours(2));
        String idToken = sign(
            googleKey,
            claims().issueTime(Date.from(issuedAt))
                .expirationTime(Date.from(issuedAt.plus(Duration.ofHours(1))))
                .build()
        );

        assertRejected(idToken);
    }

    @Covers("138:AC-6")
    @Test
    void 발급된_지_5분이_넘은_ID_토큰은_만료_전이어도_거절된다() {
        Instant issuedAt = Instant.now().minus(Duration.ofMinutes(6));
        String idToken = sign(
            googleKey,
            claims().issueTime(Date.from(issuedAt))
                .expirationTime(Date.from(issuedAt.plus(Duration.ofHours(1))))
                .build()
        );

        assertRejected(idToken);
    }

    @Covers("41:AC-4")
    @Test
    void 모르는_키로_서명한_ID_토큰이_여러_번_와도_거절되고_Google의_공개_키를_매번_다시_받지_않는다() {
        for (int i = 0; i < 5; i++) {
            assertRejected(sign(rsaKey("unknown-key-" + i), claims().build()));
        }

        assertThat(jwksRequests.get()).isLessThanOrEqualTo(2);
    }

    private void assertRejected(String idToken) {
        assertThatThrownBy(() -> client.verify(idToken))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.AUTH_INVALID_SOCIAL_TOKEN);
    }

    private JWTClaimsSet.Builder claims() {
        Instant now = Instant.now();

        return new JWTClaimsSet.Builder()
            .issuer(ISSUER)
            .audience(CLIENT_ID)
            .subject("google-subject-1")
            .claim("email", "ttadak@gmail.com")
            .issueTime(Date.from(now))
            .expirationTime(Date.from(now.plus(Duration.ofHours(1))));
    }

    private static String sign(RSAKey key, JWTClaimsSet claims) {
        try {
            JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.RS256).keyID(key.getKeyID()).build();
            SignedJWT jwt = new SignedJWT(header, claims);
            jwt.sign(new RSASSASigner(key));
            return jwt.serialize();
        } catch (JOSEException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static RSAKey rsaKey(String keyId) {
        try {
            return new RSAKeyGenerator(2048).keyID(keyId).generate();
        } catch (JOSEException ex) {
            throw new IllegalStateException(ex);
        }
    }

}
