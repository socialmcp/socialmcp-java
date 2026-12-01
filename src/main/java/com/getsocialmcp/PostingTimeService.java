package com.getsocialmcp;

import com.getsocialmcp.models.OpenPostingTime;
import com.getsocialmcp.models.PostingTimesNextParams;
import com.getsocialmcp.models.PostingTimesOpenParams;
import com.getsocialmcp.models.PostingTimesSetParams;
import com.getsocialmcp.models.PostingTimesSetResult;
import java.time.Instant;
import java.util.List;

/** Your posting slots: the times you like to post. New posts with {@code postingTimeNext()} fill them like a queue. */
public final class PostingTimeService {
  private final Transport t;

  PostingTimeService(Transport t) {
    this.t = t;
  }

  /** Set your posting slots on some accounts (every connected account when none are given). No slots turns them off. */
  public PostingTimesSetResult set(PostingTimesSetParams params) {
    return set(params, RequestOptions.NONE);
  }

  public PostingTimesSetResult set(PostingTimesSetParams params, RequestOptions options) {
    return t.request(new Transport.Req("PUT", "/posting-times").json(params.toMap()), PostingTimesSetResult.class, options);
  }

  /** Upcoming posting slots with no post yet, each with the accounts it is open on. Up to about two months at a time. */
  public List<OpenPostingTime> open(PostingTimesOpenParams params) {
    return open(params, RequestOptions.NONE);
  }

  /** Upcoming posting slots with no post yet, between {@code from} and {@code to}. */
  public List<OpenPostingTime> open(Instant from, Instant to) {
    return open(PostingTimesOpenParams.builder().from(from).to(to).build());
  }

  public List<OpenPostingTime> open(PostingTimesOpenParams params, RequestOptions options) {
    return t.request(
        new Transport.Req("GET", "/posting-times/open").query(params.toMap()), Types.listOf(OpenPostingTime.class), "open", options);
  }

  /** The next open slot of each account, as {@code postingTimeNext()} would use them. Nothing is saved. */
  public List<OpenPostingTime> next(PostingTimesNextParams params) {
    return next(params, RequestOptions.NONE);
  }

  public List<OpenPostingTime> next(PostingTimesNextParams params, RequestOptions options) {
    return t.request(
        new Transport.Req("GET", "/posting-times/next").query(params.toMap()), Types.listOf(OpenPostingTime.class), "next", options);
  }
}
