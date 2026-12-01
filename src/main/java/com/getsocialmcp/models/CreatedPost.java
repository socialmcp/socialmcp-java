package com.getsocialmcp.models;

import java.util.List;

/** The post {@code posts().create()} made. */
public final class CreatedPost extends Post {
  private List<Post> alsoCreated;

  private CreatedPost() {}

  /** With {@code postingTimeNext()}: posts split off for accounts whose next slots differ. */
  public List<Post> getAlsoCreated() {
    return list(alsoCreated);
  }
}
