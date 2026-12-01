package com.getsocialmcp.models;

/** Where a login link opens the dashboard. */
public final class LoginLinkCreateParams extends Params {
  private LoginLinkCreateParams() {}

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private final LoginLinkCreateParams p = new LoginLinkCreateParams();

    private Builder() {}

    /** {@code /app}, {@code /app?post={id}} or {@code /app/settings}. */
    public Builder path(String path) {
      p.values.put("path", path);
      return this;
    }

    public LoginLinkCreateParams build() {
      LoginLinkCreateParams out = new LoginLinkCreateParams();
      out.values.putAll(p.values);
      return out;
    }
  }
}
