package com.getsocialmcp;

import java.time.Duration;
import java.util.Optional;

/**
 * Per-call overrides of the client's timeout and retries.
 *
 * <pre>{@code
 * client.posts().list(params, RequestOptions.builder().timeout(Duration.ofSeconds(5)).maxRetries(0).build());
 * }</pre>
 */
public final class RequestOptions {
  /** No overrides: use the client's settings. */
  public static final RequestOptions NONE = new RequestOptions(null, null);

  private final Duration timeout;
  private final Integer maxRetries;

  private RequestOptions(Duration timeout, Integer maxRetries) {
    this.timeout = timeout;
    this.maxRetries = maxRetries;
  }

  /** These options with another timeout. */
  RequestOptions withTimeout(Duration timeout) {
    return new RequestOptions(timeout, maxRetries);
  }

  public static Builder builder() {
    return new Builder();
  }

  public Optional<Duration> getTimeout() {
    return Optional.ofNullable(timeout);
  }

  public Optional<Integer> getMaxRetries() {
    return Optional.ofNullable(maxRetries);
  }

  public static final class Builder {
    private Duration timeout;
    private Integer maxRetries;

    private Builder() {}

    /** How long one attempt may take. */
    public Builder timeout(Duration timeout) {
      this.timeout = timeout;
      return this;
    }

    /** Retries after a network error, timeout or 5xx. 0 turns retries off. */
    public Builder maxRetries(int maxRetries) {
      if (maxRetries < 0) throw new IllegalArgumentException("maxRetries must be 0 or more");
      this.maxRetries = maxRetries;
      return this;
    }

    public RequestOptions build() {
      return new RequestOptions(timeout, maxRetries);
    }
  }
}
