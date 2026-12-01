package com.getsocialmcp.errors;

import java.net.http.HttpHeaders;
import java.util.Collections;
import java.util.Map;

/**
 * The API answered with an error. Branch on {@link #getCode()}: it is stable (for example {@code too_long} or
 * {@code account_not_connected}).
 */
public class ApiException extends SocialMCPException {
  private static final long serialVersionUID = 1L;

  private final int status;
  private final String code;
  private final transient Map<String, Object> details;
  private final transient HttpHeaders headers;

  public ApiException(int status, String code, String message, Map<String, Object> details, HttpHeaders headers) {
    super(message);
    this.status = status;
    this.code = code;
    this.details = details == null ? Collections.emptyMap() : Collections.unmodifiableMap(details);
    this.headers = headers;
  }

  /** The HTTP status, e.g. 422. */
  public int getStatus() {
    return status;
  }

  /** The stable error code, e.g. {@code too_long}. {@code unknown} when the body was not the usual JSON. */
  public String getCode() {
    return code;
  }

  /** Extra facts about the error (e.g. {@code network} and {@code length} for {@code too_long}). Empty when none. */
  public Map<String, Object> getDetails() {
    return details;
  }

  /** The raw response headers. */
  public HttpHeaders getHeaders() {
    return headers;
  }
}
