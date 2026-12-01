package com.getsocialmcp.errors;

import java.net.http.HttpHeaders;
import java.util.Map;

/** HTTP 415. The file type is not supported. */
public class UnsupportedMediaTypeException extends ApiException {
  private static final long serialVersionUID = 1L;

  public UnsupportedMediaTypeException(int status, String code, String message, Map<String, Object> details, HttpHeaders headers) {
    super(status, code, message, details, headers);
  }
}
