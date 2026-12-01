package com.getsocialmcp.models;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Base of the request parameter classes: what they send, as JSON fields or query parameters. */
public abstract class Params {
  final Map<String, Object> values = new LinkedHashMap<>();

  Params() {}

  /** The fields this sends, as they go on the wire (camelCase, dates as ISO 8601 strings). */
  public Map<String, Object> toMap() {
    return Collections.unmodifiableMap(values);
  }

  @Override
  public String toString() {
    return getClass().getSimpleName() + values;
  }

  static String iso(Instant t) {
    return Objects.requireNonNull(t, "date").toString();
  }

  static String iso(OffsetDateTime t) {
    return iso(Objects.requireNonNull(t, "date").toInstant());
  }

  static String iso(ZonedDateTime t) {
    return iso(Objects.requireNonNull(t, "date").toInstant());
  }

  static <T> List<T> copy(List<T> items) {
    return Collections.unmodifiableList(new ArrayList<>(items));
  }

  static List<String> wire(List<? extends Enum<?>> items) {
    List<String> out = new ArrayList<>();
    for (Enum<?> e : items) out.add(e.toString());
    return Collections.unmodifiableList(out);
  }
}
