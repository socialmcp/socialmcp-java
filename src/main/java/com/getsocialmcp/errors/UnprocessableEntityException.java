package com.getsocialmcp.errors;

import java.net.http.HttpHeaders;
import java.util.Map;

/** HTTP 422. The request is invalid (e.g. too long for a network). */
public class UnprocessableEntityException extends ApiException {
  private static final long serialVersionUID = 1L;

  public UnprocessableEntityException(int status, String code, String message, Map<String, Object> details, HttpHeaders headers) {
    super(status, code, message, details, headers);
  }
}
