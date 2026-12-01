package com.getsocialmcp;

import com.getsocialmcp.errors.SocialMCPException;
import com.getsocialmcp.models.Media;
import com.getsocialmcp.models.MediaCreateParams;
import com.getsocialmcp.models.Upload;
import com.getsocialmcp.models.UploadCreateParams;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.http.HttpRequest;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/** Images and videos for posts. */
public final class MediaService {
  /** Images up to this size go in one request; anything bigger goes through an upload link. */
  static final long IMAGE_LIMIT = 5L * 1024 * 1024;

  /** How long each video part (and complete) may take, unless the client's timeout is longer. */
  static final Duration PART_TIMEOUT = Duration.ofMinutes(10);

  /** Content types that say nothing about the file: the extension decides. */
  private static final Set<String> GENERIC_TYPES = Set.of("", "application/octet-stream", "binary/octet-stream");

  private static final Map<String, String> TYPES =
      Map.of(
          "jpg", "image/jpeg",
          "jpeg", "image/jpeg",
          "png", "image/png",
          "webp", "image/webp",
          "gif", "image/gif",
          "mp4", "video/mp4",
          "m4v", "video/mp4",
          "mov", "video/quicktime");

  private final Transport t;
  private final UploadService uploads;

  MediaService(Transport t, UploadService uploads) {
    this.t = t;
    this.uploads = uploads;
  }

  /** Add an image or video from a public https link (Dropbox and Google Drive share links work too). */
  public Media create(MediaCreateParams params) {
    return create(params, RequestOptions.NONE);
  }

  public Media create(MediaCreateParams params, RequestOptions options) {
    return t.request(new Transport.Req("POST", "/media").json(params.toMap()), Media.class, options);
  }

  /** Upload an image or video from disk. */
  public Media upload(Path file) {
    return upload(file, UploadOptions.NONE);
  }

  /**
   * Upload an image (JPG, PNG, WebP, GIF up to 5 MB) or a video (MP4 or MOV up to 1 GB) and get its media id for a
   * post. Videos are streamed from disk in parts, so large files never sit in memory; a failed part is sent again.
   *
   * <pre>{@code
   * Media video = client.media().upload(Path.of("demo.mp4"), UploadOptions.alt("A 30-second demo"));
   * }</pre>
   */
  public Media upload(Path file, UploadOptions options) {
    long size;
    try {
      size = Files.size(file);
    } catch (IOException e) {
      throw new UncheckedIOException("Could not read " + file + ": " + e.getMessage(), e);
    }
    Path fileName = file.getFileName();
    String name = options.getFilename().orElse(fileName == null ? "file" : fileName.toString());
    return upload(new FileSource(file, size), name, options);
  }

  /**
   * Upload an image or video from a stream, read to its end. Set a filename (or content type) so a video is
   * recognised. The stream is first copied to a temporary file (deleted afterwards), so a failed part can be sent
   * again and a large video never sits in memory. The stream is not closed.
   *
   * <pre>{@code
   * try (InputStream in = request.getInputStream()) {
   *   Media video = client.media().upload(in, UploadOptions.builder().filename("demo.mp4").build());
   * }
   * }</pre>
   */
  public Media upload(InputStream stream, UploadOptions options) {
    Objects.requireNonNull(stream, "stream");
    Path temp;
    try {
      temp = Files.createTempFile("socialmcp-", ".upload");
    } catch (IOException e) {
      throw new UncheckedIOException("Could not make a temporary file for the upload: " + e.getMessage(), e);
    }
    try {
      try {
        Files.copy(stream, temp, StandardCopyOption.REPLACE_EXISTING);
      } catch (IOException e) {
        throw new UncheckedIOException("Could not read the stream: " + e.getMessage(), e);
      }
      long size;
      try {
        size = Files.size(temp);
      } catch (IOException e) {
        throw new UncheckedIOException("Could not read " + temp + ": " + e.getMessage(), e);
      }
      return upload(new FileSource(temp, size), options.getFilename().orElse("file"), options);
    } finally {
      try {
        Files.deleteIfExists(temp);
      } catch (IOException ignored) {
        // Left in the temp folder for the system to clear.
      }
    }
  }

  /** Upload an image or video held in memory. Set a filename (or content type) so the type is known. */
  public Media upload(byte[] bytes, UploadOptions options) {
    return upload(new BytesSource(bytes), options.getFilename().orElse("file"), options);
  }

  private Media upload(Source src, String name, UploadOptions options) {
    if (src.size() == 0) throw new SocialMCPException(name + " is empty (0 bytes): there is nothing to upload.");
    String type = options.getContentType().filter(c -> !isGeneric(c)).orElseGet(() -> typeOf(name));
    RequestOptions ro = options.getRequestOptions();
    if (!type.toLowerCase(Locale.ROOT).startsWith("video/") && src.size() <= IMAGE_LIMIT) {
      String boundary = "socialmcp-" + UUID.randomUUID();
      byte[] body = multipart(boundary, name, type.isEmpty() ? "application/octet-stream" : type, src.readAll(), options.getAlt().orElse(null));
      Transport.Req req = new Transport.Req("POST", "/media");
      req.contentType = "multipart/form-data; boundary=" + boundary;
      req.body = () -> HttpRequest.BodyPublishers.ofByteArray(body);
      return t.request(req, Media.class, ro);
    }

    UploadCreateParams.Builder start = UploadCreateParams.builder().size(src.size());
    options.getAlt().ifPresent(start::alt);
    Upload up = uploads.create(start.build(), ro);
    checkFits(up, src.size());
    // Sending a part takes as long as the connection needs: unless you set a timeout for this upload, each part
    // (and complete, which puts the video together) gets 10 minutes, or the client's timeout if that's longer.
    RequestOptions partOptions = ro.getTimeout().isPresent() ? ro : ro.withTimeout(max(t.timeout, PART_TIMEOUT));
    String base = up.getUploadUrl().replaceAll("/+$", "");
    for (int n = 1; n <= up.getParts(); n++) {
      long from = (n - 1) * up.getPartSize();
      long length = Math.max(0, Math.min(up.getPartSize(), src.size() - from));
      List<InputStream> opened = new ArrayList<>();
      Transport.Req part = new Transport.Req("PUT", "");
      part.absoluteUrl = base + "/parts/" + n;
      part.contentType = "application/octet-stream";
      part.body = () -> src.part(from, length, opened);
      try {
        t.send(part, partOptions);
      } finally {
        for (InputStream in : opened) closeQuietly(in);
      }
    }
    Transport.Req complete = new Transport.Req("POST", "");
    complete.absoluteUrl = base + "/complete";
    return t.request(complete, Media.class, partOptions);
  }

  /** The upload link must be for this file: its parts have to cover it exactly, or the video would be cut or padded. */
  private static void checkFits(Upload up, long size) {
    boolean ok =
        up.getSize() == size
            && up.getPartSize() > 0
            && up.getParts() == (size + up.getPartSize() - 1) / up.getPartSize();
    if (!ok)
      throw new SocialMCPException(
          "The upload link doesn't fit this file (" + size + " bytes): it is for " + up.getSize() + " bytes in "
              + up.getParts() + " parts of " + up.getPartSize() + ". Nothing was sent.");
  }

  private static boolean isGeneric(String contentType) {
    return GENERIC_TYPES.contains(contentType.split(";", 2)[0].trim().toLowerCase(Locale.ROOT));
  }

  private static Duration max(Duration a, Duration b) {
    return a.compareTo(b) >= 0 ? a : b;
  }

  static String typeOf(String name) {
    int dot = name.lastIndexOf('.');
    if (dot < 0) return "";
    return TYPES.getOrDefault(name.substring(dot + 1).toLowerCase(Locale.ROOT), "");
  }

  private static byte[] multipart(String boundary, String filename, String type, byte[] file, String alt) {
    ByteArrayOutputStream out = new ByteArrayOutputStream(file.length + 512);
    String safeName = filename.replace("\"", "%22").replace("\r", "%0D").replace("\n", "%0A");
    write(out, "--" + boundary + "\r\n");
    write(out, "Content-Disposition: form-data; name=\"file\"; filename=\"" + safeName + "\"\r\n");
    write(out, "Content-Type: " + type + "\r\n\r\n");
    out.write(file, 0, file.length);
    write(out, "\r\n");
    if (alt != null) {
      write(out, "--" + boundary + "\r\n");
      write(out, "Content-Disposition: form-data; name=\"alt\"\r\n\r\n");
      write(out, alt);
      write(out, "\r\n");
    }
    write(out, "--" + boundary + "--\r\n");
    return out.toByteArray();
  }

  private static void write(ByteArrayOutputStream out, String s) {
    byte[] b = s.getBytes(StandardCharsets.UTF_8);
    out.write(b, 0, b.length);
  }

  private static void closeQuietly(InputStream in) {
    try {
      in.close();
    } catch (IOException ignored) {
      // Nothing to do.
    }
  }

  private interface Source {
    long size();

    byte[] readAll();

    /** A body with bytes [from, from + length). Streams it opens are added to {@code opened}. */
    HttpRequest.BodyPublisher part(long from, long length, List<InputStream> opened);
  }

  private static final class BytesSource implements Source {
    private final byte[] bytes;

    BytesSource(byte[] bytes) {
      this.bytes = bytes;
    }

    @Override
    public long size() {
      return bytes.length;
    }

    @Override
    public byte[] readAll() {
      return bytes;
    }

    @Override
    public HttpRequest.BodyPublisher part(long from, long length, List<InputStream> opened) {
      return HttpRequest.BodyPublishers.ofByteArray(bytes, (int) from, (int) length);
    }
  }

  private static final class FileSource implements Source {
    private final Path path;
    private final long size;

    FileSource(Path path, long size) {
      this.path = path;
      this.size = size;
    }

    @Override
    public long size() {
      return size;
    }

    @Override
    public byte[] readAll() {
      try {
        return Files.readAllBytes(path);
      } catch (IOException e) {
        throw new UncheckedIOException("Could not read " + path + ": " + e.getMessage(), e);
      }
    }

    @Override
    public HttpRequest.BodyPublisher part(long from, long length, List<InputStream> opened) {
      HttpRequest.BodyPublisher stream =
          HttpRequest.BodyPublishers.ofInputStream(
              () -> {
                try {
                  FileChannel ch = FileChannel.open(path, StandardOpenOption.READ).position(from);
                  InputStream in = new Slice(Channels.newInputStream(ch), length);
                  synchronized (opened) {
                    opened.add(in);
                  }
                  return in;
                } catch (IOException e) {
                  throw new SocialMCPException("Could not read " + path + ": " + e.getMessage(), e);
                }
              });
      // A known length, so the part goes with Content-Length rather than chunked.
      return HttpRequest.BodyPublishers.fromPublisher(stream, length);
    }
  }

  /** At most {@code remaining} bytes of a stream. */
  private static final class Slice extends InputStream {
    private final InputStream in;
    private long remaining;

    Slice(InputStream in, long remaining) {
      this.in = in;
      this.remaining = remaining;
    }

    @Override
    public int read() throws IOException {
      if (remaining <= 0) return -1;
      int b = in.read();
      if (b >= 0) remaining--;
      return b;
    }

    @Override
    public int read(byte[] b, int off, int len) throws IOException {
      if (remaining <= 0) return -1;
      int n = in.read(b, off, (int) Math.min(len, remaining));
      if (n > 0) remaining -= n;
      return n;
    }

    @Override
    public void close() throws IOException {
      in.close();
    }
  }
}
