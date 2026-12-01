package com.getsocialmcp.models;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Your posting slots, on some accounts (every connected account when none are given). */
public final class PostingTimesSetParams extends Params {
  private PostingTimesSetParams() {}

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private final List<PostingTime> times = new ArrayList<>();
    private List<String> accounts;

    private Builder() {}

    /** The posting slots. None turns them off. Replaces slots added before. */
    public Builder times(List<PostingTime> times) {
      this.times.clear();
      this.times.addAll(times);
      return this;
    }

    /** The posting slots. None turns them off. Replaces slots added before. */
    public Builder times(PostingTime... times) {
      return times(Arrays.asList(times));
    }

    /** Adds a posting slot at {@code time} (e.g. "09:00") on {@code days}. */
    public Builder addTime(String time, Weekday... days) {
      times.add(PostingTime.of(time, days));
      return this;
    }

    /** Account ids. Default: every connected account. */
    public Builder accounts(String... accountIds) {
      return accounts(Arrays.asList(accountIds));
    }

    /** Account ids. Default: every connected account. */
    public Builder accounts(List<String> accountIds) {
      this.accounts = copy(accountIds);
      return this;
    }

    public PostingTimesSetParams build() {
      PostingTimesSetParams out = new PostingTimesSetParams();
      out.values.put("times", copy(times));
      if (accounts != null) out.values.put("accounts", accounts);
      return out;
    }
  }
}
