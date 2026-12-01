package com.getsocialmcp;

import com.getsocialmcp.models.Upload;
import com.getsocialmcp.models.UploadCreateParams;

/** Raw video uploads. Most people use {@code media().upload()}, which does the whole flow. */
public final class UploadService {
  private final Transport t;

  UploadService(Transport t) {
    this.t = t;
  }

  /** Start a video upload: you get a link to send the parts to. */
  public Upload create(UploadCreateParams params) {
    return create(params, RequestOptions.NONE);
  }

  public Upload create(UploadCreateParams params, RequestOptions options) {
    return t.request(new Transport.Req("POST", "/uploads").json(params.toMap()), Upload.class, options);
  }
}
