package com.getsocialmcp.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** A social network. {@link #UNKNOWN} stands for a value added to the API after this version of the library. */
public enum Network {
  X("x"),
  LINKEDIN("linkedin"),
  BLUESKY("bluesky"),
  FACEBOOK("facebook"),
  INSTAGRAM("instagram"),
  THREADS("threads"),
  TIKTOK("tiktok"),
  /** A value this version of the library does not know yet. */
  UNKNOWN("unknown");

  private final String value;

  Network(String value) {
    this.value = value;
  }

  /** The value on the wire, e.g. as sent in JSON or a query string. */
  @JsonValue
  public String value() {
    return value;
  }

  /** The constant for a wire value, or {@link #UNKNOWN}. */
  @JsonCreator
  public static Network fromValue(String value) {
    for (Network v : values()) if (v.value.equals(value)) return v;
    return UNKNOWN;
  }

  @Override
  public String toString() {
    return value;
  }
}
