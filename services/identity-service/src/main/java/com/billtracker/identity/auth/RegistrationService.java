package com.billtracker.identity.auth;

import com.billtracker.identity.auth.dto.RegisterRequest;
import com.billtracker.identity.user.User;
import com.billtracker.identity.user.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class RegistrationService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  public RegistrationService(
    UserRepository userRepository,
    PasswordEncoder passwordEncoder
  ) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @Transactional
  public User register(RegisterRequest request) {
    String email = request.email().trim().toLowerCase(Locale.ROOT);

    if (userRepository.existsByEmail(email)) {
      throw new IllegalArgumentException("Email is already registered");
    }

    String passwordHash = passwordEncoder.encode(request.password());

    User user = new User(
      request.firstName().trim(),
      request.lastName().trim(),
      email,
      passwordHash
    );

    return userRepository.save(user);
  }
}
