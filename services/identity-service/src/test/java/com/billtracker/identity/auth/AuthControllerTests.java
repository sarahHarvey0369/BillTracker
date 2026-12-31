
package com.billtracker.identity.auth;

import com.billtracker.identity.auth.dto.AuthResponse;
import com.billtracker.identity.auth.dto.LoginRequest;
import com.billtracker.identity.auth.dto.RegisterRequest;
import com.billtracker.identity.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTests {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private RegistrationService registrationService;

  @MockitoBean
  private AuthenticationService authenticationService;

  @Test
  void registerShouldReturnCreatedForValidRequest() throws Exception {
    UUID userId = UUID.randomUUID();

    User user = new User(
      "Test",
      "User",
      "test@example.com",
      "hashed-password"
    );

    ReflectionTestUtils.setField(user, "id", userId);

    when(registrationService.register(any(RegisterRequest.class)))
      .thenReturn(user);

    mockMvc.perform(post("/api/auth/register")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
          {
            "firstName": "Test",
            "lastName": "User",
            "email": "test@example.com",
            "password": "TestPassword123!"
          }
          """))
      .andExpect(status().isCreated())
      .andExpect(jsonPath("$.id").value(userId.toString()))
      .andExpect(jsonPath("$.firstName").value("Test"))
      .andExpect(jsonPath("$.lastName").value("User"))
      .andExpect(jsonPath("$.email").value("test@example.com"))
      .andExpect(jsonPath("$.accessToken").doesNotExist())
      .andExpect(jsonPath("$.tokenType").doesNotExist());

    verify(registrationService).register(any(RegisterRequest.class));
  }

  @Test
  void registerShouldReturnBadRequestForInvalidRequest() throws Exception {
    mockMvc.perform(post("/api/auth/register")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
          {
            "firstName": "",
            "lastName": "User",
            "email": "invalid-email",
            "password": "short"
          }
          """))
      .andExpect(status().isBadRequest())
      .andExpect(jsonPath("$.error").exists());

    verifyNoInteractions(registrationService);
  }

  @Test
  void registerShouldReturnConflictForDuplicateEmail() throws Exception {
    when(registrationService.register(any(RegisterRequest.class)))
      .thenThrow(new IllegalArgumentException(
        "Email is already registered"
      ));

    mockMvc.perform(post("/api/auth/register")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
          {
            "firstName": "Test",
            "lastName": "User",
            "email": "test@example.com",
            "password": "TestPassword123!"
          }
          """))
      .andExpect(status().isConflict())
      .andExpect(jsonPath("$.error")
        .value("Email is already registered"));
  }

  @Test
  void loginShouldReturnOkForValidCredentials() throws Exception {
    UUID userId = UUID.randomUUID();

    AuthResponse response = new AuthResponse(
      userId,
      "Test",
      "User",
      "test@example.com",
      "test-access-token",
      "Bearer"
    );

    when(authenticationService.login(any(LoginRequest.class)))
      .thenReturn(response);

    mockMvc.perform(post("/api/auth/login")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
          {
            "email": "test@example.com",
            "password": "TestPassword123!"
          }
          """))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.id").value(userId.toString()))
      .andExpect(jsonPath("$.email").value("test@example.com"))
      .andExpect(jsonPath("$.accessToken")
        .value("test-access-token"))
      .andExpect(jsonPath("$.tokenType").value("Bearer"));

    verify(authenticationService).login(any(LoginRequest.class));
  }

  @Test
  void loginShouldReturnUnauthorizedForInvalidCredentials() throws Exception {
    when(authenticationService.login(any(LoginRequest.class)))
      .thenThrow(new BadCredentialsException(
        "Invalid email or password"
      ));

    mockMvc.perform(post("/api/auth/login")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
          {
            "email": "test@example.com",
            "password": "WrongPassword123!"
          }
          """))
      .andExpect(status().isUnauthorized())
      .andExpect(jsonPath("$.error")
        .value("Invalid email or password"));
  }

  @Test
  void loginShouldReturnBadRequestForInvalidRequest() throws Exception {
    mockMvc.perform(post("/api/auth/login")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
          {
            "email": "invalid-email",
            "password": ""
          }
          """))
      .andExpect(status().isBadRequest())
      .andExpect(jsonPath("$.error").exists());

    verifyNoInteractions(authenticationService);
  }
}
