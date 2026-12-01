package com.getsocialmcp.models;

import java.util.List;

/** The accounts whose posting slots changed, and what happened to their upcoming posts. */
public final class PostingTimesSetResult extends ApiObject {
  private List<Account> accounts;
  private int moved;
  private int kept;

  private PostingTimesSetResult() {}

  public List<Account> getAccounts() {
    return list(accounts);
  }

  /** Upcoming posts moved to another slot. */
  public int getMoved() {
    return moved;
  }

  /** Posts left with no slot that keep their time. */
  public int getKept() {
    return kept;
  }
}
