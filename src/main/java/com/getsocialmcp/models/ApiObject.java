package com.getsocialmcp.models;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Base of every object the API returns. Objects are read-only. Fields added to the API after this version of
 * the library don't break parsing: they're kept in {@link #getAdditionalProperties()}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public abstract class ApiObject {
  @JsonIgnore private Map<String, Object> additionalProperties;

  /** Fields in the response this version of the library has no getter for. */
  public Map<String, Object> getAdditionalProperties() {
    return additionalProperties == null ? Collections.emptyMap() : Collections.unmodifiableMap(additionalProperties);
  }

  @JsonAnySetter
  void putAdditionalProperty(String name, Object value) {
    if (additionalProperties == null) additionalProperties = new LinkedHashMap<>();
    additionalProperties.put(name, value);
  }

  static <T> List<T> list(List<T> l) {
    return l == null ? Collections.emptyList() : Collections.unmodifiableList(l);
  }

  static <K, V> Map<K, V> map(Map<K, V> m) {
    return m == null ? Collections.emptyMap() : Collections.unmodifiableMap(m);
  }

  static Instant instant(String s) {
    return s == null ? null : OffsetDateTime.parse(s).toInstant();
  }

  static Optional<Instant> optInstant(String s) {
    return Optional.ofNullable(instant(s));
  }
}
