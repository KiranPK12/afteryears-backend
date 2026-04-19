package com.lifedashboard.web.dto;

import com.lifedashboard.domain.user.User;

import java.time.Instant;

public record UserSyncResponse(String id, String email, boolean emailVerified, String displayName,
                               String nickname, String picture, String givenName, String familyName,
                               Instant lastSyncedAt, Instant createdAt, Instant updatedAt) {

  public static UserSyncResponse from(User user) {
    return new UserSyncResponse(user.getId(), user.getEmail(),
        Boolean.TRUE.equals(user.getEmailVerified()), user.getDisplayName(), user.getNickname(),
        user.getPicture(), user.getGivenName(), user.getFamilyName(), user.getLastSyncedAt(),
        user.getCreatedAt(), user.getUpdatedAt());
  }
}
