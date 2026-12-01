package com.getsocialmcp.errors;

import java.net.http.HttpHeaders;
import java.util.Map;

/** HTTP 5xx. Something went wrong at SocialMCP. Retried automatically before you see it. */
public class InternalServerException extends ApiException {
  private static final long serialVersionUID = 1L;

  public InternalServerException(int status, String code, String message, Map<String, Object> details, HttpHeaders headers) {
    super(status, code, message, details, headers);
  }
}
