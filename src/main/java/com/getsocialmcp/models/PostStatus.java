package com.getsocialmcp.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** Where a post is: scheduled, going out, out, or stopped. {@link #UNKNOWN} stands for a value added to the API after this version of the library. */
public enum PostStatus {
  SCHEDULED("scheduled"),
  PUBLISHING("publishing"),
  PUBLISHED("published"),
  PARTIAL("partial"),
  FAILED("failed"),
  MISSED("missed"),
  CANCELED("canceled"),
  /** A value this version of the library does not know yet. */
  UNKNOWN("unknown");

  private final String value;

  PostStatus(String value) {
    this.value = value;
  }

  /** The value on the wire, e.g. as sent in JSON or a query string. */
  @JsonValue
  public String value() {
    return value;
  }

  /** The constant for a wire value, or {@link #UNKNOWN}. */
  @JsonCreator
  public static PostStatus fromValue(String value) {
    for (PostStatus v : values()) if (v.value.equals(value)) return v;
    return UNKNOWN;
  }

  @Override
  public String toString() {
    return value;
  }
}
