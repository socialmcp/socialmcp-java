package com.getsocialmcp;

import com.getsocialmcp.models.Link;
import com.getsocialmcp.models.LoginLinkCreateParams;

/** Links that open the dashboard already signed in. */
public final class LoginLinkService {
  private final Transport t;

  LoginLinkService(Transport t) {
    this.t = t;
  }

  /** A single-use link (10 minutes) that opens the dashboard already signed in. */
  public Link create() {
    return create(LoginLinkCreateParams.builder().build(), RequestOptions.NONE);
  }

  /** A single-use link (10 minutes) that opens the dashboard at {@code path}, already signed in. */
  public Link create(LoginLinkCreateParams params) {
    return create(params, RequestOptions.NONE);
  }

  public Link create(LoginLinkCreateParams params, RequestOptions options) {
    return t.request(new Transport.Req("POST", "/login-links").json(params.toMap()), Link.class, options);
  }
}
