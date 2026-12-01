package com.getsocialmcp.models;

import java.util.Optional;

/** A copy of a post on a network. */
public final class LiveCopy extends ApiObject {
  private Network network;
  private String accountId;
  private String url;

  private LiveCopy() {}

  public Network getNetwork() {
    return network;
  }

  public String getAccountId() {
    return accountId;
  }

  public Optional<String> getUrl() {
    return Optional.ofNullable(url);
  }

  @Override
  public String toString() {
    return "LiveCopy{network=" + network + ", url=" + url + "}";
  }
}
