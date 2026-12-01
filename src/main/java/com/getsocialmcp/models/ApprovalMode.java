package com.getsocialmcp.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** {@code ASK_FIRST}: posts made by agents wait for approval in the dashboard. {@link #UNKNOWN} stands for a value added to the API after this version of the library. */
public enum ApprovalMode {
  AUTO("auto"),
  ASK_FIRST("ask_first"),
  /** A value this version of the library does not know yet. */
  UNKNOWN("unknown");

  private final String value;

  ApprovalMode(String value) {
    this.value = value;
  }

  /** The value on the wire, e.g. as sent in JSON or a query string. */
  @JsonValue
  public String value() {
    return value;
  }

  /** The constant for a wire value, or {@link #UNKNOWN}. */
  @JsonCreator
  public static ApprovalMode fromValue(String value) {
    for (ApprovalMode v : values()) if (v.value.equals(value)) return v;
    return UNKNOWN;
  }

  @Override
  public String toString() {
    return value;
  }
}
