package com.lifedashboard.integration.auth0;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Subset of Auth0 <a href="https://auth0.com/docs/api/authentication#get-user-info">/userinfo</a>
 * fields we persist.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Auth0UserInfoPayload(@JsonProperty("sub") String sub,
                                   @JsonProperty("email") String email,
                                   @JsonProperty("email_verified") Boolean emailVerified,
                                   @JsonProperty("name") String name,
                                   @JsonProperty("nickname") String nickname,
                                   @JsonProperty("picture") String picture,
                                   @JsonProperty("given_name") String givenName,
                                   @JsonProperty("family_name") String familyName) {
}
