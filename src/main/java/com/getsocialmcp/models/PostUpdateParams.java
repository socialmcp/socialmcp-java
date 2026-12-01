package com.getsocialmcp.models;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Changes to a post that hasn't gone out. Only what you set changes. */
public final class PostUpdateParams extends Params {
  private PostUpdateParams() {}

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private final PostUpdateParams p = new PostUpdateParams();
    private final Map<String, Object> overrides = new LinkedHashMap<>();
    private final Map<String, Object> tiktok = new LinkedHashMap<>();

    private Builder() {}

    public Builder text(String text) {
      p.values.put("text", text);
      return this;
    }

    public Builder parts(List<Part> parts) {
      p.values.put("parts", copy(parts));
      return this;
    }

    public Builder parts(Part... parts) {
      return parts(Arrays.asList(parts));
    }

    public Builder scheduledAt(Instant at) {
      p.values.put("scheduledAt", iso(at));
      return this;
    }

    public Builder scheduledAt(OffsetDateTime at) {
      p.values.put("scheduledAt", iso(at));
      return this;
    }

    public Builder scheduledAt(ZonedDateTime at) {
      p.values.put("scheduledAt", iso(at));
      return this;
    }

    public Builder scheduledAt(String iso8601) {
      p.values.put("scheduledAt", iso8601);
      return this;
    }

    /** Move it to the next posting slot open on all its accounts. */
    public Builder postingTimeNext() {
      p.values.put("postingTime", "next");
      return this;
    }

    /** Move it to this open posting slot. */
    public Builder postingTime(Instant slot) {
      p.values.put("postingTime", iso(slot));
      return this;
    }

    /** {@code "next"}, or an open posting slot as an ISO 8601 string. */
    public Builder postingTime(String nextOrIso8601) {
      p.values.put("postingTime", nextOrIso8601);
      return this;
    }

    public Builder override(Network network, List<Part> parts) {
      overrides.put(network.value(), copy(parts));
      return this;
    }

    public Builder override(Network network, Part... parts) {
      return override(network, Arrays.asList(parts));
    }

    public Builder override(Network network, String text) {
      return override(network, Part.of(text));
    }

    public Builder tiktok(String accountId, TikTokOptions options) {
      tiktok.put(accountId, options);
      return this;
    }

    public PostUpdateParams build() {
      PostUpdateParams out = new PostUpdateParams();
      out.values.putAll(p.values);
      if (!overrides.isEmpty()) out.values.put("overrides", new LinkedHashMap<>(overrides));
      if (!tiktok.isEmpty()) out.values.put("tiktok", new LinkedHashMap<>(tiktok));
      return out;
    }
  }
}
