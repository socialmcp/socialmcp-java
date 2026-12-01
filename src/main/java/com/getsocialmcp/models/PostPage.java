package com.getsocialmcp.models;

import java.util.List;
import java.util.Optional;

/** One page of posts. */
public final class PostPage extends ApiObject {
  private List<Post> posts;
  private String nextCursor;

  private PostPage() {}

  public List<Post> getPosts() {
    return list(posts);
  }

  /** Pass to {@code PostListParams.builder().cursor(...)} for the next page. Empty on the last page. */
  public Optional<String> getNextCursor() {
    return nextCursor == null || nextCursor.isEmpty() ? Optional.empty() : Optional.of(nextCursor);
  }

  public boolean hasNextPage() {
    return getNextCursor().isPresent();
  }
}
