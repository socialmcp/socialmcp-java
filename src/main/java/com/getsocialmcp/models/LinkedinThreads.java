package com.getsocialmcp.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** LinkedIn has no threads: combine the parts into one post, or post the first part only. {@link #UNKNOWN} stands for a value added to the API after this version of the library. */
public enum LinkedinThreads {
  COMBINE("combine"),
  FIRST("first"),
  /** A value this version of the library does not know yet. */
  UNKNOWN("unknown");

  private final String value;

  LinkedinThreads(String value) {
    this.value = value;
  }

  /** The value on the wire, e.g. as sent in JSON or a query string. */
  @JsonValue
  public String value() {
    return value;
  }

  /** The constant for a wire value, or {@link #UNKNOWN}. */
  @JsonCreator
  public static LinkedinThreads fromValue(String value) {
    for (LinkedinThreads v : values()) if (v.value.equals(value)) return v;
    return UNKNOWN;
  }

  @Override
  public String toString() {
    return value;
  }
}
