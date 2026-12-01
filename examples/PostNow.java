// Post now to your default networks.
//
//   mvn -q package -DskipTests dependency:build-classpath -Dmdep.outputFile=target/cp.txt
//   java -cp "target/classes:$(cat target/cp.txt)" examples/PostNow.java "Shipped dark mode today"
import com.getsocialmcp.SocialMCPClient;
import com.getsocialmcp.models.CreatedPost;
import com.getsocialmcp.models.PostCreateParams;
import com.getsocialmcp.models.Target;

public class PostNow {
  public static void main(String[] args) {
    SocialMCPClient client = SocialMCPClient.fromEnv(); // reads SOCIALMCP_API_KEY
    String text = args.length > 0 ? args[0] : "Hello from the SocialMCP Java SDK";
    CreatedPost post = client.posts().create(PostCreateParams.builder().text(text).build());
    for (Target t : post.getTargets())
      System.out.println(t.getNetwork() + " (" + t.getAccount().orElse("?") + "): " + t.getStatus());
  }
}
