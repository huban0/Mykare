package com.mykare.appointments.auth;

import com.mykare.appointments.auth.AuthDtos.AuthResponse;
import com.mykare.appointments.auth.AuthDtos.LoginRequest;
import com.mykare.appointments.auth.AuthDtos.RegisterRequest;
import com.mykare.appointments.exception.ConflictException;
import com.mykare.appointments.exception.UnauthorizedException;
import com.mykare.appointments.user.AppUser;
import com.mykare.appointments.user.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
  private final UserRepository users;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;

  public AuthService(UserRepository users, PasswordEncoder passwordEncoder, JwtService jwtService) {
    this.users = users;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
  }

  @Transactional
  public AuthResponse register(RegisterRequest request) {
    String email = request.email().trim().toLowerCase();
    if (users.existsByEmail(email)) {
      throw new ConflictException("Email is already registered");
    }
    AppUser user = new AppUser();
    user.setName(request.name().trim());
    user.setEmail(email);
    user.setPasswordHash(passwordEncoder.encode(request.password()));
    users.save(user);
    return response(user);
  }

  public AuthResponse login(LoginRequest request) {
    AppUser user = users.findByEmail(request.email().trim().toLowerCase())
        .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));
    if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
      throw new UnauthorizedException("Invalid email or password");
    }
    return response(user);
  }

  private AuthResponse response(AppUser user) {
    return new AuthResponse(jwtService.issue(user), user.getId(), user.getName(), user.getEmail(), user.getRole().name());
  }
}
