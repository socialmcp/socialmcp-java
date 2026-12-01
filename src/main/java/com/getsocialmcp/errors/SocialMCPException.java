package com.getsocialmcp.errors;

/** Every exception this library throws. Unchecked, like the rest of the family. */
public class SocialMCPException extends RuntimeException {
  private static final long serialVersionUID = 1L;

  public SocialMCPException(String message) {
    super(message);
  }

  public SocialMCPException(String message, Throwable cause) {
    super(message, cause);
  }
}
