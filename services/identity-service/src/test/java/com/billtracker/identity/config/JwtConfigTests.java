package com.billtracker.identity.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class JwtConfigTests {

  private JwtConfig jwtConfig;
  private SecretKey secretKey;
  private JwtEncoder jwtEncoder;
  private JwtDecoder jwtDecoder;

  @BeforeEach
  void setUp() {
    jwtConfig = new JwtConfig();

    secretKey = new SecretKeySpec(
      new byte[32],
      "HmacSHA256"
    );

    jwtEncoder = new NimbusJwtEncoder(
      new ImmutableSecret<>(secretKey.getEncoded())
    );

    jwtDecoder = jwtConfig.jwtDecoder(secretKey);
  }

  @Test
  void decoderShouldAcceptValidToken() {
    Instant now = Instant.now();

    String token = createToken(
      jwtEncoder,
      "billtracker-identity-service",
      now,
      now.plusSeconds(900)
    );

    Jwt decodedToken = jwtDecoder.decode(token);

    assertEquals("billtracker-identity-service",
      decodedToken.getClaimAsString("iss"));
    assertEquals("test-user-id", decodedToken.getSubject());
  }

  @Test
  void decoderShouldRejectInvalidSignature() {
    Instant now = Instant.now();

    SecretKey differentKey = new SecretKeySpec(
      new byte[32],
      "HmacSHA256"
    );

    byte[] differentKeyBytes = differentKey.getEncoded();
    differentKeyBytes[0] = 1;

    SecretKey modifiedKey = new SecretKeySpec(
      differentKeyBytes,
      "HmacSHA256"
    );

    JwtEncoder differentEncoder = new NimbusJwtEncoder(
      new ImmutableSecret<>(modifiedKey.getEncoded())
    );

    String token = createToken(
      differentEncoder,
      "billtracker-identity-service",
      now,
      now.plusSeconds(900)
    );

    assertThrows(
      JwtException.class,
      () -> jwtDecoder.decode(token)
    );
  }

  @Test
  void decoderShouldRejectIncorrectIssuer() {
    Instant now = Instant.now();

    String token = createToken(
      jwtEncoder,
      "another-service",
      now,
      now.plusSeconds(900)
    );

    assertThrows(
      JwtException.class,
      () -> jwtDecoder.decode(token)
    );
  }

  @Test
  void decoderShouldRejectExpiredToken() {
    Instant now = Instant.now();

    String token = createToken(
      jwtEncoder,
      "billtracker-identity-service",
      now.minusSeconds(1200),
      now.minusSeconds(300)
    );

    assertThrows(
      JwtException.class,
      () -> jwtDecoder.decode(token)
    );
  }

  private String createToken(
    JwtEncoder encoder,
    String issuer,
    Instant issuedAt,
    Instant expiresAt
  ) {
    JwtClaimsSet claims = JwtClaimsSet.builder()
      .issuer(issuer)
      .subject("test-user-id")
      .issuedAt(issuedAt)
      .expiresAt(expiresAt)
      .build();

    JwsHeader header = JwsHeader
      .with(MacAlgorithm.HS256)
      .type("JWT")
      .build();

    return encoder.encode(
      JwtEncoderParameters.from(header, claims)
    ).getTokenValue();
  }
}
