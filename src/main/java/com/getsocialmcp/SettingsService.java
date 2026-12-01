package com.getsocialmcp;

import com.getsocialmcp.models.Settings;
import com.getsocialmcp.models.SettingsUpdateParams;

/** Your posting settings. */
public final class SettingsService {
  private final Transport t;

  SettingsService(Transport t) {
    this.t = t;
  }

  /** Your posting settings. */
  public Settings get() {
    return get(RequestOptions.NONE);
  }

  public Settings get(RequestOptions options) {
    return t.request(new Transport.Req("GET", "/settings"), Settings.class, options);
  }

  /** Change posting settings. Only what you set changes. */
  public Settings update(SettingsUpdateParams params) {
    return update(params, RequestOptions.NONE);
  }

  public Settings update(SettingsUpdateParams params, RequestOptions options) {
    return t.request(new Transport.Req("PATCH", "/settings").json(params.toMap()), Settings.class, options);
  }
}
