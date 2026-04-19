package com.lifedashboard.domain.user;

import jakarta.validation.constraints.NotBlank;

import java.time.Instant;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Application-specific user profile. {@link #id} is the Auth0 {@code sub} (opaque user id from
 * JWT).
 */
@Document(collection = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

  @Id
  @NotBlank
  private String id;

  private String email;

  private Boolean emailVerified;

  private String displayName;

  private String nickname;

  private String picture;

  private String givenName;

  private String familyName;

  /**
   * Last successful sync from Auth0 {@code /userinfo}.
   */
  private Instant lastSyncedAt;

  @CreatedDate
  private Instant createdAt;

  @LastModifiedDate
  private Instant updatedAt;

  public User(String id, String email, String displayName) {
    this.id = id;
    this.email = email;
    this.displayName = displayName;
  }
}
