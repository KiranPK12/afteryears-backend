package com.lifedashboard.web.controller;

import com.lifedashboard.service.UserService;
import com.lifedashboard.web.dto.UserSyncResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Users", description = "User profile and Auth0 sync")
@RequiredArgsConstructor
public class UserController {

  private static final String BEARER_JWT = "bearer-jwt";

  private final UserService userService;

  /**
   * Syncs the authenticated user from Auth0 into MongoDB. The UI must send the same Bearer
   * access token as for other
   * API calls (header {@code Authorization: Bearer <token>}); the token is forwarded server-side
   * to Auth0
   * {@code /userinfo}.
   */
  @PostMapping("/me/sync")
  @ResponseStatus(HttpStatus.OK)
  @Operation(summary = "Sync current user from Auth0",
      description = "Fetches Auth0 /userinfo using the request Bearer token and upserts the "
          + "`users` collection.",
      security = @SecurityRequirement(name = BEARER_JWT))
  public UserSyncResponse syncMe(@AuthenticationPrincipal Jwt jwt) {
    log.debug("POST /users/me/sync sub={}", jwt.getSubject());
    return userService.syncCurrentUserFromAuth0(jwt);
  }
}
