package com.getsocialmcp.models;

/** A network you can post to, with its limits. */
public final class NetworkInfo extends ApiObject {
  private Network id;
  private String name;
  private int characterLimit;
  private boolean threads;
  private int maxImages;

  private NetworkInfo() {}

  public Network getId() {
    return id;
  }

  /** e.g. "LinkedIn" */
  public String getName() {
    return name;
  }

  /** Characters per post (per part in a thread). */
  public int getCharacterLimit() {
    return characterLimit;
  }

  /** Takes threads: several parts posted as a chain. */
  public boolean isThreads() {
    return threads;
  }

  /** Images per post (per part in a thread). */
  public int getMaxImages() {
    return maxImages;
  }

  @Override
  public String toString() {
    return "NetworkInfo{id=" + id + ", characterLimit=" + characterLimit + ", threads=" + threads + ", maxImages=" + maxImages + "}";
  }
}
