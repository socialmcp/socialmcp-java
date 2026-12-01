package com.getsocialmcp.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** How late a delayed post may still go out. {@code ASK} never posts late. {@link #UNKNOWN} stands for a value added to the API after this version of the library. */
public enum LatePolicy {
  MINUTES_30("30m"),
  HOURS_2("2h"),
  HOURS_6("6h"),
  ALWAYS("always"),
  ASK("ask"),
  /** A value this version of the library does not know yet. */
  UNKNOWN("unknown");

  private final String value;

  LatePolicy(String value) {
    this.value = value;
  }

  /** The value on the wire, e.g. as sent in JSON or a query string. */
  @JsonValue
  public String value() {
    return value;
  }

  /** The constant for a wire value, or {@link #UNKNOWN}. */
  @JsonCreator
  public static LatePolicy fromValue(String value) {
    for (LatePolicy v : values()) if (v.value.equals(value)) return v;
    return UNKNOWN;
  }

  @Override
  public String toString() {
    return value;
  }
}
