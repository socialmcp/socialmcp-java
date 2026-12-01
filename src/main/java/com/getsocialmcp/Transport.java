package com.getsocialmcp;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.getsocialmcp.errors.ApiConnectionException;
import com.getsocialmcp.errors.ApiException;
import com.getsocialmcp.errors.ApiTimeoutException;
import com.getsocialmcp.errors.AuthenticationException;
import com.getsocialmcp.errors.BadRequestException;
import com.getsocialmcp.errors.ConflictException;
import com.getsocialmcp.errors.GoneException;
import com.getsocialmcp.errors.InternalServerException;
import com.getsocialmcp.errors.NotFoundException;
import com.getsocialmcp.errors.PayloadTooLargeException;
import com.getsocialmcp.errors.PermissionDeniedException;
import com.getsocialmcp.errors.RateLimitException;
import com.getsocialmcp.errors.SocialMCPException;
import com.getsocialmcp.errors.UnprocessableEntityException;
import com.getsocialmcp.errors.UnsupportedMediaTypeException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

/** Sends requests: headers, JSON, retries with backoff, and errors. */
final class Transport {
  static final ObjectMapper JSON =
      new ObjectMapper()
          .setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.NONE)
          .setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY)
          .setVisibility(PropertyAccessor.CREATOR, JsonAutoDetect.Visibility.ANY)
          .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
          .configure(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_USING_DEFAULT_VALUE, true)
          .configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);

  private static final Set<Integer> RETRY_STATUSES = Set.of(408, 500, 502, 503, 504);

  private final HttpClient http;
  private final String apiKey;
  final String baseUrl;
  final Duration timeout;
  final int maxRetries;
  private final Map<String, String> defaultHeaders;

  Transport(HttpClient http, String apiKey, String baseUrl, Duration timeout, int maxRetries, Map<String, String> defaultHeaders) {
    this.http = http;
    this.apiKey = apiKey;
    this.baseUrl = baseUrl;
    this.timeout = timeout;
    this.maxRetries = maxRetries;
    this.defaultHeaders = defaultHeaders;
  }

  /** A request to the API (with the key) or, when {@code absoluteUrl} is set, to an upload link (without it). */
  static final class Req {
    final String method;
    final String path;
    final Map<String, Object> query = new LinkedHashMap<>();
    String absoluteUrl;
    String contentType;
    Supplier<HttpRequest.BodyPublisher> body;

    Req(String method, String path) {
      this.method = method;
      this.path = path;
    }

    Req query(Map<String, Object> values) {
      if (values != null) query.putAll(values);
      return this;
    }

    Req json(Object value) {
      byte[] bytes;
      try {
        bytes = JSON.writeValueAsBytes(value);
      } catch (IOException e) {
        throw new SocialMCPException("Could not encode the request as JSON: " + e.getMessage(), e);
      }
      contentType = "application/json";
      body = () -> HttpRequest.BodyPublishers.ofByteArray(bytes);
      return this;
    }
  }

  /** Sends the request and returns the response body (empty when there is none). */
  byte[] send(Req req, RequestOptions options) {
    RequestOptions o = options == null ? RequestOptions.NONE : options;
    int retries = o.getMaxRetries().orElse(maxRetries);
    Duration t = o.getTimeout().orElse(timeout);
    URI uri = URI.create(url(req));

    for (int attempt = 0; ; attempt++) {
      HttpRequest.Builder b = HttpRequest.newBuilder(uri).timeout(t).header("Accept", "application/json");
      if (req.absoluteUrl == null) {
        defaultHeaders.forEach(b::setHeader);
        // The SDK's own headers always win over default headers, whatever their case.
        b.setHeader("User-Agent", "socialmcp-java/" + SocialMCPClient.VERSION);
        b.setHeader("X-SocialMCP-Client", "java/" + SocialMCPClient.VERSION);
        b.setHeader("Authorization", "Bearer " + apiKey);
      }
      if (req.contentType != null) b.header("Content-Type", req.contentType);
      b.method(req.method, req.body == null ? HttpRequest.BodyPublishers.noBody() : req.body.get());

      HttpResponse<byte[]> res;
      // The timeout covers the whole answer, body included: before Java 26 the HttpClient's own request
      // timeout stopped once the headers arrived, so a body that stalled waited forever.
      CompletableFuture<HttpResponse<byte[]>> pending = http.sendAsync(b.build(), HttpResponse.BodyHandlers.ofByteArray());
      try {
        res = pending.get(t.toNanos(), TimeUnit.NANOSECONDS);
      } catch (TimeoutException e) {
        pending.cancel(true);
        if (attempt < retries) {
          pause(backoff(attempt));
          continue;
        }
        throw new ApiTimeoutException("Request timed out after " + t.toMillis() + " ms.", e);
      } catch (ExecutionException e) {
        Throwable cause = e.getCause() == null ? e : e.getCause();
        if (cause instanceof HttpTimeoutException) {
          if (attempt < retries) {
            pause(backoff(attempt));
            continue;
          }
          throw new ApiTimeoutException("Request timed out after " + t.toMillis() + " ms.", cause);
        }
        if (cause instanceof IOException || cause instanceof UncheckedIOException) {
          if (attempt < retries) {
            pause(backoff(attempt));
            continue;
          }
          throw new ApiConnectionException("Could not reach SocialMCP: " + cause.getMessage(), cause);
        }
        if (cause instanceof RuntimeException) throw (RuntimeException) cause;
        if (cause instanceof Error) throw (Error) cause;
        throw new ApiConnectionException("Could not reach SocialMCP: " + cause.getMessage(), cause);
      } catch (InterruptedException e) {
        pending.cancel(true);
        Thread.currentThread().interrupt();
        throw new ApiConnectionException("Interrupted while waiting for SocialMCP.", e);
      }

      int status = res.statusCode();
      if (status >= 200 && status < 300) return res.body() == null ? new byte[0] : res.body();
      if (attempt < retries && RETRY_STATUSES.contains(status)) {
        Long after = retryAfter(res.headers());
        pause(after != null ? after : backoff(attempt));
        continue;
      }
      throw error(status, res.body() == null ? "" : new String(res.body(), StandardCharsets.UTF_8), res.headers());
    }
  }

  <T> T request(Req req, Class<T> type, RequestOptions options) {
    return parse(send(req, options), JSON.constructType(type), null);
  }

  /** Reads {@code field} of the response as {@code type} (for answers like {@code {"accounts": [...]}}). */
  <T> T request(Req req, JavaType type, String field, RequestOptions options) {
    return parse(send(req, options), type, field);
  }

  private static <T> T parse(byte[] body, JavaType type, String field) {
    if (body.length == 0) return null;
    try {
      JsonNode node = JSON.readTree(body);
      if (field != null) {
        node = node.get(field);
        if (node == null || node.isNull())
          throw new SocialMCPException("Could not read the response from SocialMCP: it has no \"" + field + "\" list.");
      }
      return JSON.readerFor(type).readValue(node);
    } catch (IOException e) {
      throw new SocialMCPException("Could not read the response from SocialMCP: " + e.getMessage(), e);
    }
  }

  private String url(Req req) {
    StringBuilder s = new StringBuilder(req.absoluteUrl != null ? req.absoluteUrl : baseUrl + req.path);
    char sep = '?';
    for (Map.Entry<String, Object> e : req.query.entrySet()) {
      if (e.getValue() == null) continue;
      s.append(sep).append(encode(e.getKey())).append('=').append(encode(String.valueOf(e.getValue())));
      sep = '&';
    }
    return s.toString();
  }

  static String encode(String s) {
    return URLEncoder.encode(s, StandardCharsets.UTF_8).replace("+", "%20");
  }

  static long backoff(int attempt) {
    double base = Math.min(500 * Math.pow(2, attempt), 8000);
    return (long) (base * (0.75 + ThreadLocalRandom.current().nextDouble() * 0.25));
  }

  /** Milliseconds to wait from a Retry-After header (seconds or an HTTP date), capped at 60 s. */
  static Long retryAfter(HttpHeaders headers) {
    String v = headers.firstValue("retry-after").orElse(null);
    if (v == null || v.isBlank()) return null;
    long ms;
    try {
      double seconds = Double.parseDouble(v.trim());
      // NaN or Infinity: not a real wait, so back off as usual.
      if (!Double.isFinite(seconds)) return null;
      ms = (long) (seconds * 1000);
    } catch (NumberFormatException notSeconds) {
      try {
        ms = ZonedDateTime.parse(v.trim(), DateTimeFormatter.RFC_1123_DATE_TIME).toInstant().toEpochMilli() - System.currentTimeMillis();
      } catch (RuntimeException notADate) {
        return null;
      }
    }
    return Math.min(Math.max(ms, 0), 60_000);
  }

  private static void pause(long ms) {
    if (ms <= 0) return;
    try {
      Thread.sleep(ms);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new ApiConnectionException("Interrupted while waiting to retry.", e);
    }
  }

  @SuppressWarnings("unchecked")
  static ApiException error(int status, String body, HttpHeaders headers) {
    String code = "unknown";
    String message = body == null || body.isEmpty() ? "HTTP " + status : body;
    Map<String, Object> details = null;
    try {
      JsonNode e = JSON.readTree(body).get("error");
      if (e != null && e.hasNonNull("code") && e.get("code").isTextual()) {
        code = e.get("code").asText();
        if (e.hasNonNull("message") && e.get("message").isTextual()) message = e.get("message").asText();
        JsonNode d = e.get("details");
        if (d != null && d.isObject()) details = JSON.convertValue(d, Map.class);
      }
    } catch (IOException | RuntimeException notJson) {
      // Not the usual JSON: keep the body as the message.
    }
    switch (status) {
      case 400: return new BadRequestException(status, code, message, details, headers);
      case 401: return new AuthenticationException(status, code, message, details, headers);
      case 403: return new PermissionDeniedException(status, code, message, details, headers);
      case 404: return new NotFoundException(status, code, message, details, headers);
      case 409: return new ConflictException(status, code, message, details, headers);
      case 410: return new GoneException(status, code, message, details, headers);
      case 413: return new PayloadTooLargeException(status, code, message, details, headers);
      case 415: return new UnsupportedMediaTypeException(status, code, message, details, headers);
      case 422: return new UnprocessableEntityException(status, code, message, details, headers);
      case 429: return new RateLimitException(status, code, message, details, headers);
      default:
        return status >= 500
            ? new InternalServerException(status, code, message, details, headers)
            : new ApiException(status, code, message, details, headers);
    }
  }

  static String path(String id) {
    if (id == null || id.isEmpty()) throw new IllegalArgumentException("id is required");
    return encode(id);
  }

}
