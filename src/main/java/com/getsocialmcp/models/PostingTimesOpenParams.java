package com.getsocialmcp.models;

import java.time.Instant;
import java.time.OffsetDateTime;

/** A range to find open posting slots in (up to about two months). */
public final class PostingTimesOpenParams extends Params {
  private PostingTimesOpenParams() {}

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private final PostingTimesOpenParams p = new PostingTimesOpenParams();

    private Builder() {}

    public Builder from(Instant from) {
      p.values.put("from", iso(from));
      return this;
    }

    public Builder from(OffsetDateTime from) {
      p.values.put("from", iso(from));
      return this;
    }

    public Builder from(String iso8601) {
      p.values.put("from", iso8601);
      return this;
    }

    public Builder to(Instant to) {
      p.values.put("to", iso(to));
      return this;
    }

    public Builder to(OffsetDateTime to) {
      p.values.put("to", iso(to));
      return this;
    }

    public Builder to(String iso8601) {
      p.values.put("to", iso8601);
      return this;
    }

    public PostingTimesOpenParams build() {
      if (!p.values.containsKey("from") || !p.values.containsKey("to"))
        throw new IllegalStateException("Open posting slots need from(...) and to(...).");
      PostingTimesOpenParams out = new PostingTimesOpenParams();
      out.values.putAll(p.values);
      return out;
    }
  }
}
