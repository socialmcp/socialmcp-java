// Upload a video (streamed from disk in parts) and queue a post with it.
//
//   mvn -q package -DskipTests dependency:build-classpath -Dmdep.outputFile=target/cp.txt
//   java -cp "target/classes:$(cat target/cp.txt)" examples/UploadVideo.java ./demo.mp4 "A 30-second demo"
import com.getsocialmcp.SocialMCPClient;
import com.getsocialmcp.UploadOptions;
import com.getsocialmcp.models.CreatedPost;
import com.getsocialmcp.models.Media;
import com.getsocialmcp.models.Part;
import com.getsocialmcp.models.PostCreateParams;
import java.nio.file.Path;

public class UploadVideo {
  public static void main(String[] args) {
    SocialMCPClient client = SocialMCPClient.fromEnv();
    Media video = client.media().upload(Path.of(args[0]), UploadOptions.alt(args.length > 1 ? args[1] : null));
    CreatedPost post =
        client.posts().create(
            PostCreateParams.builder()
                .parts(Part.of("New feature, quick demo 👇", video.getId()))
                .postingTimeNext()
                .build());
    System.out.println("Scheduled " + post.getId() + " for " + post.getScheduledAt());
  }
}
