package com.getsocialmcp.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** Who can see a TikTok post. {@link #UNKNOWN} stands for a value added to the API after this version of the library. */
public enum TikTokPrivacy {
  PUBLIC_TO_EVERYONE("PUBLIC_TO_EVERYONE"),
  MUTUAL_FOLLOW_FRIENDS("MUTUAL_FOLLOW_FRIENDS"),
  FOLLOWER_OF_CREATOR("FOLLOWER_OF_CREATOR"),
  SELF_ONLY("SELF_ONLY"),
  /** A value this version of the library does not know yet. */
  UNKNOWN("unknown");

  private final String value;

  TikTokPrivacy(String value) {
    this.value = value;
  }

  /** The value on the wire, e.g. as sent in JSON or a query string. */
  @JsonValue
  public String value() {
    return value;
  }

  /** The constant for a wire value, or {@link #UNKNOWN}. */
  @JsonCreator
  public static TikTokPrivacy fromValue(String value) {
    for (TikTokPrivacy v : values()) if (v.value.equals(value)) return v;
    return UNKNOWN;
  }

  @Override
  public String toString() {
    return value;
  }
}
