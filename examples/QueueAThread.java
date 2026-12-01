// Put a thread in your next open posting slot.
//
//   mvn -q package -DskipTests dependency:build-classpath -Dmdep.outputFile=target/cp.txt
//   java -cp "target/classes:$(cat target/cp.txt)" examples/QueueAThread.java
import com.getsocialmcp.SocialMCPClient;
import com.getsocialmcp.models.CreatedPost;
import com.getsocialmcp.models.PostCreateParams;

public class QueueAThread {
  public static void main(String[] args) {
    SocialMCPClient client = SocialMCPClient.fromEnv();
    CreatedPost post =
        client.posts().create(
            PostCreateParams.builder()
                .addPart("Three things we learned shipping our first 100 releases 🧵")
                .addPart("1. Small releases are easier to roll back.")
                .addPart("2. Changelogs are marketing. Write them for people.")
                .addPart("3. Post about every release. Nobody sees the ones you don't.")
                .postingTimeNext()
                .build());
    System.out.println("Queued for " + post.getScheduledAt());
  }
}
