package com.getsocialmcp.models;

/** A video upload to start. Most people use {@code media().upload()}, which does the whole flow. */
public final class UploadCreateParams extends Params {
  private UploadCreateParams() {}

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private final UploadCreateParams p = new UploadCreateParams();

    private Builder() {}

    /** The file size in bytes. */
    public Builder size(long size) {
      p.values.put("size", size);
      return this;
    }

    /** What the video shows, for people who can't see it. */
    public Builder alt(String alt) {
      p.values.put("alt", alt);
      return this;
    }

    public UploadCreateParams build() {
      if (!p.values.containsKey("size")) throw new IllegalStateException("An upload needs size(...).");
      UploadCreateParams out = new UploadCreateParams();
      out.values.putAll(p.values);
      return out;
    }
  }
}
