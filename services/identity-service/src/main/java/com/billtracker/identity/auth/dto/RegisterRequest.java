package com.billtracker.identity.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

  @NotBlank(message = "First name is required")
  @Size(max = 100, message = "First name cannot exceed 100 characters")
  String firstName,

  @NotBlank(message = "Last name is required")
  @Size(max = 100, message = "Last name cannot exceed 100 characters")
  String lastName,

  @NotBlank(message = "Email is required")
  @Email(message = "A valid email address is required")
  @Size(max = 255, message = "Email cannot exceed 255 characters")
  String email,

  @NotBlank(message = "Password is required")
  @Size(min = 12, max = 72, message = "Password must be between 12 and 72 characters")
  String password
) {}
