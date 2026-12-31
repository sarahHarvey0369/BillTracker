package com.billtracker.identity.auth;

import com.billtracker.identity.auth.dto.AuthResponse;
import com.billtracker.identity.auth.dto.LoginRequest;
import com.billtracker.identity.user.User;
import com.billtracker.identity.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTests {

  @Mock
  private UserRepository userRepository;

  @Mock
  private PasswordEncoder passwordEncoder;

  @Mock
  private JwtService jwtService;

  private AuthenticationService authenticationService;

  @BeforeEach
  void setUp() {
    authenticationService = new AuthenticationService(
      userRepository,
      passwordEncoder,
      jwtService
    );
  }

  @Test
  void loginShouldReturnAuthResponseForValidCredentials() {
    UUID userId = UUID.randomUUID();

    User user = new User(
      "Test",
      "User",
      "test@example.com",
      "hashed-password"
    );

    ReflectionTestUtils.setField(user, "id", userId);

    LoginRequest request = new LoginRequest(
      " TEST@EXAMPLE.COM ",
      "TestPassword123!"
    );

    when(userRepository.findByEmail("test@example.com"))
      .thenReturn(Optional.of(user));

    when(passwordEncoder.matches(
      "TestPassword123!",
      "hashed-password"
    )).thenReturn(true);

    when(jwtService.generateToken(userId, "test@example.com"))
      .thenReturn("test-access-token");

    AuthResponse result = authenticationService.login(request);

    assertNotNull(result);
    assertEquals(userId, result.id());
    assertEquals("Test", result.firstName());
    assertEquals("User", result.lastName());
    assertEquals("test@example.com", result.email());
    assertEquals("test-access-token", result.accessToken());
    assertEquals("Bearer", result.tokenType());

    verify(userRepository).findByEmail("test@example.com");
    verify(passwordEncoder).matches(
      "TestPassword123!",
      "hashed-password"
    );
    verify(jwtService).generateToken(userId, "test@example.com");
  }

  @Test
  void loginShouldRejectIncorrectPassword() {
    User user = new User(
      "Test",
      "User",
      "test@example.com",
      "hashed-password"
    );

    when(userRepository.findByEmail("test@example.com"))
      .thenReturn(Optional.of(user));

    when(passwordEncoder.matches(
      "WrongPassword123!",
      "hashed-password"
    )).thenReturn(false);

    LoginRequest request = new LoginRequest(
      "test@example.com",
      "WrongPassword123!"
    );

    assertThrows(
      BadCredentialsException.class,
      () -> authenticationService.login(request)
    );

    verify(jwtService, never()).generateToken(any(), anyString());
  }

  @Test
  void loginShouldRejectUnknownEmail() {
    when(userRepository.findByEmail("unknown@example.com"))
      .thenReturn(Optional.empty());

    LoginRequest request = new LoginRequest(
      "unknown@example.com",
      "TestPassword123!"
    );

    assertThrows(
      BadCredentialsException.class,
      () -> authenticationService.login(request)
    );

    verify(passwordEncoder, never()).matches(anyString(), anyString());
    verify(jwtService, never()).generateToken(any(), anyString());
  }

  @Test
  void loginShouldRejectDisabledAccount() {
    User user = new User(
      "Test",
      "User",
      "test@example.com",
      "hashed-password"
    );

    ReflectionTestUtils.setField(user, "enabled", false);

    when(userRepository.findByEmail("test@example.com"))
      .thenReturn(Optional.of(user));

    LoginRequest request = new LoginRequest(
      "test@example.com",
      "TestPassword123!"
    );

    assertThrows(
      BadCredentialsException.class,
      () -> authenticationService.login(request)
    );

    verify(passwordEncoder, never()).matches(anyString(), anyString());
    verify(jwtService, never()).generateToken(any(), anyString());
  }
}
