package com.getsocialmcp.errors;

import java.net.http.HttpHeaders;
import java.util.Map;

/** HTTP 409. The request conflicts with the current state (e.g. the account is not connected). */
public class ConflictException extends ApiException {
  private static final long serialVersionUID = 1L;

  public ConflictException(int status, String code, String message, Map<String, Object> details, HttpHeaders headers) {
    super(status, code, message, details, headers);
  }
}
