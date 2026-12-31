package com.billtracker.identity.auth;

import com.billtracker.identity.auth.dto.RegisterRequest;
import com.billtracker.identity.user.User;
import com.billtracker.identity.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegistrationServiceTests {

  @Mock
  private UserRepository userRepository;

  @Mock
  private PasswordEncoder passwordEncoder;

  private RegistrationService registrationService;

  @BeforeEach
  void setUp() {
    registrationService = new RegistrationService(
      userRepository,
      passwordEncoder
    );
  }

  @Test
  void registerShouldSaveUserWithNormalizedEmail() {
    RegisterRequest request = new RegisterRequest(
      " Test ",
      " User ",
      " TEST@EXAMPLE.COM ",
      "TestPassword123!"
    );

    when(userRepository.existsByEmail("test@example.com"))
      .thenReturn(false);

    when(passwordEncoder.encode("TestPassword123!"))
      .thenReturn("hashed-password");

    when(userRepository.save(any(User.class)))
      .thenAnswer(invocation -> invocation.getArgument(0));

    User result = registrationService.register(request);

    assertNotNull(result);
    assertEquals("Test", result.getFirstName());
    assertEquals("User", result.getLastName());
    assertEquals("test@example.com", result.getEmail());
    assertEquals("hashed-password", result.getPasswordHash());

    verify(userRepository).existsByEmail("test@example.com");
    verify(passwordEncoder).encode("TestPassword123!");
    verify(userRepository).save(any(User.class));
  }

  @Test
  void registerShouldRejectDuplicateEmail() {
    RegisterRequest request = new RegisterRequest(
      "Test",
      "User",
      "TEST@example.com",
      "TestPassword123!"
    );

    when(userRepository.existsByEmail("test@example.com"))
      .thenReturn(true);

    IllegalArgumentException exception = assertThrows(
      IllegalArgumentException.class,
      () -> registrationService.register(request)
    );

    assertEquals("Email is already registered", exception.getMessage());

    verify(userRepository, never()).save(any(User.class));
    verify(passwordEncoder, never()).encode(anyString());
  }
}
