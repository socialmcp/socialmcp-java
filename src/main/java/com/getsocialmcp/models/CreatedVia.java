package com.getsocialmcp.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** Where a post was made. {@link #UNKNOWN} stands for a value added to the API after this version of the library. */
public enum CreatedVia {
  MCP("mcp"),
  API("api"),
  CLI("cli"),
  N8N("n8n"),
  MAKE("make"),
  DASHBOARD("dashboard"),
  /** A value this version of the library does not know yet. */
  UNKNOWN("unknown");

  private final String value;

  CreatedVia(String value) {
    this.value = value;
  }

  /** The value on the wire, e.g. as sent in JSON or a query string. */
  @JsonValue
  public String value() {
    return value;
  }

  /** The constant for a wire value, or {@link #UNKNOWN}. */
  @JsonCreator
  public static CreatedVia fromValue(String value) {
    for (CreatedVia v : values()) if (v.value.equals(value)) return v;
    return UNKNOWN;
  }

  @Override
  public String toString() {
    return value;
  }
}
