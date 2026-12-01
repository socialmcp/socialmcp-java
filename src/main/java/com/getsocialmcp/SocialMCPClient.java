package com.getsocialmcp;

import com.getsocialmcp.errors.SocialMCPException;
import com.getsocialmcp.models.Me;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

/**
 * The SocialMCP API client. Thread-safe: make one and share it.
 *
 * <pre>{@code
 * SocialMCPClient client = SocialMCPClient.fromEnv(); // reads SOCIALMCP_API_KEY
 *
 * CreatedPost post = client.posts().create(PostCreateParams.builder()
 *     .text("Shipped dark mode today")
 *     .networks(Network.X, Network.LINKEDIN)
 *     .build());
 * }</pre>
 */
public final class SocialMCPClient {
  /** This library's version. */
  public static final String VERSION = "0.1.0";

  /** The production API. */
  public static final String DEFAULT_BASE_URL = "https://getsocialmcp.com/api/v1";

  static final String KEYS_URL = "https://getsocialmcp.com/app/settings?section=developers";

  private final Transport transport;
  private final NetworkService networks;
  private final SettingsService settings;
  private final AccountService accounts;
  private final PostingTimeService postingTimes;
  private final LoginLinkService loginLinks;
  private final PostService posts;
  private final MediaService media;
  private final UploadService uploads;

  private SocialMCPClient(Transport transport) {
    this.transport = transport;
    this.networks = new NetworkService(transport);
    this.settings = new SettingsService(transport);
    this.accounts = new AccountService(transport);
    this.postingTimes = new PostingTimeService(transport);
    this.loginLinks = new LoginLinkService(transport);
    this.posts = new PostService(transport);
    this.uploads = new UploadService(transport);
    this.media = new MediaService(transport, uploads);
  }

  public static Builder builder() {
    return new Builder();
  }

  /** A client configured from {@code SOCIALMCP_API_KEY} (and {@code SOCIALMCP_BASE_URL} when set). */
  public static SocialMCPClient fromEnv() {
    return builder().build();
  }

  /** Networks you can post to, with their limits. */
  public NetworkService networks() {
    return networks;
  }

  /** Your posting settings. */
  public SettingsService settings() {
    return settings;
  }

  /** Your connected social accounts. */
  public AccountService accounts() {
    return accounts;
  }

  /** Your posting slots: the times you like to post, filled like a queue. */
  public PostingTimeService postingTimes() {
    return postingTimes;
  }

  /** Links that open the dashboard already signed in. */
  public LoginLinkService loginLinks() {
    return loginLinks;
  }

  /** Create, schedule, list, edit, cancel, retry and delete posts. */
  public PostService posts() {
    return posts;
  }

  /** Images and videos for posts. */
  public MediaService media() {
    return media;
  }

  /** Raw video uploads. Most people use {@link MediaService#upload}. */
  public UploadService uploads() {
    return uploads;
  }

  /** Who you are, your settings, connected accounts, and your plan with what you've used. */
  public Me me() {
    return me(RequestOptions.NONE);
  }

  /** Who you are, your settings, connected accounts, and your plan with what you've used. */
  public Me me(RequestOptions options) {
    return transport.request(new Transport.Req("GET", "/me"), Me.class, options);
  }

  public String getBaseUrl() {
    return transport.baseUrl;
  }

  public Duration getTimeout() {
    return transport.timeout;
  }

  public int getMaxRetries() {
    return transport.maxRetries;
  }

  public static final class Builder {
    private String apiKey;
    private String baseUrl;
    private Duration timeout = Duration.ofSeconds(60);
    private int maxRetries = 2;
    private HttpClient httpClient;
    private final Map<String, String> defaultHeaders = new LinkedHashMap<>();
    private Function<String, String> env = System::getenv;

    private Builder() {}

    /** Defaults to the {@code SOCIALMCP_API_KEY} environment variable. */
    public Builder apiKey(String apiKey) {
      this.apiKey = apiKey;
      return this;
    }

    /** Defaults to {@code SOCIALMCP_BASE_URL}, then {@value SocialMCPClient#DEFAULT_BASE_URL}. */
    public Builder baseUrl(String baseUrl) {
      this.baseUrl = baseUrl;
      return this;
    }

    /** How long one attempt may take. Default 60 seconds. */
    public Builder timeout(Duration timeout) {
      this.timeout = Objects.requireNonNull(timeout, "timeout");
      return this;
    }

    /** Retries after a network error, timeout or 5xx. Default 2. */
    public Builder maxRetries(int maxRetries) {
      if (maxRetries < 0) throw new IllegalArgumentException("maxRetries must be 0 or more");
      this.maxRetries = maxRetries;
      return this;
    }

    /** Your own {@link HttpClient} (for a proxy, an executor or custom TLS). */
    public Builder httpClient(HttpClient httpClient) {
      this.httpClient = httpClient;
      return this;
    }

    /** A header sent with every API request. It can't replace {@code Authorization}, {@code User-Agent} or {@code X-SocialMCP-Client}. */
    public Builder defaultHeader(String name, String value) {
      defaultHeaders.put(name, value);
      return this;
    }

    /** Where environment variables come from (tests). */
    Builder env(Function<String, String> env) {
      this.env = env;
      return this;
    }

    public SocialMCPClient build() {
      String key = firstSet(apiKey, env.apply("SOCIALMCP_API_KEY"));
      if (key == null)
        throw new SocialMCPException(
            "No API key. Pass .apiKey(...) or set the SOCIALMCP_API_KEY environment variable. Create a key at "
                + KEYS_URL);
      // Checked here so a stray space or line break never reaches an error message with the key in it.
      for (int i = 0; i < key.length(); i++) {
        char c = key.charAt(i);
        if (c < 0x21 || c > 0x7e)
          throw new SocialMCPException(
              "The API key has a character that can't be sent (a space, line break or similar). Copy it again from "
                  + KEYS_URL);
      }
      String url = firstSet(baseUrl, env.apply("SOCIALMCP_BASE_URL"));
      url = (url == null ? DEFAULT_BASE_URL : url).replaceAll("/+$", "");
      HttpClient http = httpClient != null ? httpClient : HttpClient.newBuilder().connectTimeout(timeout).build();
      return new SocialMCPClient(
          new Transport(http, key, url, timeout, maxRetries, Collections.unmodifiableMap(new LinkedHashMap<>(defaultHeaders))));
    }

    private static String firstSet(String a, String b) {
      if (a != null && !a.isEmpty()) return a;
      if (b != null && !b.isEmpty()) return b;
      return null;
    }
  }
}
