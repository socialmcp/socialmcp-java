package com.getsocialmcp.models;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What to post, where and when.
 *
 * <pre>{@code
 * PostCreateParams.builder()
 *     .text("Shipped dark mode today")
 *     .networks(Network.X, Network.LINKEDIN)
 *     .scheduledAt(Instant.parse("2026-12-24T09:00:00Z"))
 *     .build();
 * }</pre>
 */
public final class PostCreateParams extends Params {
  private PostCreateParams() {}

  public static Builder builder() {
    return new Builder();
  }

  /** The idempotency key you set, or null (one is generated for you). */
  public String getIdempotencyKey() {
    return (String) values.get("idempotencyKey");
  }

  public static final class Builder {
    private final PostCreateParams p = new PostCreateParams();
    private final List<Part> parts = new ArrayList<>();
    private final Map<String, Object> overrides = new LinkedHashMap<>();
    private final Map<String, Object> tiktok = new LinkedHashMap<>();

    private Builder() {}

    /** Shorthand for a single-part post. */
    public Builder text(String text) {
      p.values.put("text", text);
      return this;
    }

    /** One item per post in a thread, on networks that take threads. Replaces parts added before. */
    public Builder parts(List<Part> parts) {
      this.parts.clear();
      this.parts.addAll(parts);
      return this;
    }

    /** One item per post in a thread, on networks that take threads. Replaces parts added before. */
    public Builder parts(Part... parts) {
      return parts(Arrays.asList(parts));
    }

    /** Adds a part to the thread. */
    public Builder addPart(Part part) {
      parts.add(part);
      return this;
    }

    /** Adds a part with this text (and media ids) to the thread. */
    public Builder addPart(String text, String... mediaIds) {
      return addPart(Part.of(text, mediaIds));
    }

    /** Defaults to your default networks (Settings). */
    public Builder networks(Network... networks) {
      return networks(Arrays.asList(networks));
    }

    /** Defaults to your default networks (Settings). */
    public Builder networks(List<Network> networks) {
      p.values.put("networks", wire(networks));
      return this;
    }

    /** Specific account ids, instead of networks. */
    public Builder accounts(String... accountIds) {
      return accounts(Arrays.asList(accountIds));
    }

    /** Specific account ids, instead of networks. */
    public Builder accounts(List<String> accountIds) {
      p.values.put("accounts", copy(accountIds));
      return this;
    }

    /** When to post. Leave out to post now. */
    public Builder scheduledAt(Instant at) {
      p.values.put("scheduledAt", iso(at));
      return this;
    }

    /** When to post. Leave out to post now. */
    public Builder scheduledAt(OffsetDateTime at) {
      p.values.put("scheduledAt", iso(at));
      return this;
    }

    /** When to post. Leave out to post now. */
    public Builder scheduledAt(ZonedDateTime at) {
      p.values.put("scheduledAt", iso(at));
      return this;
    }

    /** When to post, as an ISO 8601 string such as {@code 2026-12-24T09:00:00Z}. */
    public Builder scheduledAt(String iso8601) {
      p.values.put("scheduledAt", iso8601);
      return this;
    }

    /** Put the post in each account's next open posting slot, like a queue. */
    public Builder postingTimeNext() {
      p.values.put("postingTime", "next");
      return this;
    }

    /** Put the post in this open posting slot, from {@code postingTimes().open()}. */
    public Builder postingTime(Instant slot) {
      p.values.put("postingTime", iso(slot));
      return this;
    }

    /** {@code "next"}, or an open posting slot as an ISO 8601 string. */
    public Builder postingTime(String nextOrIso8601) {
      p.values.put("postingTime", nextOrIso8601);
      return this;
    }

    /** A network's own version of the post. LinkedIn takes a single part; Bluesky has no overrides. */
    public Builder override(Network network, List<Part> parts) {
      overrides.put(network.value(), new ArrayList<>(parts));
      return this;
    }

    /** A network's own version of the post. LinkedIn takes a single part; Bluesky has no overrides. */
    public Builder override(Network network, Part... parts) {
      return override(network, Arrays.asList(parts));
    }

    /** A network's own version of the post, as one part with this text. */
    public Builder override(Network network, String text) {
      return override(network, Part.of(text));
    }

    /** TikTok options for one TikTok account. */
    public Builder tiktok(String accountId, TikTokOptions options) {
      tiktok.put(accountId, options);
      return this;
    }

    /**
     * Sending the same key again returns the first post instead of posting twice. Generated for you when you
     * leave it out, and reused on every automatic retry.
     */
    public Builder idempotencyKey(String key) {
      p.values.put("idempotencyKey", key);
      return this;
    }

    public PostCreateParams build() {
      PostCreateParams out = new PostCreateParams();
      out.values.putAll(p.values);
      if (!parts.isEmpty()) out.values.put("parts", copy(parts));
      if (!overrides.isEmpty()) out.values.put("overrides", new LinkedHashMap<>(overrides));
      if (!tiktok.isEmpty()) out.values.put("tiktok", new LinkedHashMap<>(tiktok));
      if (!out.values.containsKey("text") && !out.values.containsKey("parts"))
        throw new IllegalStateException("A post needs text(...) or parts(...).");
      return out;
    }
  }
}
