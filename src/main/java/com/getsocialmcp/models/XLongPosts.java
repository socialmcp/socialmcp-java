package com.getsocialmcp.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** Posts over 280 characters on X. {@code AUTO} follows the X subscription detected when you connected. {@link #UNKNOWN} stands for a value added to the API after this version of the library. */
public enum XLongPosts {
  AUTO("auto"),
  ON("on"),
  OFF("off"),
  /** A value this version of the library does not know yet. */
  UNKNOWN("unknown");

  private final String value;

  XLongPosts(String value) {
    this.value = value;
  }

  /** The value on the wire, e.g. as sent in JSON or a query string. */
  @JsonValue
  public String value() {
    return value;
  }

  /** The constant for a wire value, or {@link #UNKNOWN}. */
  @JsonCreator
  public static XLongPosts fromValue(String value) {
    for (XLongPosts v : values()) if (v.value.equals(value)) return v;
    return UNKNOWN;
  }

  @Override
  public String toString() {
    return value;
  }
}
