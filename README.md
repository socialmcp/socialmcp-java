# SocialMCP Java SDK

[![Maven Central](https://img.shields.io/maven-central/v/com.getsocialmcp/socialmcp-java.svg)](https://central.sonatype.com/artifact/com.getsocialmcp/socialmcp-java)
[![CI](https://github.com/socialmcp/socialmcp-java/actions/workflows/ci.yml/badge.svg)](https://github.com/socialmcp/socialmcp-java/actions/workflows/ci.yml)

Post and schedule to X (Twitter), LinkedIn and more from Java or Kotlin. Write the post once; [SocialMCP](https://getsocialmcp.com) checks it fits every network, threads it where it can, and puts it on your calendar, where you can see and edit it before it goes out.

- Java 11+, built on `java.net.http`, one dependency (Jackson)
- Typed builders and immutable responses that keep working when the API adds fields
- Safe retries: a post is never sent twice
- Large videos stream straight from disk
- Comfortable from Kotlin

## Install

Gradle (Kotlin DSL):

```kotlin
implementation("com.getsocialmcp:socialmcp-java:0.1.0")
```

Maven:

```xml
<dependency>
  <groupId>com.getsocialmcp</groupId>
  <artifactId>socialmcp-java</artifactId>
  <version>0.1.0</version>
</dependency>
```

## Get an API key

Sign up at [getsocialmcp.com](https://getsocialmcp.com) (start free, no card needed), connect your accounts, then create a key under [Settings → Developers](https://getsocialmcp.com/app/settings?section=developers).

```bash
export SOCIALMCP_API_KEY=smcp_...
```

## Post now

```java
import com.getsocialmcp.SocialMCPClient;
import com.getsocialmcp.models.*;

SocialMCPClient client = SocialMCPClient.fromEnv(); // reads SOCIALMCP_API_KEY

CreatedPost post = client.posts().create(PostCreateParams.builder()
    .text("Shipped dark mode today 🌙")
    .networks(Network.X, Network.LINKEDIN)
    .build());

for (Target t : post.getTargets()) System.out.println(t.getNetwork() + ": " + t.getStatus());
```

Make one client and share it: it is thread-safe.

## Examples

### A thread

On X, Bluesky and Threads each part is its own post in a chain. On LinkedIn the parts are joined into one post (you can change that in Settings).

```java
client.posts().create(PostCreateParams.builder()
    .addPart("We rebuilt our editor from scratch. Here is what we learned 🧵")
    .addPart("1. Start with the undo stack, not the toolbar.")
    .addPart("2. Measure typing latency on the slowest laptop you can find.")
    .build());
```

### Schedule it

```java
client.posts().create(PostCreateParams.builder()
    .text("Our Black Friday sale starts now")
    .scheduledAt(Instant.parse("2026-11-27T09:00:00Z")) // or an OffsetDateTime, ZonedDateTime or ISO string
    .build());
```

### Put it in your next posting slot

Set the times you like to post once, and new posts fill the next free slot, like a queue.

```java
client.postingTimes().set(PostingTimesSetParams.builder()
    .addTime("09:00", Weekday.MON, Weekday.TUE, Weekday.WED, Weekday.THU, Weekday.FRI)
    .build());

CreatedPost post = client.posts().create(PostCreateParams.builder()
    .text("Tip of the day: …")
    .postingTimeNext()
    .build());
System.out.println(post.getScheduledAt());
```

### Images and videos

```java
Media image = client.media().upload(Path.of("screenshot.png"), UploadOptions.alt("The new dashboard in dark mode"));
Media video = client.media().upload(Path.of("demo.mp4"), UploadOptions.alt("A 30-second tour")); // up to 1 GB

client.posts().create(PostCreateParams.builder()
    .parts(Part.of("Dark mode is here", image.getId()))
    .build());

// Or from a link (Dropbox and Google Drive share links work too):
Media fromLink = client.media().create(MediaCreateParams.builder().url("https://example.com/launch.mp4").build());
```

`media().upload` takes a `Path`, a `byte[]` or an `InputStream` (for bytes or a stream, set `UploadOptions.builder().filename("demo.mp4")` so the type is known). Videos go up in parts read from disk as they're sent, and a part that fails is sent again. A stream is first copied to a temporary file (deleted afterwards), so even a 1 GB upload from a web request never sits in memory; the stream isn't closed for you.

```java
try (InputStream in = request.getInputStream()) {
  Media video = client.media().upload(in, UploadOptions.builder().filename("demo.mp4").alt("A 30-second tour").build());
}
```

### A different version for each network

```java
client.posts().create(PostCreateParams.builder()
    .text("v2.0 is out: faster sync, offline mode and a new API.")
    .override(Network.LINKEDIN, "Today we released v2.0. Three things our customers asked for most: …")
    .build());
```

### List posts

```java
// One page
PostPage page = client.posts().list(PostListParams.builder().status(PostStatus.SCHEDULED).limit(50).build());
page.getNextCursor(); // Optional<String>

// Every page, fetched as you go
for (Post post : client.posts().listAll(PostListParams.builder().status(PostStatus.FAILED, PostStatus.MISSED).build())) {
  client.posts().retry(post.getId());
}

// Or as a Stream
List<String> ids = client.posts().listAll().stream().limit(200).map(Post::getId).collect(Collectors.toList());

// Catch every post that published or failed since you last checked (oldest change first)
for (Post post : client.posts().listAll(PostListParams.builder().updatedSince(lastChecked).build())) {
  System.out.println(post.getId() + ": " + post.getStatus());
  lastChecked = post.getUpdatedAt();
}
```

### Edit, cancel, delete

```java
client.posts().update(post.getId(), PostUpdateParams.builder()
    .text("Fixed a typo")
    .scheduledAt("2026-12-01T10:00:00Z")
    .build());
client.posts().cancel(post.getId());
client.posts().delete(post.getId(), PostDeleteParams.builder().fromNetworks(true).build()); // also removes it from X, LinkedIn…
```

### Accounts, networks and settings

```java
List<Account> accounts = client.accounts().list();
List<NetworkInfo> networks = client.networks().list(); // character limits, threads, images per post
Me me = client.me(); // you, your plan and what you've used this month
client.settings().update(SettingsUpdateParams.builder().timezone("Europe/Berlin").build());

// A link that opens the dashboard to connect another account
Link link = client.accounts().connect(Network.LINKEDIN);
```

Responses are immutable. Values the API may leave out come back as `Optional` (`post.getPublishedAt()`), lists are never null, enums have an `UNKNOWN` constant for values added later, and fields this version doesn't know yet are in `getAdditionalProperties()`.

## Kotlin

Everything works from Kotlin as is: getters read as properties, and `Optional`s turn into nullable values with `getOrNull()`.

```kotlin
import com.getsocialmcp.SocialMCPClient
import com.getsocialmcp.models.*
import kotlin.jvm.optionals.getOrNull

val client = SocialMCPClient.fromEnv()

val post = client.posts().create(
    PostCreateParams.builder()
        .text("Shipped dark mode today 🌙")
        .networks(Network.X, Network.LINKEDIN)
        .build()
)
post.targets.forEach { println("${it.network}: ${it.status} ${it.url.getOrNull() ?: ""}") }

for (p in client.posts().listAll()) println(p.id)
```

## Errors

Every exception is an unchecked `SocialMCPException`. When the API says no, you get an `ApiException` with a stable `code` to branch on:

```java
try {
  client.posts().create(PostCreateParams.builder().text(longText).networks(Network.X).build());
} catch (RateLimitException e) {
  // A posting limit: the daily limit, or another post on that account too close in time
} catch (ApiException e) {
  if (e.getCode().equals("too_long")) {
    System.out.println(e.getMessage() + " " + e.getDetails()); // "Too long for X (312/280)." {network=x, …}
  } else {
    throw e;
  }
}
```

| Status | Exception |
|---|---|
| 400 | `BadRequestException` |
| 401 | `AuthenticationException` |
| 403 | `PermissionDeniedException` |
| 404 | `NotFoundException` |
| 409 | `ConflictException` |
| 410 | `GoneException` |
| 413 | `PayloadTooLargeException` |
| 415 | `UnsupportedMediaTypeException` |
| 422 | `UnprocessableEntityException` |
| 429 | `RateLimitException` |
| 5xx | `InternalServerException` |
| no answer | `ApiConnectionException`, `ApiTimeoutException` |

All in `com.getsocialmcp.errors`. `ApiException` also has `getStatus()` and the response `getHeaders()`.

## Retries

Network errors, timeouts and 5xx answers are retried twice with backoff (honouring `Retry-After`). `posts().create` sends an idempotency key, so a retry never posts twice; set your own with `.idempotencyKey(...)` to make your own retries safe too. Posting limits (429) are not retried.

## Configuration

```java
SocialMCPClient client = SocialMCPClient.builder()
    .apiKey("smcp_...")                         // default: SOCIALMCP_API_KEY
    .baseUrl("https://getsocialmcp.com/api/v1") // default: SOCIALMCP_BASE_URL, then this
    .timeout(Duration.ofSeconds(60))
    .maxRetries(2)
    .httpClient(HttpClient.newBuilder().proxy(ProxySelector.getDefault()).build()) // optional
    .build();

// Per request
client.posts().list(params, RequestOptions.builder().timeout(Duration.ofSeconds(5)).maxRetries(0).build());
```

## Common questions

**Do I need my own X or LinkedIn developer app?**
No. You connect your accounts in [SocialMCP](https://getsocialmcp.com) once, with each network's normal sign-in, and the SDK posts to all of them with one SocialMCP API key. No developer accounts, app reviews or tokens to refresh.

**Which networks can I post to?**
X (Twitter), LinkedIn and Bluesky today, with more on the way. The API's networks list gives each one's character limit, thread support and images per post.

**What if a post is too long for one network?**
SocialMCP checks every part against each network's limits before it accepts the post, and the error says which network and part, and by how much. A post written in parts goes out as a thread where the network has threads, and as one post where it doesn't.

**Can I see or change a post before it goes out?**
Yes. Scheduled posts appear on your SocialMCP calendar, where you can edit, reschedule or cancel them, and the SDK can do the same from your code.

**Is it free?**
You can start free, no card needed. Paid plans are on the [pricing page](https://getsocialmcp.com/pricing).

**Can an AI agent post for me instead?**
Yes. Claude, ChatGPT, Cursor and other agents connect to the same account through the [SocialMCP MCP server](https://getsocialmcp.com/docs/mcp), so posts from your agent and from your code land on one calendar.

## Also available

[Node.js](https://github.com/socialmcp/socialmcp-node) · [Python](https://github.com/socialmcp/socialmcp-python) · [Go](https://github.com/socialmcp/socialmcp-go) · [PHP](https://github.com/socialmcp/socialmcp-php) · [Ruby](https://github.com/socialmcp/socialmcp-ruby) · [.NET](https://github.com/socialmcp/socialmcp-dotnet) · [Rust](https://github.com/socialmcp/socialmcp-rust) · [CLI](https://github.com/socialmcp/socialmcp-cli) · [n8n](https://github.com/socialmcp/n8n-nodes-socialmcp) · [Make](https://github.com/socialmcp/socialmcp-make) · [MCP server for AI agents](https://getsocialmcp.com/docs/mcp)

## Development

Built with Maven. `mvn verify` runs the unit tests against a local fake server. To also run the live tests against a SocialMCP API (they schedule posts 30 days out and delete them, nothing is published):

```bash
SOCIALMCP_TEST_API_KEY=smcp_... SOCIALMCP_TEST_BASE_URL=http://localhost:8787/api/v1 mvn verify
```

## Links

- [SocialMCP website](https://getsocialmcp.com)
- [API reference](https://getsocialmcp.com/docs/api)
- [Changelog](CHANGELOG.md)

## License

MIT
