package com.getsocialmcp.models;

import java.time.Instant;
import java.util.List;

/** An upcoming posting slot with no post yet, and the accounts it is open on. */
public final class OpenPostingTime extends ApiObject {
  private String at;
  private List<String> accountIds;

  private OpenPostingTime() {}

  /** The posting slot. */
  public Instant getAt() {
    return instant(at);
  }

  public List<String> getAccountIds() {
    return list(accountIds);
  }

  @Override
  public String toString() {
    return "OpenPostingTime{at=" + at + ", accountIds=" + accountIds + "}";
  }
}
