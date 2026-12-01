package com.getsocialmcp;

import com.getsocialmcp.models.CreatedPost;
import com.getsocialmcp.models.DeletedPost;
import com.getsocialmcp.models.Post;
import com.getsocialmcp.models.PostCreateParams;
import com.getsocialmcp.models.PostDeleteParams;
import com.getsocialmcp.models.PostListParams;
import com.getsocialmcp.models.PostPage;
import com.getsocialmcp.models.PostUpdateParams;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Create, schedule, list, edit, cancel, retry and delete posts. */
public final class PostService {
  private final Transport t;

  PostService(Transport t) {
    this.t = t;
  }

  /**
   * Post now, schedule, or put the post in your next posting slot. Length and limits are checked for every network
   * before it's accepted. Safe to retry: an idempotency key is generated when you don't set one, and the same key
   * is sent on every retry, so a post never goes out twice.
   */
  public CreatedPost create(PostCreateParams params) {
    return create(params, RequestOptions.NONE);
  }

  public CreatedPost create(PostCreateParams params, RequestOptions options) {
    Map<String, Object> body = new LinkedHashMap<>(params.toMap());
    if (body.get("idempotencyKey") == null) body.put("idempotencyKey", UUID.randomUUID().toString());
    return t.request(new Transport.Req("POST", "/posts").json(body), CreatedPost.class, options);
  }

  /** The first page of posts, newest first. */
  public PostPage list() {
    return list(PostListParams.builder().build(), RequestOptions.NONE);
  }

  /**
   * One page of posts. Newest first; with {@code from} (a calendar range), earliest first; with
   * {@code updatedSince}, the least recently changed first.
   */
  public PostPage list(PostListParams params) {
    return list(params, RequestOptions.NONE);
  }

  public PostPage list(PostListParams params, RequestOptions options) {
    return t.request(new Transport.Req("GET", "/posts").query(params.toMap()), PostPage.class, options);
  }

  /** Every post, fetching pages as you go. */
  public AutoPager<Post> listAll() {
    return listAll(PostListParams.builder().build(), RequestOptions.NONE);
  }

  /** Every post matching {@code params}, fetching pages as you go (follows {@code nextCursor}). */
  public AutoPager<Post> listAll(PostListParams params) {
    return listAll(params, RequestOptions.NONE);
  }

  public AutoPager<Post> listAll(PostListParams params, RequestOptions options) {
    return new AutoPager<>(
        cursor -> {
          PostPage page = list(cursor == null ? params : params.withCursor(cursor), options);
          return new AutoPager.Page<>(page.getPosts(), page.getNextCursor().orElse(null));
        });
  }

  /** A post and its result on each network. */
  public Post get(String id) {
    return get(id, RequestOptions.NONE);
  }

  public Post get(String id, RequestOptions options) {
    return t.request(new Transport.Req("GET", "/posts/" + Transport.path(id)), Post.class, options);
  }

  /** Edit or reschedule a post that hasn't gone out. */
  public Post update(String id, PostUpdateParams params) {
    return update(id, params, RequestOptions.NONE);
  }

  public Post update(String id, PostUpdateParams params, RequestOptions options) {
    return t.request(new Transport.Req("PATCH", "/posts/" + Transport.path(id)).json(params.toMap()), Post.class, options);
  }

  /** Remove a post from your calendar. What already went out stays on the networks. */
  public DeletedPost delete(String id) {
    return delete(id, PostDeleteParams.builder().build(), RequestOptions.NONE);
  }

  /** Remove a post from your calendar. With {@code fromNetworks(true)}, also delete what already went out. */
  public DeletedPost delete(String id, PostDeleteParams params) {
    return delete(id, params, RequestOptions.NONE);
  }

  public DeletedPost delete(String id, PostDeleteParams params, RequestOptions options) {
    return t.request(new Transport.Req("DELETE", "/posts/" + Transport.path(id)).query(params.toMap()), DeletedPost.class, options);
  }

  /** Cancel what hasn't gone out yet. */
  public Post cancel(String id) {
    return cancel(id, RequestOptions.NONE);
  }

  public Post cancel(String id, RequestOptions options) {
    return t.request(new Transport.Req("POST", "/posts/" + Transport.path(id) + "/cancel"), Post.class, options);
  }

  /** Post failed or missed networks now. */
  public Post retry(String id) {
    return retry(id, RequestOptions.NONE);
  }

  public Post retry(String id, RequestOptions options) {
    return t.request(new Transport.Req("POST", "/posts/" + Transport.path(id) + "/retry"), Post.class, options);
  }
}
