package com.getsocialmcp;

import com.getsocialmcp.models.NetworkInfo;
import java.util.List;

/** Networks you can post to. */
public final class NetworkService {
  private final Transport t;

  NetworkService(Transport t) {
    this.t = t;
  }

  /** Networks you can post to, with their character and image limits. */
  public List<NetworkInfo> list() {
    return list(RequestOptions.NONE);
  }

  public List<NetworkInfo> list(RequestOptions options) {
    return t.request(new Transport.Req("GET", "/networks"), Types.listOf(NetworkInfo.class), "networks", options);
  }
}
