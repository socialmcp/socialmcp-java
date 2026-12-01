package com.getsocialmcp;

import static com.getsocialmcp.FakeApi.post;
import static com.getsocialmcp.FakeApi.reply;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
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
import com.getsocialmcp.models.Account;
import com.getsocialmcp.models.AccountUpdateParams;
import com.getsocialmcp.models.CreatedPost;
import com.getsocialmcp.models.DeletedPost;
import com.getsocialmcp.models.LoginLinkCreateParams;
import com.getsocialmcp.models.Media;
import com.getsocialmcp.models.MediaCreateParams;
import com.getsocialmcp.models.Network;
import com.getsocialmcp.models.NetworkInfo;
import com.getsocialmcp.models.OpenPostingTime;
import com.getsocialmcp.models.Part;
import com.getsocialmcp.models.Post;
import com.getsocialmcp.models.PostCreateParams;
import com.getsocialmcp.models.PostDeleteParams;
import com.getsocialmcp.models.PostListParams;
import com.getsocialmcp.models.PostStatus;
import com.getsocialmcp.models.PostUpdateParams;
import com.getsocialmcp.models.PostingTimesNextParams;
import com.getsocialmcp.models.PostingTimesOpenParams;
import com.getsocialmcp.models.PostingTimesSetParams;
import com.getsocialmcp.models.PostingTimesSetResult;
import com.getsocialmcp.models.SettingsUpdateParams;
import com.getsocialmcp.models.TargetStatus;
import com.getsocialmcp.models.TikTokOptions;
import com.getsocialmcp.models.TikTokPrivacy;
import com.getsocialmcp.models.Weekday;
import com.getsocialmcp.models.XLongPosts;
import java.io.IOException;
import java.net.http.HttpHeaders;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SocialMCPClientTest {
  FakeApi api;
  SocialMCPClient client;

  @BeforeEach
  void start() throws IOException {
    api = new FakeApi();
    client = SocialMCPClient.builder().apiKey("smcp_test").baseUrl(api.url).maxRetries(2).build();
  }

  @AfterEach
  void stop() {
    api.close();
  }

  static Map<String, Object> error(String code, String message) {
    return Map.of("error", Map.of("code", code, "message", message));
  }

  @Nested
  class Client {
    @Test
    void sendsTheApiKeyAndClientHeaders() {
      api.on("GET", "/api/v1/me", reply(Map.of("user", Map.of("id", "u1", "name", "Ada"))));
      assertEquals("u1", client.me().getUser().getId());
      FakeApi.Seen s = api.seen.get(0);
      assertEquals("Bearer smcp_test", s.header("Authorization"));
      assertEquals("socialmcp-java/" + SocialMCPClient.VERSION, s.header("User-Agent"));
      assertEquals("java/" + SocialMCPClient.VERSION, s.header("X-SocialMCP-Client"));
      assertEquals("application/json", s.header("Accept"));
    }

    @Test
    void readsTheKeyAndBaseUrlFromTheEnvironment() {
      api.on("GET", "/api/v1/settings", reply(Map.of("timezone", "UTC")));
      Map<String, String> env = Map.of("SOCIALMCP_API_KEY", "smcp_env", "SOCIALMCP_BASE_URL", api.url + "/");
      SocialMCPClient fromEnv = SocialMCPClient.builder().env(env::get).build();
      assertEquals(api.url, fromEnv.getBaseUrl());
      assertEquals("UTC", fromEnv.settings().get().getTimezone());
      assertEquals("Bearer smcp_env", api.seen.get(0).header("Authorization"));
    }

    @Test
    void defaultsToTheProductionApi() {
      SocialMCPClient c = SocialMCPClient.builder().apiKey("k").env(name -> null).build();
      assertEquals("https://getsocialmcp.com/api/v1", c.getBaseUrl());
      assertEquals(Duration.ofSeconds(60), c.getTimeout());
      assertEquals(2, c.getMaxRetries());
    }

    @Test
    void explainsAMissingApiKey() {
      SocialMCPException e =
          assertThrows(SocialMCPException.class, () -> SocialMCPClient.builder().env(name -> null).build());
      assertTrue(e.getMessage().contains("SOCIALMCP_API_KEY"), e.getMessage());
      assertTrue(e.getMessage().contains("section=developers"), e.getMessage());
    }

    @Test
    void sendsDefaultHeaders() {
      api.on("GET", "/api/v1/me", reply(Map.of()));
      SocialMCPClient c = SocialMCPClient.builder().apiKey("k").baseUrl(api.url).defaultHeader("X-Trace", "abc").build();
      c.me();
      assertEquals("abc", api.seen.get(0).header("X-Trace"));
    }

    @Test
    void theClientsOwnHeadersWinOverDefaultHeadersWhateverTheirCase() {
      api.on("GET", "/api/v1/me", reply(Map.of()));
      SocialMCPClient c =
          SocialMCPClient.builder()
              .apiKey("k")
              .baseUrl(api.url)
              .defaultHeader("user-agent", "my-app/1.0")
              .defaultHeader("X-SOCIALMCP-CLIENT", "other/1")
              .defaultHeader("Authorization", "Bearer other")
              .defaultHeader("X-Trace", "abc")
              .build();
      c.me();
      FakeApi.Seen s = api.seen.get(0);
      assertEquals(List.of("socialmcp-java/" + SocialMCPClient.VERSION), s.headers.get("User-Agent"));
      assertEquals(List.of("java/" + SocialMCPClient.VERSION), s.headers.get("X-SocialMCP-Client"));
      assertEquals(List.of("Bearer k"), s.headers.get("Authorization"));
      assertEquals(List.of("abc"), s.headers.get("X-Trace"));
    }

    @Test
    void neverShowsTheApiKeyAsText() {
      SocialMCPClient.Builder b = SocialMCPClient.builder().apiKey("smcp_secret_key").baseUrl(api.url);
      SocialMCPClient c = b.build();
      assertFalse(b.toString().contains("smcp_secret_key"));
      assertFalse(c.toString().contains("smcp_secret_key"));
      assertFalse(c.posts().toString().contains("smcp_secret_key"));
    }

    @Test
    void refusesAnApiKeyWithALineBreakWithoutShowingIt() {
      // A key pasted with its line break: the HttpClient's own error would print the header, key and all.
      SocialMCPException e =
          assertThrows(
              SocialMCPException.class, () -> SocialMCPClient.builder().apiKey("smcp_secret_key\n").baseUrl(api.url).build().me());
      assertFalse(e.getMessage().contains("smcp_secret_key"), e.getMessage());
      assertTrue(e.getMessage().contains("section=developers"), e.getMessage());
      assertTrue(api.seen.isEmpty());
    }
  }

  @Nested
  class Resources {
    @Test
    void callsEveryEndpointWithTheRightMethodPathQueryAndBody() {
      api.on("GET", "/api/v1/networks", reply(Map.of("networks", List.of(Map.of("id", "x", "name", "X", "characterLimit", 280, "threads", true, "maxImages", 4)))));
      api.on("PATCH", "/api/v1/settings", reply(Map.of("timezone", "Europe/Paris")));
      api.on("GET", "/api/v1/accounts", reply(Map.of("accounts", List.of(Map.of("id", "acc_1", "network", "x")))));
      api.on("PATCH", "/api/v1/accounts/acc_1", reply(Map.of("id", "acc_1")));
      api.on("POST", "/api/v1/accounts/connect", reply(Map.of("url", "https://c", "expiresAt", "2030-01-01T00:10:00.000Z")));
      api.on("PUT", "/api/v1/posting-times", reply(Map.of("accounts", List.of(), "moved", 1, "kept", 0)));
      api.on("GET", "/api/v1/posting-times/open", reply(Map.of("open", List.of(Map.of("at", "2030-01-01T09:00:00.000Z", "accountIds", List.of())))));
      api.on("GET", "/api/v1/posting-times/next", reply(Map.of("next", List.of(Map.of("at", "2030-01-02T09:00:00.000Z", "accountIds", List.of("acc_1"))))));
      api.on("POST", "/api/v1/login-links", reply(Map.of("url", "https://l", "expiresAt", "2030-01-01T00:10:00.000Z")));
      api.on("GET", "/api/v1/posts/pst_1", reply(post()));
      api.on("PATCH", "/api/v1/posts/pst_1", reply(post()));
      api.on("DELETE", "/api/v1/posts/pst_1", reply(Map.of("deleted", true, "deletedFrom", List.of(), "stillLive", List.of())));
      api.on("POST", "/api/v1/posts/pst_1/cancel", reply(post("status", "canceled")));
      api.on("POST", "/api/v1/posts/pst_1/retry", reply(post()));
      api.on("POST", "/api/v1/media", reply(201, Map.of("id", "med_1", "mime", "image/png", "size", 10, "alt", "A cat")));
      api.on("POST", "/api/v1/uploads", reply(201, Map.of("id", "upl_1", "mediaId", "med_2", "size", 100, "partSize", 100, "parts", 1, "uploadUrl", "https://u", "expiresAt", "2030-01-01T00:00:00Z")));

      List<NetworkInfo> networks = client.networks().list();
      assertEquals(Network.X, networks.get(0).getId());
      assertEquals(280, networks.get(0).getCharacterLimit());
      assertTrue(networks.get(0).isThreads());
      assertEquals("Europe/Paris", client.settings().update(SettingsUpdateParams.builder().timezone("Europe/Paris").build()).getTimezone());
      assertEquals("acc_1", client.accounts().list().get(0).getId());
      client.accounts().update("acc_1", AccountUpdateParams.builder().xLongPosts(XLongPosts.ON).build());
      assertEquals("https://c", client.accounts().connect(Network.LINKEDIN).getUrl());
      PostingTimesSetResult set =
          client.postingTimes().set(PostingTimesSetParams.builder().addTime("09:00", Weekday.MON).build());
      assertEquals(1, set.getMoved());
      List<OpenPostingTime> open =
          client.postingTimes().open(
              PostingTimesOpenParams.builder().from(Instant.parse("2030-01-01T00:00:00Z")).to("2030-01-08T00:00:00Z").build());
      assertEquals(Instant.parse("2030-01-01T09:00:00Z"), open.get(0).getAt());
      List<OpenPostingTime> next =
          client.postingTimes().next(PostingTimesNextParams.builder().accounts("acc_1", "acc_2").units(3).build());
      assertEquals(List.of("acc_1"), next.get(0).getAccountIds());
      client.loginLinks().create(LoginLinkCreateParams.builder().path("/app/settings").build());
      client.posts().get("pst_1");
      client.posts().update("pst_1", PostUpdateParams.builder().text("new").scheduledAt(Instant.parse("2030-02-01T10:00:00Z")).build());
      DeletedPost deleted = client.posts().delete("pst_1", PostDeleteParams.builder().fromNetworks(true).build());
      assertTrue(deleted.isDeleted());
      assertEquals(PostStatus.CANCELED, client.posts().cancel("pst_1").getStatus());
      client.posts().retry("pst_1");
      Media media = client.media().create(MediaCreateParams.builder().url("https://example.com/a.png").alt("A cat").build());
      assertEquals("A cat", media.getAlt().orElseThrow());
      assertEquals(1, client.uploads().create(com.getsocialmcp.models.UploadCreateParams.builder().size(100).alt("Demo").build()).getParts());

      List<String> calls = api.seen.stream().map(FakeApi.Seen::call).collect(Collectors.toList());
      assertEquals(
          List.of(
              "GET /api/v1/networks",
              "PATCH /api/v1/settings",
              "GET /api/v1/accounts",
              "PATCH /api/v1/accounts/acc_1",
              "POST /api/v1/accounts/connect",
              "PUT /api/v1/posting-times",
              "GET /api/v1/posting-times/open?from=2030-01-01T00%3A00%3A00Z&to=2030-01-08T00%3A00%3A00Z",
              "GET /api/v1/posting-times/next?accounts=acc_1%2Cacc_2&units=3",
              "POST /api/v1/login-links",
              "GET /api/v1/posts/pst_1",
              "PATCH /api/v1/posts/pst_1",
              "DELETE /api/v1/posts/pst_1?fromNetworks=true",
              "POST /api/v1/posts/pst_1/cancel",
              "POST /api/v1/posts/pst_1/retry",
              "POST /api/v1/media",
              "POST /api/v1/uploads"),
          calls);
      assertJson("{\"timezone\":\"Europe/Paris\"}", api.seen.get(1).json);
      assertJson("{\"xLongPosts\":\"on\"}", api.seen.get(3).json);
      assertJson("{\"network\":\"linkedin\"}", api.seen.get(4).json);
      assertJson("{\"times\":[{\"time\":\"09:00\",\"days\":[\"mon\"]}]}", api.seen.get(5).json);
      assertJson("{\"path\":\"/app/settings\"}", api.seen.get(8).json);
      assertJson("{\"text\":\"new\",\"scheduledAt\":\"2030-02-01T10:00:00Z\"}", api.seen.get(10).json);
      assertJson("{\"url\":\"https://example.com/a.png\",\"alt\":\"A cat\"}", api.seen.get(14).json);
      assertJson("{\"size\":100,\"alt\":\"Demo\"}", api.seen.get(15).json);
      for (FakeApi.Seen s : api.seen) assertEquals("Bearer smcp_test", s.header("Authorization"));
    }

    @Test
    void createsAPostWithAGeneratedIdempotencyKeyAndIsoDates() {
      api.on("POST", "/api/v1/posts", reply(201, post()));
      client.posts().create(
          PostCreateParams.builder()
              .text("Shipped")
              .networks(Network.X)
              .scheduledAt(ZonedDateTime.of(2030, 1, 1, 10, 0, 0, 0, ZoneOffset.ofHours(1)))
              .build());
      JsonNode body = api.seen.get(0).json;
      assertEquals("Shipped", body.get("text").asText());
      assertEquals("[\"x\"]", body.get("networks").toString());
      assertEquals("2030-01-01T09:00:00Z", body.get("scheduledAt").asText());
      assertTrue(body.get("idempotencyKey").asText().matches("[0-9a-f-]{36}"), body.toString());
    }

    @Test
    void keepsAGivenIdempotencyKeyAndSendsThreadsOverridesAndTikTokOptions() {
      api.on("POST", "/api/v1/posts", reply(201, post()));
      client.posts().create(
          PostCreateParams.builder()
              .addPart("One", "med_1")
              .addPart("Two")
              .accounts("acc_x", "acc_tt")
              .postingTimeNext()
              .override(Network.LINKEDIN, "All in one")
              .tiktok("acc_tt", TikTokOptions.builder().privacy(TikTokPrivacy.SELF_ONLY).allowComment(true).build())
              .idempotencyKey("mine")
              .build());
      assertJson(
          "{\"accounts\":[\"acc_x\",\"acc_tt\"],\"postingTime\":\"next\",\"idempotencyKey\":\"mine\","
              + "\"parts\":[{\"text\":\"One\",\"mediaIds\":[\"med_1\"]},{\"text\":\"Two\"}],"
              + "\"overrides\":{\"linkedin\":[{\"text\":\"All in one\"}]},"
              + "\"tiktok\":{\"acc_tt\":{\"privacy\":\"SELF_ONLY\",\"allowComment\":true,\"allowDuet\":false,\"allowStitch\":false,"
              + "\"ownBrand\":false,\"brandedContent\":false,\"aiGenerated\":false,\"consent\":true}}}",
          api.seen.get(0).json);
    }

    @Test
    void sendsNullToPostEverywhereByDefault() {
      api.on("PATCH", "/api/v1/settings", reply(Map.of("timezone", "UTC")));
      client.settings().update(SettingsUpdateParams.builder().defaultNetworksAll().build());
      assertJson("{\"defaultNetworks\":null}", api.seen.get(0).json);
    }

    @Test
    void reportsAnAnswerMissingItsListAsASocialMCPException() {
      api.on("GET", "/api/v1/accounts", reply(Map.of("surprise", true)));
      api.on("GET", "/api/v1/networks", (s, ex) -> FakeApi.sendText(ex, 200, "{\"networks\":null}"));
      SocialMCPException e = assertThrows(SocialMCPException.class, () -> client.accounts().list());
      assertTrue(e.getMessage().contains("\"accounts\""), e.getMessage());
      assertThrows(SocialMCPException.class, () -> client.networks().list());
    }

    @Test
    void sendsAnEmptyListOfAccountsOrNetworksAsIsSoItIsNeverReadAsEverywhere() {
      api.on("POST", "/api/v1/posts", reply(422, error("invalid_request", "accounts: at least one")), 2);
      api.on("PUT", "/api/v1/posting-times", reply(422, error("invalid_request", "accounts: at least one")));
      List<String> none = List.of();
      assertThrows(UnprocessableEntityException.class, () -> client.posts().create(PostCreateParams.builder().text("Hi").accounts(none).build()));
      assertThrows(
          UnprocessableEntityException.class, () -> client.posts().create(PostCreateParams.builder().text("Hi").networks(List.<Network>of()).build()));
      assertThrows(UnprocessableEntityException.class, () -> client.postingTimes().set(PostingTimesSetParams.builder().accounts(none).build()));
      assertEquals("[]", api.seen.get(0).json.get("accounts").toString());
      assertEquals("[]", api.seen.get(1).json.get("networks").toString());
      assertJson("{\"times\":[],\"accounts\":[]}", api.seen.get(2).json);

      // Left unset, they are left out: the API's default (your default networks, every account) applies.
      api.on("POST", "/api/v1/posts", reply(201, post()));
      client.posts().create(PostCreateParams.builder().text("Hi").build());
      assertFalse(api.seen.get(3).json.has("accounts"));
      assertFalse(api.seen.get(3).json.has("networks"));
    }

    @Test
    void readsResponsesIntoTypedObjectsAndKeepsUnknownFields() {
      Map<String, Object> target = new java.util.LinkedHashMap<>();
      target.put("id", "tgt_1");
      target.put("accountId", "acc_1");
      target.put("network", "x");
      target.put("account", "ada");
      target.put("status", "published");
      target.put("parts", List.of(Map.of("text", "hello")));
      target.put("url", "https://x.com/ada/status/1");
      target.put("partsPublished", 1);
      target.put("error", null);
      target.put("attempts", 1);
      target.put("nextAttemptAt", null);
      target.put("publishedAt", "2030-01-01T09:00:05.123Z");
      api.on(
          "GET",
          "/api/v1/posts/pst_1",
          reply(post("status", "published", "slotAt", "2030-01-01T09:00:00.000Z", "createdVia", "carrier-pigeon", "targets", List.of(target), "brandNew", Map.of("a", 1))));
      Post p = client.posts().get("pst_1");
      assertEquals(PostStatus.PUBLISHED, p.getStatus());
      assertEquals(Instant.parse("2030-01-01T09:00:00Z"), p.getScheduledAt());
      assertEquals(Instant.parse("2030-01-01T09:00:00Z"), p.getSlotAt().orElseThrow());
      assertFalse(p.getPublishedAt().isPresent());
      assertEquals(com.getsocialmcp.models.CreatedVia.UNKNOWN, p.getCreatedVia());
      assertEquals(Map.of("a", 1), p.getAdditionalProperties().get("brandNew"));
      assertEquals("hello", p.getParts().get(0).getText());
      assertEquals(List.of(), p.getParts().get(0).getMediaIds());
      assertEquals(TargetStatus.PUBLISHED, p.getTargets().get(0).getStatus());
      assertEquals("https://x.com/ada/status/1", p.getTargets().get(0).getUrl().orElseThrow());
      assertEquals(Instant.parse("2030-01-01T09:00:05.123Z"), p.getTargets().get(0).getPublishedAt().orElseThrow());
      assertFalse(p.getTargets().get(0).getError().isPresent());
    }

    @Test
    void readsAccountsWithNullsAsEmptyOptionals() {
      Map<String, Object> acc = new java.util.LinkedHashMap<>();
      acc.put("id", "acc_1");
      acc.put("network", "x");
      acc.put("username", "ada");
      acc.put("displayName", null);
      acc.put("avatarUrl", null);
      acc.put("status", "active");
      acc.put("tokenExpiresAt", null);
      acc.put("connectedAt", "2026-12-01T07:18:40.419Z");
      acc.put("x", Map.of("longPosts", "auto", "allowsLongPosts", false));
      acc.put("postingTimes", null);
      api.on("GET", "/api/v1/accounts", reply(Map.of("accounts", List.of(acc))));
      Account a = client.accounts().list().get(0);
      assertEquals("ada", a.getUsername().orElseThrow());
      assertFalse(a.getDisplayName().isPresent());
      assertFalse(a.getPostingTimes().isPresent());
      assertEquals(XLongPosts.AUTO, a.getX().orElseThrow().getLongPosts());
      assertEquals(false, a.getX().orElseThrow().getAllowsLongPosts().orElseThrow());
      assertEquals(Instant.parse("2026-12-01T07:18:40.419Z"), a.getConnectedAt());
    }

    @Test
    void listsOnePageAndListAllFollowsNextCursor() {
      api.on(
          "GET",
          "/api/v1/posts",
          (s, ex) -> {
            Map<String, Object> page = new java.util.LinkedHashMap<>();
            if (s.query.contains("cursor=c2")) {
              page.put("posts", List.of(post("id", "c")));
              page.put("nextCursor", null);
            } else {
              page.put("posts", List.of(post("id", "a"), post("id", "b")));
              page.put("nextCursor", "c2");
            }
            FakeApi.send(ex, 200, page);
          });

      PostListParams params = PostListParams.builder().status(PostStatus.FAILED, PostStatus.MISSED).limit(2).build();
      com.getsocialmcp.models.PostPage first = client.posts().list(params);
      assertEquals("c2", first.getNextCursor().orElseThrow());
      assertTrue(first.hasNextPage());

      List<String> ids = new ArrayList<>();
      for (Post p : client.posts().listAll(params)) ids.add(p.getId());
      assertEquals(List.of("a", "b", "c"), ids);
      assertEquals(
          List.of("status=failed%2Cmissed&limit=2", "status=failed%2Cmissed&limit=2", "status=failed%2Cmissed&limit=2&cursor=c2"),
          api.seen.stream().map(s -> s.query).collect(Collectors.toList()));

      assertEquals(List.of("a", "b", "c"), client.posts().listAll(params).stream().map(Post::getId).collect(Collectors.toList()));
      api.seen.clear();
      assertEquals(List.of("a"), client.posts().listAll(params).stream().limit(1).map(Post::getId).collect(Collectors.toList()));
      assertEquals(1, api.seen.size(), "a stream fetches pages only as needed");
    }

    @Test
    void listsPostsChangedSinceATimeAndListAllKeepsTheFilterOnEveryPage() {
      api.on(
          "GET",
          "/api/v1/posts",
          (s, ex) -> {
            Map<String, Object> page = new java.util.LinkedHashMap<>();
            boolean second = s.query.contains("cursor=c2");
            page.put("posts", List.of(post("id", second ? "b" : "a", "updatedAt", second ? "2030-01-01T09:45:00.000Z" : "2030-01-01T09:30:00.000Z")));
            page.put("nextCursor", second ? null : "c2");
            FakeApi.send(ex, 200, page);
          });

      PostListParams params =
          PostListParams.builder().updatedSince(java.time.OffsetDateTime.of(2030, 1, 1, 10, 0, 0, 0, ZoneOffset.ofHours(1))).limit(1).build();
      List<Post> posts = client.posts().listAll(params).stream().collect(Collectors.toList());
      assertEquals(List.of("a", "b"), posts.stream().map(Post::getId).collect(Collectors.toList()));
      assertEquals(Instant.parse("2030-01-01T09:30:00Z"), posts.get(0).getUpdatedAt());
      assertEquals(
          List.of("updatedSince=2030-01-01T09%3A00%3A00Z&limit=1", "updatedSince=2030-01-01T09%3A00%3A00Z&limit=1&cursor=c2"),
          api.seen.stream().map(s -> s.query).collect(Collectors.toList()));

      api.seen.clear();
      client.posts().list(PostListParams.builder().updatedSince(Instant.parse("2030-01-01T09:00:00.250Z")).build());
      client.posts().list(PostListParams.builder().updatedSince("2030-01-01T09:00:00Z").build());
      assertEquals(
          List.of("updatedSince=2030-01-01T09%3A00%3A00.250Z", "updatedSince=2030-01-01T09%3A00%3A00Z"),
          api.seen.stream().map(s -> s.query).collect(Collectors.toList()));
    }

    @Test
    void stopsPagingOnAnEmptyNextCursor() {
      api.on(
          "GET",
          "/api/v1/posts",
          (s, ex) -> {
            Map<String, Object> page = new java.util.LinkedHashMap<>();
            boolean again = s.query != null && s.query.contains("cursor=");
            page.put("posts", List.of(post("id", again ? "asked-again" : "a")));
            page.put("nextCursor", again ? null : "");
            FakeApi.send(ex, 200, page);
          });
      com.getsocialmcp.models.PostPage page = client.posts().list();
      assertFalse(page.hasNextPage());
      assertFalse(page.getNextCursor().isPresent());
      api.seen.clear();
      assertEquals(List.of("a"), client.posts().listAll().stream().map(Post::getId).collect(Collectors.toList()));
      assertEquals(1, api.seen.size());
    }

    @Test
    void readsPostsMadeWithTheCliN8nAndMake() {
      api.on(
          "GET",
          "/api/v1/posts",
          reply(Map.of("posts", List.of(post("createdVia", "cli"), post("createdVia", "n8n"), post("createdVia", "make")))));
      assertEquals(
          List.of(com.getsocialmcp.models.CreatedVia.CLI, com.getsocialmcp.models.CreatedVia.N8N, com.getsocialmcp.models.CreatedVia.MAKE),
          client.posts().list().getPosts().stream().map(Post::getCreatedVia).collect(Collectors.toList()));
    }

    @Test
    void partsAreImmutableValues() {
      Part p = Part.of("Hi", "med_1");
      assertThrows(UnsupportedOperationException.class, () -> p.getMediaIds().add("x"));
    }
  }

  @Nested
  class Errors {
    @Test
    void turnsErrorBodiesIntoTypedExceptionsWithCodeMessageAndDetails() {
      api.on(
          "POST",
          "/api/v1/posts",
          reply(422, Map.of("error", Map.of("code", "too_long", "message", "Too long for X (312/280).", "details", Map.of("network", "x", "length", 312)))));
      UnprocessableEntityException e =
          assertThrows(
              UnprocessableEntityException.class,
              () -> client.posts().create(PostCreateParams.builder().text("x".repeat(312)).build()));
      assertEquals(422, e.getStatus());
      assertEquals("too_long", e.getCode());
      assertEquals("Too long for X (312/280).", e.getMessage());
      assertEquals(Map.of("network", "x", "length", 312), e.getDetails());
      assertEquals("application/json", e.getHeaders().firstValue("content-type").orElseThrow());
      assertEquals(1, api.seen.size());
    }

    @ParameterizedTest
    @CsvSource({
      "400, BadRequestException",
      "401, AuthenticationException",
      "403, PermissionDeniedException",
      "404, NotFoundException",
      "409, ConflictException",
      "410, GoneException",
      "413, PayloadTooLargeException",
      "415, UnsupportedMediaTypeException",
      "422, UnprocessableEntityException",
      "429, RateLimitException",
      "500, InternalServerException",
      "503, InternalServerException",
      "418, ApiException",
    })
    void mapsStatusesToExceptionClasses(int status, String className) {
      api.on("GET", "/api/v1/me", reply(status, error("some_code", "Nope")));
      ApiException e = assertThrows(ApiException.class, () -> client.me(RequestOptions.builder().maxRetries(0).build()));
      assertEquals(className, e.getClass().getSimpleName());
      assertEquals(status, e.getStatus());
      assertEquals("some_code", e.getCode());
      assertTrue(e instanceof SocialMCPException);
      assertTrue(e instanceof RuntimeException);
    }

    @Test
    void copesWithABodyThatIsNotJson() {
      api.on("GET", "/api/v1/posts/nope", (s, ex) -> FakeApi.sendText(ex, 404, "Not here"));
      NotFoundException e = assertThrows(NotFoundException.class, () -> client.posts().get("nope"));
      assertEquals("unknown", e.getCode());
      assertEquals("Not here", e.getMessage());
      assertEquals(Map.of(), e.getDetails());
    }

    @Test
    void aSuccessfulAnswerThatIsNotJsonIsASocialMCPExceptionAndIsNotRetried() {
      api.on("GET", "/api/v1/me", (s, ex) -> FakeApi.sendText(ex, 200, "<html>Sign in to the Wi-Fi</html>"));
      SocialMCPException e = assertThrows(SocialMCPException.class, () -> client.me());
      assertFalse(e instanceof ApiException, e.getClass().getName());
      assertEquals(1, api.seen.size());
    }

    @Test
    void keepsTheClassHierarchy() {
      assertTrue(ApiException.class.isAssignableFrom(RateLimitException.class));
      assertTrue(SocialMCPException.class.isAssignableFrom(ApiException.class));
      assertTrue(ApiConnectionException.class.isAssignableFrom(ApiTimeoutException.class));
      assertTrue(SocialMCPException.class.isAssignableFrom(ApiConnectionException.class));
      assertFalse(ApiException.class.isAssignableFrom(ApiConnectionException.class));
    }
  }

  @Nested
  class Retries {
    @Test
    void retries503AndHonoursRetryAfterSendingTheSameIdempotencyKey() {
      api.on("POST", "/api/v1/posts", reply(503, error("busy", "Busy"), "Retry-After", "0"), 1);
      api.on("POST", "/api/v1/posts", reply(201, post()));
      long started = System.nanoTime();
      CreatedPost p = client.posts().create(PostCreateParams.builder().text("Hi").build());
      assertEquals("pst_1", p.getId());
      assertTrue((System.nanoTime() - started) / 1_000_000 < 400, "Retry-After: 0 means no backoff");
      assertEquals(2, api.seen.size());
      assertEquals(api.seen.get(0).json.get("idempotencyKey"), api.seen.get(1).json.get("idempotencyKey"));
    }

    @Test
    void waitsAsLongAsRetryAfterSays() {
      api.on("GET", "/api/v1/me", reply(503, error("busy", "Busy"), "Retry-After", "1"), 1);
      api.on("GET", "/api/v1/me", reply(Map.of()));
      long started = System.nanoTime();
      client.me();
      assertTrue((System.nanoTime() - started) / 1_000_000 >= 950);
    }

    @Test
    void aRetryAfterThatIsNotAFiniteNumberFallsBackToBackoff() {
      api.on("GET", "/api/v1/me", reply(503, error("busy", "Busy"), "Retry-After", "NaN"), 1);
      api.on("GET", "/api/v1/me", reply(Map.of()));
      long started = System.nanoTime();
      client.me();
      long ms = (System.nanoTime() - started) / 1_000_000;
      assertTrue(ms >= 350, "waited the first backoff (375-500 ms), not 0: " + ms);
      assertEquals(2, api.seen.size());
    }

    @Test
    void readsRetryAfterAsSecondsOrAnHttpDateCappedAt60Seconds() {
      assertEquals(2000L, Transport.retryAfter(headers("2")));
      assertEquals(60_000L, Transport.retryAfter(headers("3600")));
      String inTenSeconds = DateTimeFormatter.RFC_1123_DATE_TIME.format(ZonedDateTime.now(ZoneOffset.UTC).plusSeconds(10));
      long ms = Transport.retryAfter(headers(inTenSeconds));
      assertTrue(ms > 8000 && ms <= 10_000, "was " + ms);
      assertNull(Transport.retryAfter(headers("soon")));
      assertNull(Transport.retryAfter(headers("NaN")));
      assertNull(Transport.retryAfter(headers("Infinity")));
      assertNull(Transport.retryAfter(headers("-Infinity")));
      for (int attempt = 0; attempt < 8; attempt++) {
        long b = Transport.backoff(attempt);
        double base = Math.min(500 * Math.pow(2, attempt), 8000);
        assertTrue(b >= base * 0.75 && b <= base, "attempt " + attempt + ": " + b);
      }
    }

    private HttpHeaders headers(String retryAfter) {
      return HttpHeaders.of(Map.of("retry-after", List.of(retryAfter)), (a, b) -> true);
    }

    @Test
    void givesUpAfterMaxRetriesWithTheLastError() {
      api.on("GET", "/api/v1/me", reply(500, error("internal", "Oops"), "Retry-After", "0"));
      assertThrows(InternalServerException.class, () -> client.me());
      assertEquals(3, api.seen.size());
    }

    @Test
    void neverRetries429() {
      api.on("POST", "/api/v1/posts", reply(429, error("daily_limit", "Limit")));
      assertThrows(RateLimitException.class, () -> client.posts().create(PostCreateParams.builder().text("Hi").build()));
      assertEquals(1, api.seen.size());
    }

    @Test
    void neverRetries422() {
      api.on("POST", "/api/v1/posts", reply(422, error("too_long", "Too long")));
      assertThrows(UnprocessableEntityException.class, () -> client.posts().create(PostCreateParams.builder().text("Hi").build()));
      assertEquals(1, api.seen.size());
    }

    @Test
    void retriesADroppedConnectionThenReportsIt() {
      api.on(
          "POST",
          "/api/v1/posts",
          (s, ex) -> {
            throw new IOException("drop the connection");
          });
      ApiConnectionException e =
          assertThrows(
              ApiConnectionException.class,
              () -> client.posts().create(PostCreateParams.builder().text("Hi").build(), RequestOptions.builder().maxRetries(1).build()));
      assertFalse(e instanceof ApiTimeoutException);
      assertEquals(2, api.seen.size());
      assertEquals(api.seen.get(0).json.get("idempotencyKey"), api.seen.get(1).json.get("idempotencyKey"));
    }

    @Test
    void timesOut() {
      api.on(
          "GET",
          "/api/v1/me",
          (s, ex) -> {
            try {
              Thread.sleep(2000);
            } catch (InterruptedException ignored) {
              Thread.currentThread().interrupt();
            }
          });
      ApiTimeoutException e =
          assertThrows(
              ApiTimeoutException.class,
              () -> client.me(RequestOptions.builder().timeout(Duration.ofMillis(100)).maxRetries(0).build()));
      assertInstanceOf(ApiConnectionException.class, e);
    }

    @Test
    void timesOutWhenTheAnswerStartsButItsBodyNeverFinishes() {
      // Headers arrive at once, then the body stalls. Before Java 26 the HttpClient's own request timeout
      // stopped at the headers, so this waited forever.
      api.on(
          "GET",
          "/api/v1/me",
          (s, ex) -> {
            ex.getResponseHeaders().set("Content-Type", "application/json");
            ex.sendResponseHeaders(200, 100);
            ex.getResponseBody().write("{\"user\":".getBytes(java.nio.charset.StandardCharsets.UTF_8));
            ex.getResponseBody().flush();
            try {
              Thread.sleep(5000);
            } catch (InterruptedException ignored) {
              Thread.currentThread().interrupt();
            }
          });
      long started = System.nanoTime();
      assertThrows(
          ApiTimeoutException.class, () -> client.me(RequestOptions.builder().timeout(Duration.ofMillis(300)).maxRetries(0).build()));
      assertTrue((System.nanoTime() - started) / 1_000_000 < 3000, "the timeout covers the whole answer");
    }
  }

  @Nested
  class Uploads {
    @TempDir Path dir;

    @Test
    void sendsAnImageAsMultipartWithAltText() throws IOException {
      api.on("POST", "/api/v1/media", reply(201, Map.of("id", "med_img", "mime", "image/png", "size", 4, "alt", "Logo")));
      Path file = dir.resolve("logo.png");
      Files.write(file, new byte[] {(byte) 0x89, 0x50, 0x4e, 0x47});
      Media media = client.media().upload(file, UploadOptions.alt("Logo"));
      assertEquals("med_img", media.getId());
      FakeApi.Seen s = api.seen.get(0);
      assertTrue(s.header("Content-Type").startsWith("multipart/form-data; boundary="), s.header("Content-Type"));
      String text = s.text();
      assertTrue(text.contains("name=\"file\"; filename=\"logo.png\""), text);
      assertTrue(text.contains("Content-Type: image/png"), text);
      assertTrue(text.contains("name=\"alt\""), text);
      assertTrue(text.contains("Logo"), text);
      assertTrue(text.contains("\u0089PNG"), text);
      assertEquals("Bearer smcp_test", s.header("Authorization"));
    }

    @Test
    void streamsAVideoFromDiskInPartsToTheUploadLinkWithoutTheApiKeyThenCompletes() throws IOException {
      int size = 25;
      byte[] bytes = new byte[size];
      for (int i = 0; i < size; i++) bytes[i] = (byte) i;
      Path file = dir.resolve("demo.mp4");
      Files.write(file, bytes);
      videoRoutes(size);

      Media media = client.media().upload(file, UploadOptions.alt("Demo"));
      assertEquals("med_vid", media.getId());
      assertVideoFlow(bytes);
    }

    @Test
    void sendsAVideoFromMemoryInParts() {
      int size = 25;
      byte[] bytes = new byte[size];
      for (int i = 0; i < size; i++) bytes[i] = (byte) (100 + i);
      videoRoutes(size);
      Media media = client.media().upload(bytes, UploadOptions.builder().filename("demo.mov").alt("Demo").build());
      assertEquals("med_vid", media.getId());
      assertVideoFlow(bytes);
    }

    private void videoRoutes(int size) {
      api.on(
          "POST",
          "/api/v1/uploads",
          reply(201, Map.of("id", "upl_1", "mediaId", "med_vid", "size", size, "partSize", 10, "parts", 3, "uploadUrl", api.origin + "/u/upl_1", "expiresAt", "2030-01-01T00:00:00Z")));
      api.on("PUT", "/u/upl_1/parts/2", reply(503, error("busy", "Busy"), "Retry-After", "0"), 1);
      api.on("PUT", "/u/upl_1/parts/\\d", reply(Map.of("ok", true)));
      api.on("POST", "/u/upl_1/complete", reply(Map.of("id", "med_vid", "mime", "video/mp4", "size", size, "alt", "Demo")));
    }

    private void assertVideoFlow(byte[] bytes) {
      assertEquals("POST /api/v1/uploads", api.seen.get(0).call());
      assertJson("{\"size\":" + bytes.length + ",\"alt\":\"Demo\"}", api.seen.get(0).json);
      List<FakeApi.Seen> parts = api.requests("PUT");
      assertEquals(
          List.of("/u/upl_1/parts/1", "/u/upl_1/parts/2", "/u/upl_1/parts/2", "/u/upl_1/parts/3"),
          parts.stream().map(p -> p.path).collect(Collectors.toList()));
      for (FakeApi.Seen p : parts) {
        assertNull(p.header("Authorization"));
        assertNull(p.header("X-SocialMCP-Client"));
        assertEquals("application/octet-stream", p.header("Content-Type"));
      }
      assertArrayEquals(Arrays.copyOfRange(bytes, 0, 10), parts.get(0).body);
      assertArrayEquals(Arrays.copyOfRange(bytes, 10, 20), parts.get(1).body);
      assertArrayEquals(Arrays.copyOfRange(bytes, 10, 20), parts.get(2).body);
      assertArrayEquals(Arrays.copyOfRange(bytes, 20, 25), parts.get(3).body);
      FakeApi.Seen complete = api.seen.get(api.seen.size() - 1);
      assertEquals("POST /u/upl_1/complete", complete.call());
      assertNull(complete.header("Authorization"));
    }

    @Test
    void sendsAVideoFromAStreamInPartsAndAnImageFromAStreamAsMultipart() throws IOException {
      int size = 25;
      byte[] bytes = new byte[size];
      for (int i = 0; i < size; i++) bytes[i] = (byte) (50 + i);
      videoRoutes(size);
      Path tmp = Path.of(System.getProperty("java.io.tmpdir"));
      List<Path> before = spooled(tmp);
      java.io.InputStream in = new java.io.ByteArrayInputStream(bytes);
      Media media = client.media().upload(in, UploadOptions.builder().filename("demo.mp4").alt("Demo").build());
      assertEquals("med_vid", media.getId());
      assertVideoFlow(bytes); // part 2 is retried with the same bytes
      assertEquals(before, spooled(tmp), "the temporary copy is deleted");

      api.on("POST", "/api/v1/media", reply(201, Map.of("id", "med_img", "mime", "image/png", "size", 4)));
      byte[] png = {(byte) 0x89, 0x50, 0x4e, 0x47};
      assertEquals("med_img", client.media().upload(new java.io.ByteArrayInputStream(png), UploadOptions.builder().filename("logo.png").build()).getId());
      FakeApi.Seen s = api.requests("POST").get(api.requests("POST").size() - 1);
      assertTrue(s.header("Content-Type").startsWith("multipart/form-data"), s.header("Content-Type"));
      assertTrue(s.text().contains("filename=\"logo.png\""), s.text());

      SocialMCPException empty =
          assertThrows(
              SocialMCPException.class,
              () -> client.media().upload(new java.io.ByteArrayInputStream(new byte[0]), UploadOptions.builder().filename("none.mp4").build()));
      assertTrue(empty.getMessage().contains("none.mp4 is empty"), empty.getMessage());
      assertEquals(before, spooled(tmp));
    }

    private List<Path> spooled(Path tmp) throws IOException {
      try (java.util.stream.Stream<Path> files = Files.list(tmp)) {
        return files.filter(f -> f.getFileName().toString().startsWith("socialmcp-")).sorted().collect(Collectors.toList());
      }
    }

    @Test
    void refusesAnEmptyFileBeforeSendingAnything() throws IOException {
      Path video = dir.resolve("empty.mp4");
      Files.write(video, new byte[0]);
      SocialMCPException e = assertThrows(SocialMCPException.class, () -> client.media().upload(video));
      assertTrue(e.getMessage().contains("empty.mp4 is empty"), e.getMessage());
      SocialMCPException fromMemory =
          assertThrows(SocialMCPException.class, () -> client.media().upload(new byte[0], UploadOptions.builder().filename("dot.png").build()));
      assertTrue(fromMemory.getMessage().contains("dot.png is empty"), fromMemory.getMessage());
      assertTrue(api.seen.isEmpty(), "nothing was sent");
    }

    @Test
    void aGenericContentTypeFallsBackToTheFileExtension() {
      int size = 25;
      byte[] bytes = new byte[size];
      for (int i = 0; i < size; i++) bytes[i] = (byte) (200 + i);
      videoRoutes(size);
      Media video =
          client.media().upload(bytes, UploadOptions.builder().filename("demo.mp4").contentType("application/octet-stream").alt("Demo").build());
      assertEquals("med_vid", video.getId());
      assertVideoFlow(bytes);

      api.seen.clear();
      api.on("POST", "/api/v1/media", reply(201, Map.of("id", "med_img", "mime", "image/png", "size", 4)));
      byte[] png = {(byte) 0x89, 0x50, 0x4e, 0x47};
      client.media().upload(png, UploadOptions.builder().filename("logo.png").contentType("binary/octet-stream").build());
      assertTrue(api.seen.get(0).text().contains("Content-Type: image/png"), api.seen.get(0).text());

      // An explicit video type means a video, whatever the name.
      api.seen.clear();
      client.media().upload(bytes, UploadOptions.builder().filename("clip.bin").contentType("Video/MP4").alt("Demo").build());
      assertEquals(
          List.of("POST /api/v1/uploads", "PUT /u/upl_1/parts/1", "PUT /u/upl_1/parts/2", "PUT /u/upl_1/parts/3", "POST /u/upl_1/complete"),
          api.seen.stream().map(FakeApi.Seen::call).collect(Collectors.toList()));
    }

    @Test
    void refusesAnUploadLinkThatDoesNotFitTheFileBeforeSendingAnyPart() {
      byte[] bytes = new byte[25];
      List<Map<String, Object>> badLinks =
          List.of(
              Map.of("size", 24, "partSize", 10, "parts", 3),
              Map.of("size", 25, "partSize", 10, "parts", 2),
              Map.of("size", 25, "partSize", 0, "parts", 3));
      for (Map<String, Object> bad : badLinks) {
        Map<String, Object> link = new java.util.LinkedHashMap<>(bad);
        link.put("id", "upl_1");
        link.put("mediaId", "med_vid");
        link.put("uploadUrl", api.origin + "/u/upl_1");
        link.put("expiresAt", "2030-01-01T00:00:00Z");
        api.on("POST", "/api/v1/uploads", reply(201, link), 1);
        SocialMCPException e =
            assertThrows(SocialMCPException.class, () -> client.media().upload(bytes, UploadOptions.builder().filename("demo.mp4").build()));
        assertFalse(e instanceof ApiException, e.toString());
        assertTrue(e.getMessage().contains("doesn't fit this file (25 bytes)"), e.getMessage());
      }
      assertTrue(api.requests("PUT").isEmpty());
      assertEquals(List.of("/api/v1/uploads", "/api/v1/uploads", "/api/v1/uploads"), api.requests("POST").stream().map(r -> r.path).collect(Collectors.toList()));
    }

    @Test
    void givesEachVideoPartTenMinutesUnlessTheUploadSetsATimeout() {
      FakeApi.Handler slow =
          (s, ex) -> {
            try {
              Thread.sleep(800);
            } catch (InterruptedException ignored) {
              Thread.currentThread().interrupt();
            }
            FakeApi.send(ex, 200, Map.of("id", "med_vid", "mime", "video/mp4", "size", 5));
          };
      api.on(
          "POST",
          "/api/v1/uploads",
          reply(201, Map.of("id", "upl_1", "mediaId", "med_vid", "size", 5, "partSize", 10, "parts", 1, "uploadUrl", api.origin + "/u/upl_1", "expiresAt", "2030-01-01T00:00:00Z")));
      api.on("PUT", "/u/upl_1/parts/1", slow);
      api.on("POST", "/u/upl_1/complete", slow);
      SocialMCPClient quick = SocialMCPClient.builder().apiKey("k").baseUrl(api.url).timeout(Duration.ofMillis(300)).maxRetries(0).build();
      byte[] bytes = {1, 2, 3, 4, 5};

      // The client's 300 ms is for API calls; a part on a slow connection gets 10 minutes.
      assertEquals("med_vid", quick.media().upload(bytes, UploadOptions.builder().filename("demo.mp4").build()).getId());

      // A timeout set for this upload is kept as it is.
      UploadOptions strict =
          UploadOptions.builder().filename("demo.mp4").requestOptions(RequestOptions.builder().timeout(Duration.ofMillis(300)).build()).build();
      assertThrows(ApiTimeoutException.class, () -> quick.media().upload(bytes, strict));
    }

    @Test
    void anUploadLinkNeverShowsAsText() {
      api.on(
          "POST",
          "/api/v1/uploads",
          reply(201, Map.of("id", "upl_1", "mediaId", "med_vid", "size", 5, "partSize", 10, "parts", 1, "uploadUrl", "https://up.example/secret-link", "expiresAt", "2030-01-01T00:00:00Z")));
      com.getsocialmcp.models.Upload up = client.uploads().create(com.getsocialmcp.models.UploadCreateParams.builder().size(5).build());
      assertEquals("https://up.example/secret-link", up.getUploadUrl());
      assertFalse(up.toString().contains("secret-link"), up.toString());
    }

    @Test
    void sendsAnImageOver5MbThroughTheUploadLink() throws IOException {
      int size = 5 * 1024 * 1024 + 1;
      api.on(
          "POST",
          "/api/v1/uploads",
          (s, ex) ->
              FakeApi.send(ex, 201, Map.of("id", "upl_2", "mediaId", "med_big", "size", s.json.get("size").asLong(), "partSize", 8 * 1024 * 1024, "parts", 1, "uploadUrl", api.origin + "/u/upl_2", "expiresAt", "2030-01-01T00:00:00Z")));
      api.on("PUT", "/u/upl_2/parts/1", reply(Map.of()));
      api.on("POST", "/u/upl_2/complete", reply(Map.of("id", "med_big", "mime", "image/png", "size", size)));
      Path file = dir.resolve("big.png");
      Files.write(file, new byte[size]);
      assertEquals("med_big", client.media().upload(file).getId());
      assertEquals(size, api.requests("PUT").get(0).body.length);
    }
  }

  static void assertJson(String expected, JsonNode actual) {
    try {
      assertEquals(FakeApi.JSON.readTree(expected), actual);
    } catch (IOException e) {
      throw new AssertionError(e);
    }
  }
}
