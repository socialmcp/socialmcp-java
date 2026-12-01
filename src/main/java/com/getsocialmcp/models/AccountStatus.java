package com.getsocialmcp.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** The state of a connected account. {@link #UNKNOWN} stands for a value added to the API after this version of the library. */
public enum AccountStatus {
  ACTIVE("active"),
  EXPIRING("expiring"),
  EXPIRED("expired"),
  REVOKED("revoked"),
  ERROR("error"),
  DISCONNECTED("disconnected"),
  /** A value this version of the library does not know yet. */
  UNKNOWN("unknown");

  private final String value;

  AccountStatus(String value) {
    this.value = value;
  }

  /** The value on the wire, e.g. as sent in JSON or a query string. */
  @JsonValue
  public String value() {
    return value;
  }

  /** The constant for a wire value, or {@link #UNKNOWN}. */
  @JsonCreator
  public static AccountStatus fromValue(String value) {
    for (AccountStatus v : values()) if (v.value.equals(value)) return v;
    return UNKNOWN;
  }

  @Override
  public String toString() {
    return value;
  }
}
