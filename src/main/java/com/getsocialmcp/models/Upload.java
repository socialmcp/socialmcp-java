package com.getsocialmcp.models;

import java.time.Instant;

/** A started video upload. Most people use {@code media().upload()}, which does the whole flow. */
public final class Upload extends ApiObject {
  private String id;
  private String mediaId;
  private long size;
  private long partSize;
  private int parts;
  private String uploadUrl;
  private String expiresAt;

  private Upload() {}

  public String getId() {
    return id;
  }

  /** The id the video will have once the upload is complete. */
  public String getMediaId() {
    return mediaId;
  }

  public long getSize() {
    return size;
  }

  /** Send the file in parts of this many bytes (the last one smaller). */
  public long getPartSize() {
    return partSize;
  }

  public int getParts() {
    return parts;
  }

  /** PUT each part to {uploadUrl}/parts/{n} (n from 1), then POST {uploadUrl}/complete. No API key needed. */
  public String getUploadUrl() {
    return uploadUrl;
  }

  public Instant getExpiresAt() {
    return instant(expiresAt);
  }
}
