package com.lifedashboard.error;

public class Auth0IntegrationException extends RuntimeException {

  public Auth0IntegrationException(String message) {
    super(message);
  }

  public Auth0IntegrationException(String message, Throwable cause) {
    super(message, cause);
  }
}
