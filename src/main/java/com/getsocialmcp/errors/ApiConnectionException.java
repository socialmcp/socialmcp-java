package com.getsocialmcp.errors;

/** The request never got an answer (network down, DNS, connection reset...). */
public class ApiConnectionException extends SocialMCPException {
  private static final long serialVersionUID = 1L;

  public ApiConnectionException(String message, Throwable cause) {
    super(message, cause);
  }
}
