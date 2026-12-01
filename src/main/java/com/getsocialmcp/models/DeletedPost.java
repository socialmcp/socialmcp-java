package com.getsocialmcp.models;

import java.util.List;

/** What {@code posts().delete()} removed. */
public final class DeletedPost extends ApiObject {
  private boolean deleted;
  private List<LiveCopy> deletedFrom;
  private List<LiveCopy> stillLive;

  private DeletedPost() {}

  public boolean isDeleted() {
    return deleted;
  }

  /** Networks the post was deleted from (with {@code fromNetworks(true)}). */
  public List<LiveCopy> getDeletedFrom() {
    return list(deletedFrom);
  }

  /** Copies still live on a network. */
  public List<LiveCopy> getStillLive() {
    return list(stillLive);
  }
}
