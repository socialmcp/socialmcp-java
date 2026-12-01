package com.getsocialmcp.models;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/** One post of a thread (or the whole post): its text and media. */
public final class Part extends ApiObject {
  private String text;
  private List<String> mediaIds;

  private Part() {}

  private Part(String text, List<String> mediaIds) {
    this.text = Objects.requireNonNull(text, "text");
    this.mediaIds = mediaIds == null || mediaIds.isEmpty() ? null : List.copyOf(mediaIds);
  }

  /** A part with text and, optionally, media ids from {@code media().upload()}: images, or one video. */
  public static Part of(String text, String... mediaIds) {
    return new Part(text, Arrays.asList(mediaIds));
  }

  /** A part with text and media ids from {@code media().upload()}: images, or one video. */
  public static Part of(String text, List<String> mediaIds) {
    return new Part(text, mediaIds);
  }

  public String getText() {
    return text;
  }

  /** Ids of the images (or the one video) in this part. */
  public List<String> getMediaIds() {
    return list(mediaIds);
  }

  @Override
  public String toString() {
    return "Part{text=" + text + (mediaIds == null ? "" : ", mediaIds=" + mediaIds) + "}";
  }
}
