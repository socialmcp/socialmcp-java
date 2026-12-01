package com.getsocialmcp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Pattern;

/** A real HTTP server standing in for the SocialMCP API. Routes answer in order of registration. */
final class FakeApi implements AutoCloseable {
  static final ObjectMapper JSON = new ObjectMapper();

  /** A request the server received. */
  static final class Seen {
    final String method;
    final String path;
    final String query;
    final Headers headers;
    final byte[] body;
    final JsonNode json;

    Seen(String method, String path, String query, Headers headers, byte[] body, JsonNode json) {
      this.method = method;
      this.path = path;
      this.query = query;
      this.headers = headers;
      this.body = body;
      this.json = json;
    }

    String header(String name) {
      return headers.getFirst(name);
    }

    String call() {
      return method + " " + path + (query == null ? "" : "?" + query);
    }

    String text() {
      return new String(body, StandardCharsets.ISO_8859_1);
    }
  }

  interface Handler {
    void handle(Seen seen, HttpExchange exchange) throws IOException;
  }

  private static final class Route {
    final String method;
    final Pattern path;
    final Handler handler;
    int times;

    Route(String method, Pattern path, Handler handler, int times) {
      this.method = method;
      this.path = path;
      this.handler = handler;
      this.times = times;
    }
  }

  final List<Seen> seen = Collections.synchronizedList(new ArrayList<>());
  private final List<Route> routes = new ArrayList<>();
  private final HttpServer server;
  private final ExecutorService pool = Executors.newCachedThreadPool();
  final String origin;
  final String url;

  FakeApi() throws IOException {
    server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
    server.setExecutor(pool);
    server.createContext("/", this::dispatch);
    server.start();
    origin = "http://127.0.0.1:" + server.getAddress().getPort();
    url = origin + "/api/v1";
  }

  private void dispatch(HttpExchange ex) throws IOException {
    byte[] body = ex.getRequestBody().readAllBytes();
    String type = ex.getRequestHeaders().getFirst("Content-Type");
    JsonNode json = type != null && type.startsWith("application/json") ? JSON.readTree(body) : null;
    Seen s = new Seen(ex.getRequestMethod(), ex.getRequestURI().getRawPath(), ex.getRequestURI().getRawQuery(), ex.getRequestHeaders(), body, json);
    seen.add(s);
    Route match = null;
    synchronized (routes) {
      for (Route r : routes) {
        if (r.method.equals(s.method) && r.path.matcher(s.path).matches()) {
          match = r;
          if (--r.times <= 0) routes.remove(r);
          break;
        }
      }
    }
    if (match == null) {
      send(ex, 404, Map.of("error", Map.of("code", "no_route", "message", s.method + " " + s.path)));
      return;
    }
    match.handler.handle(s, ex);
  }

  /** Answer every request to method + path (a regex) with the handler. */
  FakeApi on(String method, String path, Handler handler) {
    return on(method, path, handler, Integer.MAX_VALUE);
  }

  /** Answer the next {@code times} requests to method + path (a regex) with the handler. */
  FakeApi on(String method, String path, Handler handler, int times) {
    synchronized (routes) {
      routes.add(new Route(method, Pattern.compile(path), handler, times));
    }
    return this;
  }

  /** Answer with a status and a JSON body. */
  static Handler reply(int status, Object body, String... headers) {
    return (s, ex) -> {
      for (int i = 0; i + 1 < headers.length; i += 2) ex.getResponseHeaders().add(headers[i], headers[i + 1]);
      send(ex, status, body);
    };
  }

  static Handler reply(Object body) {
    return reply(200, body);
  }

  static void send(HttpExchange ex, int status, Object body) throws IOException {
    byte[] bytes = JSON.writeValueAsBytes(body);
    ex.getResponseHeaders().set("Content-Type", "application/json");
    ex.sendResponseHeaders(status, bytes.length);
    try (OutputStream out = ex.getResponseBody()) {
      out.write(bytes);
    }
  }

  static void sendText(HttpExchange ex, int status, String text) throws IOException {
    byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
    ex.getResponseHeaders().set("Content-Type", "text/plain");
    ex.sendResponseHeaders(status, bytes.length);
    try (OutputStream out = ex.getResponseBody()) {
      out.write(bytes);
    }
  }

  List<Seen> requests(String method) {
    List<Seen> out = new ArrayList<>();
    synchronized (seen) {
      for (Seen s : seen) if (s.method.equals(method)) out.add(s);
    }
    return out;
  }

  @Override
  public void close() {
    server.stop(0);
    pool.shutdownNow();
  }

  /** A post as the API returns it, with some fields changed. */
  static Map<String, Object> post(Object... overrides) {
    Map<String, Object> p = new java.util.LinkedHashMap<>();
    p.put("id", "pst_1");
    p.put("status", "scheduled");
    p.put("kind", "post");
    p.put("parts", List.of(Map.of("text", "hello")));
    p.put("scheduledAt", "2030-01-01T09:00:00.000Z");
    p.put("slotAt", null);
    p.put("splitFrom", null);
    p.put("publishedAt", null);
    p.put("createdVia", "api");
    p.put("createdByAgent", null);
    p.put("needsApproval", false);
    p.put("targets", List.of());
    for (int i = 0; i + 1 < overrides.length; i += 2) p.put((String) overrides[i], overrides[i + 1]);
    return p;
  }
}
