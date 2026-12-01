package com.getsocialmcp.models;

import java.time.Instant;

/** A single-use link that opens the dashboard. */
public final class Link extends ApiObject {
  private String url;
  private String expiresAt;

  private Link() {}

  public String getUrl() {
    return url;
  }

  public Instant getExpiresAt() {
    return instant(expiresAt);
  }

  @Override
  public String toString() {
    return "Link{url=" + url + ", expiresAt=" + expiresAt + "}";
  }
}
