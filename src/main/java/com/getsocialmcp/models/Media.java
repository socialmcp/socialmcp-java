package com.getsocialmcp.models;

import java.util.Optional;

/** An uploaded image or video. Pass its id in {@code Part.of(text, media.getId())}. */
public final class Media extends ApiObject {
  private String id;
  private String mime;
  private long size;
  private String alt;
  private Double durationSeconds;
  private Integer width;
  private Integer height;
  private Double frameRate;
  private String videoCodec;
  private String audioCodec;

  private Media() {}

  public String getId() {
    return id;
  }

  /** e.g. image/png or video/mp4 */
  public String getMime() {
    return mime;
  }

  /** Bytes. */
  public long getSize() {
    return size;
  }

  public Optional<String> getAlt() {
    return Optional.ofNullable(alt);
  }

  /** Videos only, like the fields after it. */
  public Optional<Double> getDurationSeconds() {
    return Optional.ofNullable(durationSeconds);
  }

  public Optional<Integer> getWidth() {
    return Optional.ofNullable(width);
  }

  public Optional<Integer> getHeight() {
    return Optional.ofNullable(height);
  }

  public Optional<Double> getFrameRate() {
    return Optional.ofNullable(frameRate);
  }

  /** e.g. avc1 (H.264) or hvc1 (HEVC). */
  public Optional<String> getVideoCodec() {
    return Optional.ofNullable(videoCodec);
  }

  /** e.g. mp4a (AAC); empty when the video has no sound. */
  public Optional<String> getAudioCodec() {
    return Optional.ofNullable(audioCodec);
  }

  @Override
  public String toString() {
    return "Media{id=" + id + ", mime=" + mime + ", size=" + size + "}";
  }
}
