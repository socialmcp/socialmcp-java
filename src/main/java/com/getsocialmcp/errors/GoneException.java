package com.getsocialmcp.errors;

import java.net.http.HttpHeaders;
import java.util.Map;

/** HTTP 410. The thing is gone (e.g. an image removed after its post went out): upload it again. */
public class GoneException extends ApiException {
  private static final long serialVersionUID = 1L;

  public GoneException(int status, String code, String message, Map<String, Object> details, HttpHeaders headers) {
    super(status, code, message, details, headers);
  }
}
