package com.getsocialmcp.models;

import java.util.Arrays;
import java.util.List;

/** Which accounts to find the next open posting slots of. */
public final class PostingTimesNextParams extends Params {
  private PostingTimesNextParams() {}

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private final PostingTimesNextParams p = new PostingTimesNextParams();

    private Builder() {}

    public Builder accounts(String... accountIds) {
      return accounts(Arrays.asList(accountIds));
    }

    public Builder accounts(List<String> accountIds) {
      p.values.put("accounts", String.join(",", accountIds));
      return this;
    }

    /** How many posts' worth of slots (e.g. parts of a thread on X count separately). */
    public Builder units(int units) {
      p.values.put("units", units);
      return this;
    }

    public PostingTimesNextParams build() {
      if (!p.values.containsKey("accounts")) throw new IllegalStateException("Next posting slots need accounts(...).");
      PostingTimesNextParams out = new PostingTimesNextParams();
      out.values.putAll(p.values);
      return out;
    }
  }
}
