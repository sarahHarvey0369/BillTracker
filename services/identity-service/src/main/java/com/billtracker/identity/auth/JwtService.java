package com.billtracker.identity.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class JwtService {

  private final JwtEncoder jwtEncoder;
  private final long expirationMs;

  public JwtService(
    JwtEncoder jwtEncoder,
    @Value("${app.jwt.expiration-ms}") long expirationMs
  ) {
    this.jwtEncoder = jwtEncoder;
    this.expirationMs = expirationMs;
  }

  public String generateToken(UUID userId, String email) {
    Instant now = Instant.now();
    Instant expiresAt = now.plusMillis(expirationMs);

    JwtClaimsSet claims = JwtClaimsSet.builder()
      .issuer("billtracker-identity-service")
      .subject(userId.toString())
      .issuedAt(now)
      .expiresAt(expiresAt)
      .claim("email", email)
      .build();

    JwsHeader header = JwsHeader.with(MacAlgorithm.HS256)
      .type("JWT")
      .build();

    return jwtEncoder.encode(
      JwtEncoderParameters.from(header, claims)
    ).getTokenValue();
  }
}
