package com.billtracker.identity.auth;

import com.billtracker.identity.auth.dto.AuthResponse;
import com.billtracker.identity.auth.dto.LoginRequest;
import com.billtracker.identity.user.User;
import com.billtracker.identity.user.UserRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthenticationService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;

  public AuthenticationService(
    UserRepository userRepository,
    PasswordEncoder passwordEncoder,
    JwtService jwtService
  ) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
  }

  @Transactional(readOnly = true)
  public AuthResponse login(LoginRequest request) {
    String email = request.email().trim().toLowerCase(Locale.ROOT);

    User user = userRepository.findByEmail(email)
      .filter(User::isEnabled)
      .filter(existingUser ->
        passwordEncoder.matches(
          request.password(),
          existingUser.getPasswordHash()
        )
      )
      .orElseThrow(() ->
        new BadCredentialsException("Invalid email or password")
      );

      String accessToken = jwtService.generateToken(
        user.getId(),
        user.getEmail()
      );

      return new AuthResponse(
        user.getId(),
        user.getFirstName(),
        user.getLastName(),
        user.getEmail(),
        accessToken,
        "Bearer"
      );
  }
}
