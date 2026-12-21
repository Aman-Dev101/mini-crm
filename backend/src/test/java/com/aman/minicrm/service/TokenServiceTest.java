package com.aman.minicrm.service;

import com.aman.minicrm.entity.Role;
import com.aman.minicrm.entity.User;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TokenServiceTest {

    private static SecretKey newKey() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    private static JwtEncoder encoderFor(SecretKey key) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(key));
    }

    private static JwtDecoder decoderFor(SecretKey key) {
        return NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
    }

    private static TokenService serviceFor(SecretKey key, long expirationMinutes) {
        return new TokenService(encoderFor(key), expirationMinutes);
    }

    private static User salesRep() {
        User user = new User();
        user.setEmail("rep@crm.local");
        user.setRole(Role.SALES_REP);
        ReflectionTestUtils.setField(user, "id", 7L);
        return user;
    }

    @Test
    void issuedTokenCarriesTheUsersClaims() {
        SecretKey key = newKey();

        TokenService.IssuedToken issued = serviceFor(key, 30).issue(salesRep());
        Jwt jwt = decoderFor(key).decode(issued.value());

        assertThat(jwt.getSubject()).isEqualTo("7");
        assertThat(jwt.getClaimAsString("email")).isEqualTo("rep@crm.local");
        assertThat(jwt.getClaimAsString("role")).isEqualTo("SALES_REP");
        assertThat(jwt.getClaimAsString("iss")).isEqualTo("mini-crm");
        assertThat(Duration.between(jwt.getIssuedAt(), jwt.getExpiresAt())).isEqualTo(Duration.ofMinutes(30));
    }

    @Test
    void tokenSignedWithAnotherKeyIsRejected() {
        String token = serviceFor(newKey(), 30).issue(salesRep()).value();

        assertThatThrownBy(() -> decoderFor(newKey()).decode(token))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void expiredTokenIsRejected() {
        SecretKey key = newKey();
        Instant now = Instant.now();

        // Built by hand, because TokenService (correctly) never issues a token that is already expired.
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("mini-crm")
                .subject("7")
                .issuedAt(now.minus(Duration.ofMinutes(20)))
                .expiresAt(now.minus(Duration.ofMinutes(10)))
                .build();
        String token = encoderFor(key)
                .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();

        assertThatThrownBy(() -> decoderFor(key).decode(token))
                .isInstanceOf(JwtException.class)
                .hasMessageContaining("expired");
    }
}