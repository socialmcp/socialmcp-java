package com.getsocialmcp.models;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/** A posting slot: a time of day (24-hour, in your timezone) on some days of the week. */
public final class PostingTime extends ApiObject {
  private String time;
  private List<Weekday> days;

  private PostingTime() {}

  private PostingTime(String time, List<Weekday> days) {
    this.time = Objects.requireNonNull(time, "time");
    this.days = List.copyOf(days);
  }

  /** A posting slot at {@code time} (e.g. "09:00") on {@code days}. */
  public static PostingTime of(String time, Weekday... days) {
    return new PostingTime(time, Arrays.asList(days));
  }

  /** A posting slot at {@code time} (e.g. "09:00") on {@code days}. */
  public static PostingTime of(String time, List<Weekday> days) {
    return new PostingTime(time, days);
  }

  /** e.g. 09:00 */
  public String getTime() {
    return time;
  }

  public List<Weekday> getDays() {
    return list(days);
  }

  @Override
  public String toString() {
    return "PostingTime{" + time + " " + days + "}";
  }
}
