package com.getsocialmcp.errors;

import java.net.http.HttpHeaders;
import java.util.Map;

/** HTTP 429. A posting limit: the daily limit, or another post on that account too close in time. Never retried: it will not clear in seconds. */
public class RateLimitException extends ApiException {
  private static final long serialVersionUID = 1L;

  public RateLimitException(int status, String code, String message, Map<String, Object> details, HttpHeaders headers) {
    super(status, code, message, details, headers);
  }
}
