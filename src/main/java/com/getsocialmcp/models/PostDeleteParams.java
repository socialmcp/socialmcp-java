package com.getsocialmcp.models;

/** How to delete a post. */
public final class PostDeleteParams extends Params {
  private PostDeleteParams() {}

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private final PostDeleteParams p = new PostDeleteParams();

    private Builder() {}

    /** Also delete what already went out on the networks. */
    public Builder fromNetworks(boolean fromNetworks) {
      p.values.put("fromNetworks", fromNetworks);
      return this;
    }

    public PostDeleteParams build() {
      PostDeleteParams out = new PostDeleteParams();
      out.values.putAll(p.values);
      return out;
    }
  }
}
