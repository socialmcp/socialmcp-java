package com.getsocialmcp;

import java.util.Optional;

/** Alt text and file details for {@code media().upload()}. */
public final class UploadOptions {
  /** No alt text; name and type from the file. */
  public static final UploadOptions NONE = builder().build();

  private final String alt;
  private final String filename;
  private final String contentType;
  private final RequestOptions requestOptions;

  private UploadOptions(Builder b) {
    this.alt = b.alt;
    this.filename = b.filename;
    this.contentType = b.contentType;
    this.requestOptions = b.requestOptions;
  }

  public static Builder builder() {
    return new Builder();
  }

  /** Just alt text. */
  public static UploadOptions alt(String alt) {
    return builder().alt(alt).build();
  }

  public Optional<String> getAlt() {
    return Optional.ofNullable(alt);
  }

  public Optional<String> getFilename() {
    return Optional.ofNullable(filename);
  }

  public Optional<String> getContentType() {
    return Optional.ofNullable(contentType);
  }

  public RequestOptions getRequestOptions() {
    return requestOptions;
  }

  public static final class Builder {
    private String alt;
    private String filename;
    private String contentType;
    private RequestOptions requestOptions = RequestOptions.NONE;

    private Builder() {}

    /** What the image or video shows, for people who can't see it. */
    public Builder alt(String alt) {
      this.alt = alt;
      return this;
    }

    /** Defaults to the file's name. */
    public Builder filename(String filename) {
      this.filename = filename;
      return this;
    }

    /**
     * Defaults from the file name (jpg, png, webp, gif, mp4, m4v, mov). A {@code video/...} type means a video; a
     * generic one ({@code application/octet-stream}) still goes by the file name.
     */
    public Builder contentType(String contentType) {
      this.contentType = contentType;
      return this;
    }

    /**
     * Timeout and retries for each request of the upload. Without a timeout here, each video part (and the final
     * complete) gets 10 minutes, or the client's timeout if that's longer.
     */
    public Builder requestOptions(RequestOptions requestOptions) {
      this.requestOptions = requestOptions == null ? RequestOptions.NONE : requestOptions;
      return this;
    }

    public UploadOptions build() {
      return new UploadOptions(this);
    }
  }
}
