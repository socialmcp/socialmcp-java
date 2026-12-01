package com.getsocialmcp.models;

import java.util.Objects;

/** An image or video from a public https link (Dropbox and Google Drive share links work too). */
public final class MediaCreateParams extends Params {
  private MediaCreateParams() {}

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private final MediaCreateParams p = new MediaCreateParams();

    private Builder() {}

    public Builder url(String url) {
      p.values.put("url", url);
      return this;
    }

    /** What the image or video shows, for people who can't see it. */
    public Builder alt(String alt) {
      p.values.put("alt", alt);
      return this;
    }

    public MediaCreateParams build() {
      Objects.requireNonNull(p.values.get("url"), "url");
      MediaCreateParams out = new MediaCreateParams();
      out.values.putAll(p.values);
      return out;
    }
  }
}
