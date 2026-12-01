package com.getsocialmcp.models;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * Which posts to list. Newest first; with {@code from} (a calendar range), earliest first; with {@code updatedSince},
 * the least recently changed first.
 */
public final class PostListParams extends Params {
  private PostListParams() {}

  public static Builder builder() {
    return new Builder();
  }

  /** The same filters, starting at {@code cursor}. */
  public PostListParams withCursor(String cursor) {
    PostListParams out = new PostListParams();
    out.values.putAll(values);
    if (cursor == null) out.values.remove("cursor");
    else out.values.put("cursor", cursor);
    return out;
  }

  public static final class Builder {
    private final PostListParams p = new PostListParams();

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

    /**
     * Only posts changed at or after this time, least recently changed first: catch every post that published,
     * failed or changed since you last looked. Use the {@code updatedAt} of the last post you saw.
     */
    public Builder updatedSince(Instant updatedSince) {
      p.values.put("updatedSince", iso(updatedSince));
      return this;
    }

    public Builder updatedSince(OffsetDateTime updatedSince) {
      p.values.put("updatedSince", iso(updatedSince));
      return this;
    }

    public Builder updatedSince(String iso8601) {
      p.values.put("updatedSince", iso8601);
      return this;
    }

    public Builder status(PostStatus... statuses) {
      return status(Arrays.asList(statuses));
    }

    public Builder status(List<PostStatus> statuses) {
      p.values.put("status", String.join(",", wire(statuses)));
      return this;
    }

    /** 1 to 500. */
    public Builder limit(int limit) {
      p.values.put("limit", limit);
      return this;
    }

    public Builder cursor(String cursor) {
      p.values.put("cursor", cursor);
      return this;
    }

    public PostListParams build() {
      return p.withCursor((String) p.values.get("cursor"));
    }
  }
}
