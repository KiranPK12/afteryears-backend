package com.lifedashboard.integration.auth0;

import com.lifedashboard.error.Auth0IntegrationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Slf4j
@Component
public class Auth0UserInfoClient {

  private static final int MAX_ERROR_BODY_LOG = 2048;

  private final RestClient restClient;
  private final String userInfoUri;

  public Auth0UserInfoClient(
      @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}") String issuerUri) {
    this.restClient = RestClient.create();
    this.userInfoUri = userInfoEndpoint(issuerUri);
    log.info("Auth0 userinfo endpoint resolved to {}", userInfoUri);
  }

  static String userInfoEndpoint(String issuerUri) {
    if (issuerUri == null || issuerUri.isBlank()) {
      throw new IllegalStateException(
          "spring.security.oauth2.resourceserver.jwt.issuer-uri must be set");
    }
    String base =
        issuerUri.endsWith("/") ? issuerUri.substring(0, issuerUri.length() - 1) : issuerUri;
    return base + "/userinfo";
  }

  public Auth0UserInfoPayload fetchProfile(String accessToken) {
    if (accessToken == null || accessToken.isBlank()) {
      throw new Auth0IntegrationException("Missing access token for Auth0 userinfo");
    }
    log.debug("Calling Auth0 userinfo (token length={})", accessToken.length());
    try {
      Auth0UserInfoPayload body =
          restClient.get().uri(userInfoUri).headers(h -> h.setBearerAuth(accessToken)).retrieve()
              .body(Auth0UserInfoPayload.class);
      if (body == null) {
        throw new Auth0IntegrationException("Auth0 userinfo returned an empty body");
      }
      log.debug("Auth0 userinfo OK for sub={}", body.sub());
      return body;
    } catch (RestClientResponseException ex) {
      String snippet = truncate(ex.getResponseBodyAsString(), MAX_ERROR_BODY_LOG);
      log.error("Auth0 userinfo HTTP {} from {} — body (truncated): {}", ex.getStatusCode().value(),
          userInfoUri, snippet, ex);
      throw new Auth0IntegrationException(
          "Auth0 userinfo failed with HTTP " + ex.getStatusCode().value() + (snippet.isBlank() ?
              "" :
              ": " + snippet), ex);
    } catch (Auth0IntegrationException ex) {
      throw ex;
    } catch (Exception ex) {
      log.error("Auth0 userinfo request failed for URI {}", userInfoUri, ex);
      throw new Auth0IntegrationException("Auth0 userinfo request failed: " + ex.getMessage(), ex);
    }
  }

  private static String truncate(String s, int max) {
    if (s == null) {
      return "";
    }
    return s.length() <= max ? s : s.substring(0, max) + "…";
  }
}
