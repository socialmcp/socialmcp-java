package com.getsocialmcp.models;

/** Changes to an account's settings. */
public final class AccountUpdateParams extends Params {
  private AccountUpdateParams() {}

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private final AccountUpdateParams p = new AccountUpdateParams();

    private Builder() {}

    /** Allow posts over 280 characters on X. AUTO follows the X subscription detected when you connected. */
    public Builder xLongPosts(XLongPosts xLongPosts) {
      p.values.put("xLongPosts", xLongPosts.value());
      return this;
    }

    public AccountUpdateParams build() {
      AccountUpdateParams out = new AccountUpdateParams();
      out.values.putAll(p.values);
      return out;
    }
  }
}
