package com.getsocialmcp.models;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** A post (or thread) and its result on each network. */
public class Post extends ApiObject {
  private String id;
  private PostStatus status;
  private PostKind kind;
  private List<Part> parts;
  private String scheduledAt;
  private String slotAt;
  private String splitFrom;
  private String publishedAt;
  private String updatedAt;
  private CreatedVia createdVia;
  private String createdByAgent;
  private boolean needsApproval;
  private List<Target> targets;

  Post() {}

  public String getId() {
    return id;
  }

  public PostStatus getStatus() {
    return status;
  }

  public PostKind getKind() {
    return kind;
  }

  public List<Part> getParts() {
    return list(parts);
  }

  public Instant getScheduledAt() {
    return instant(scheduledAt);
  }

  /** The posting slot this post was put in. Empty when the post has a time of its own. */
  public Optional<Instant> getSlotAt() {
    return optInstant(slotAt);
  }

  /** Set when this post was split off another one because its accounts' posting slots differ. */
  public Optional<String> getSplitFrom() {
    return Optional.ofNullable(splitFrom);
  }

  public Optional<Instant> getPublishedAt() {
    return optInstant(publishedAt);
  }

  /**
   * The last time anything about the post changed: edited, moved, or a network's result (published, failed...).
   * List with {@code PostListParams.builder().updatedSince(...)} to catch what changed since you last looked.
   */
  public Instant getUpdatedAt() {
    return instant(updatedAt);
  }

  public CreatedVia getCreatedVia() {
    return createdVia;
  }

  public Optional<String> getCreatedByAgent() {
    return Optional.ofNullable(createdByAgent);
  }

  /** Waiting for approval in the dashboard. */
  public boolean isNeedsApproval() {
    return needsApproval;
  }

  /** Each network's result. */
  public List<Target> getTargets() {
    return list(targets);
  }

  @Override
  public String toString() {
    return getClass().getSimpleName() + "{id=" + id + ", status=" + status + ", scheduledAt=" + scheduledAt + ", updatedAt=" + updatedAt + ", targets=" + getTargets() + "}";
  }
}
