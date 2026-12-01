package com.getsocialmcp.models;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** A post on one account: its own status, live link and error. */
public final class Target extends ApiObject {
  private String id;
  private String accountId;
  private Network network;
  private String account;
  private TargetStatus status;
  private List<Part> parts;
  private TikTokOptions tiktok;
  private String url;
  private int partsPublished;
  private TargetError error;
  private int attempts;
  private String nextAttemptAt;
  private String publishedAt;

  private Target() {}

  public String getId() {
    return id;
  }

  public String getAccountId() {
    return accountId;
  }

  public Network getNetwork() {
    return network;
  }

  /** The account's username. */
  public Optional<String> getAccount() {
    return Optional.ofNullable(account);
  }

  public TargetStatus getStatus() {
    return status;
  }

  /** What goes out on this network (its override, or the post's parts). */
  public List<Part> getParts() {
    return list(parts);
  }

  public Optional<TikTokOptions> getTiktok() {
    return Optional.ofNullable(tiktok);
  }

  /** Link to the live post (the first post of a thread). */
  public Optional<String> getUrl() {
    return Optional.ofNullable(url);
  }

  public int getPartsPublished() {
    return partsPublished;
  }

  public Optional<TargetError> getError() {
    return Optional.ofNullable(error);
  }

  public int getAttempts() {
    return attempts;
  }

  public Optional<Instant> getNextAttemptAt() {
    return optInstant(nextAttemptAt);
  }

  public Optional<Instant> getPublishedAt() {
    return optInstant(publishedAt);
  }

  @Override
  public String toString() {
    return "Target{network=" + network + ", account=" + account + ", status=" + status + (url == null ? "" : ", url=" + url) + "}";
  }

  /** Why a post failed on a network. */
  public static final class TargetError extends ApiObject {
    private String code;
    private String message;

    private TargetError() {}

    public String getCode() {
      return code;
    }

    public Optional<String> getMessage() {
      return Optional.ofNullable(message);
    }

    @Override
    public String toString() {
      return code + (message == null ? "" : ": " + message);
    }
  }
}
