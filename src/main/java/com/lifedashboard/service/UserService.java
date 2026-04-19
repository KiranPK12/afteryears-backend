package com.lifedashboard.service;

import com.lifedashboard.domain.user.User;
import com.lifedashboard.error.Auth0IntegrationException;
import com.lifedashboard.error.BadRequestException;
import com.lifedashboard.integration.auth0.Auth0UserInfoClient;
import com.lifedashboard.integration.auth0.Auth0UserInfoPayload;
import com.lifedashboard.repository.UserRepository;
import com.lifedashboard.web.dto.UserSyncResponse;

import java.time.Instant;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

  private final UserRepository userRepository;
  private final Auth0UserInfoClient auth0UserInfoClient;

  /**
   * Idempotent profile row keyed by Auth0 {@code sub} (minimal fields from JWT).
   */
  public User ensureUser(String auth0Subject, Optional<String> email,
      Optional<String> displayName) {
    log.debug("ensureUser sub={}", auth0Subject);
    return userRepository.findById(auth0Subject).orElseGet(() -> {
      User user = new User(auth0Subject, email.orElse(null), displayName.orElse(null));
      User saved = userRepository.save(user);
      log.info("Created user row sub={}", auth0Subject);
      return saved;
    });
  }

  /**
   * Calls Auth0 {@code /userinfo} with the caller's access token, verifies {@code sub}, upserts
   * Mongo {@code users}.
   */
  public UserSyncResponse syncCurrentUserFromAuth0(Jwt jwt) {
    String expectedSub = jwt.getSubject();
    log.info("syncCurrentUserFromAuth0 start sub={}", expectedSub);
    String token = jwt.getTokenValue();
    if (token == null || token.isBlank()) {
      log.warn(
          "JWT principal has no raw token value (sub={}); Resource Server may not expose "
              + "tokenValue for this token type",
          expectedSub);
      throw new BadRequestException(
          "Access token is not available on the JWT principal; ensure the request uses a Bearer "
              + "access token.");
    }
    Auth0UserInfoPayload info = auth0UserInfoClient.fetchProfile(token);
    if (info.sub() == null || !info.sub().equals(expectedSub)) {
      log.error("Userinfo sub mismatch: jwt.sub={} userinfo.sub={}", expectedSub, info.sub());
      throw new Auth0IntegrationException(
          "Auth0 userinfo subject does not match the authenticated JWT subject");
    }

    Instant now = Instant.now();
    User user = userRepository.findById(expectedSub).orElseGet(() -> {
      User u = new User();
      u.setId(expectedSub);
      return u;
    });

    user.setEmail(info.email());
    user.setEmailVerified(info.emailVerified());
    user.setNickname(info.nickname());
    user.setPicture(info.picture());
    user.setGivenName(info.givenName());
    user.setFamilyName(info.familyName());
    user.setDisplayName(resolveDisplayName(info));
    user.setLastSyncedAt(now);

    User saved = userRepository.save(user);
    log.info("syncCurrentUserFromAuth0 done sub={} email={}", saved.getId(), saved.getEmail());
    return UserSyncResponse.from(saved);
  }

  private static String resolveDisplayName(Auth0UserInfoPayload info) {
    if (info.name() != null && !info.name().isBlank()) {
      return info.name();
    }
    if (info.nickname() != null && !info.nickname().isBlank()) {
      return info.nickname();
    }
    return info.email();
  }
}
