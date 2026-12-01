package com.getsocialmcp.models;

import java.util.Objects;

/** How a post goes out on TikTok. Required for TikTok accounts; {@code consent} must be true. */
public final class TikTokOptions extends ApiObject {
  private TikTokPrivacy privacy;
  private boolean allowComment;
  private boolean allowDuet;
  private boolean allowStitch;
  private boolean ownBrand;
  private boolean brandedContent;
  private boolean aiGenerated;
  private boolean consent;

  private TikTokOptions() {}

  public static Builder builder() {
    return new Builder();
  }

  public TikTokPrivacy getPrivacy() {
    return privacy;
  }

  public boolean isAllowComment() {
    return allowComment;
  }

  public boolean isAllowDuet() {
    return allowDuet;
  }

  public boolean isAllowStitch() {
    return allowStitch;
  }

  /** Promotes your own business. */
  public boolean isOwnBrand() {
    return ownBrand;
  }

  /** Paid partnership with another brand. */
  public boolean isBrandedContent() {
    return brandedContent;
  }

  public boolean isAiGenerated() {
    return aiGenerated;
  }

  /** You agreed to TikTok's Music Usage Confirmation. */
  public boolean isConsent() {
    return consent;
  }

  public static final class Builder {
    private final TikTokOptions o = new TikTokOptions();

    private Builder() {
      o.consent = true;
    }

    public Builder privacy(TikTokPrivacy privacy) {
      o.privacy = privacy;
      return this;
    }

    public Builder allowComment(boolean v) {
      o.allowComment = v;
      return this;
    }

    public Builder allowDuet(boolean v) {
      o.allowDuet = v;
      return this;
    }

    public Builder allowStitch(boolean v) {
      o.allowStitch = v;
      return this;
    }

    public Builder ownBrand(boolean v) {
      o.ownBrand = v;
      return this;
    }

    public Builder brandedContent(boolean v) {
      o.brandedContent = v;
      return this;
    }

    public Builder aiGenerated(boolean v) {
      o.aiGenerated = v;
      return this;
    }

    public TikTokOptions build() {
      Objects.requireNonNull(o.privacy, "privacy");
      TikTokOptions copy = new TikTokOptions();
      copy.privacy = o.privacy;
      copy.allowComment = o.allowComment;
      copy.allowDuet = o.allowDuet;
      copy.allowStitch = o.allowStitch;
      copy.ownBrand = o.ownBrand;
      copy.brandedContent = o.brandedContent;
      copy.aiGenerated = o.aiGenerated;
      copy.consent = true;
      return copy;
    }
  }
}
