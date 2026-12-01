package com.getsocialmcp.models;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** A connected social account. */
public final class Account extends ApiObject {
  private String id;
  private Network network;
  private String username;
  private String displayName;
  private String avatarUrl;
  private AccountStatus status;
  private String tokenExpiresAt;
  private String connectedAt;
  private XInfo x;
  private List<PostingTime> postingTimes;

  private Account() {}

  public String getId() {
    return id;
  }

  public Network getNetwork() {
    return network;
  }

  public Optional<String> getUsername() {
    return Optional.ofNullable(username);
  }

  public Optional<String> getDisplayName() {
    return Optional.ofNullable(displayName);
  }

  public Optional<String> getAvatarUrl() {
    return Optional.ofNullable(avatarUrl);
  }

  public AccountStatus getStatus() {
    return status;
  }

  public Optional<Instant> getTokenExpiresAt() {
    return optInstant(tokenExpiresAt);
  }

  public Instant getConnectedAt() {
    return instant(connectedAt);
  }

  /** X accounts only. */
  public Optional<XInfo> getX() {
    return Optional.ofNullable(x);
  }

  /** When you usually post here. Empty Optional: not set up yet; empty list: none. */
  public Optional<List<PostingTime>> getPostingTimes() {
    return Optional.ofNullable(postingTimes == null ? null : list(postingTimes));
  }

  @Override
  public String toString() {
    return "Account{id=" + id + ", network=" + network + ", username=" + username + ", status=" + status + "}";
  }

  /** What SocialMCP knows about an X account. */
  public static final class XInfo extends ApiObject {
    private String subscription;
    private XLongPosts longPosts;
    private Boolean allowsLongPosts;

    private XInfo() {}

    /** The X subscription detected when you connected, e.g. Premium. */
    public Optional<String> getSubscription() {
      return Optional.ofNullable(subscription);
    }

    public XLongPosts getLongPosts() {
      return longPosts;
    }

    /** Whether posts over 280 characters go out on this account. Empty when unknown. */
    public Optional<Boolean> getAllowsLongPosts() {
      return Optional.ofNullable(allowsLongPosts);
    }
  }
}
