package com.getsocialmcp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.getsocialmcp.errors.NotFoundException;
import com.getsocialmcp.models.Account;
import com.getsocialmcp.models.CreatedPost;
import com.getsocialmcp.models.CreatedVia;
import com.getsocialmcp.models.Me;
import com.getsocialmcp.models.Media;
import com.getsocialmcp.models.Post;
import com.getsocialmcp.models.PostCreateParams;
import com.getsocialmcp.models.PostListParams;
import com.getsocialmcp.models.PostStatus;
import com.getsocialmcp.models.PostUpdateParams;
import com.getsocialmcp.models.Upload;
import com.getsocialmcp.models.UploadCreateParams;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

/**
 * Runs against a real SocialMCP API when SOCIALMCP_TEST_API_KEY is set (and SOCIALMCP_TEST_BASE_URL, e.g.
 * http://localhost:8787/api/v1). Schedules posts 30 days out and removes them: nothing goes live.
 */
@EnabledIfEnvironmentVariable(named = "SOCIALMCP_TEST_API_KEY", matches = ".+")
class LiveTest {
  SocialMCPClient client;

  @BeforeEach
  void connect() {
    SocialMCPClient.Builder b = SocialMCPClient.builder().apiKey(System.getenv("SOCIALMCP_TEST_API_KEY"));
    String url = System.getenv("SOCIALMCP_TEST_BASE_URL");
    if (url != null && !url.isEmpty()) b.baseUrl(url);
    client = b.build();
  }

  @Test
  void schedulesFindsEditsCancelsAndDeletesAPost() {
    Me me = client.me();
    assertFalse(me.getUser().getId().isEmpty());
    assertFalse(me.getPlan().getPlan().getId().isEmpty());
    assertTrue(me.getAdditionalProperties().isEmpty(), "fields the SDK doesn't model: " + me.getAdditionalProperties().keySet());
    assertTrue(me.getPlan().getAdditionalProperties().isEmpty(), "plan fields the SDK doesn't model: " + me.getPlan().getAdditionalProperties().keySet());
    assertFalse(client.networks().list().isEmpty());
    List<Account> accounts = client.accounts().list();
    assertFalse(accounts.isEmpty(), "the test user needs a connected account");
    Account account = accounts.get(0);

    // Clear what an earlier, interrupted run left behind.
    for (Post p : client.posts().listAll(PostListParams.builder().status(PostStatus.SCHEDULED).build()))
      if (!p.getParts().isEmpty() && p.getParts().get(0).getText().startsWith("SDK live test")) client.posts().delete(p.getId());

    Instant when = Instant.now().plus(Duration.ofDays(30)).truncatedTo(ChronoUnit.MINUTES);
    CreatedPost created =
        client.posts().create(
            PostCreateParams.builder().text("SDK live test (never published)").accounts(account.getId()).scheduledAt(when).build());
    List<String> made = new ArrayList<>(List.of(created.getId()));
    try {
      assertEquals(PostStatus.SCHEDULED, created.getStatus());
      assertEquals(CreatedVia.API, created.getCreatedVia());
      assertEquals(when, created.getScheduledAt());

      // The same idempotency key returns the same post (an hour later: posts on one account need space between them).
      PostCreateParams again =
          PostCreateParams.builder()
              .text("SDK live test 2")
              .accounts(account.getId())
              .scheduledAt(when.plus(Duration.ofHours(1)))
              .idempotencyKey("live-" + created.getId())
              .build();
      CreatedPost first = client.posts().create(again);
      made.add(first.getId());
      CreatedPost repeat = client.posts().create(again);
      assertEquals(first.getId(), repeat.getId());

      Instant beforeEdit = Instant.now().minusSeconds(1);
      Post edited = client.posts().update(created.getId(), PostUpdateParams.builder().text("SDK live test, edited").build());
      assertEquals("SDK live test, edited", edited.getParts().get(0).getText());
      assertFalse(edited.getUpdatedAt().isBefore(beforeEdit), "updatedAt " + edited.getUpdatedAt() + " is the edit");

      // What changed since just before the edit includes the edited post, least recently changed first.
      List<Post> changed = new ArrayList<>();
      for (Post p : client.posts().listAll(PostListParams.builder().updatedSince(beforeEdit).limit(1).build())) changed.add(p);
      List<String> changedIds = new ArrayList<>();
      for (int i = 0; i < changed.size(); i++) {
        changedIds.add(changed.get(i).getId());
        assertFalse(changed.get(i).getUpdatedAt().isBefore(beforeEdit));
        if (i > 0) assertFalse(changed.get(i).getUpdatedAt().isBefore(changed.get(i - 1).getUpdatedAt()), "oldest change first");
      }
      assertTrue(changedIds.contains(created.getId()), changedIds.toString());

      List<String> found = new ArrayList<>();
      PostListParams range =
          PostListParams.builder().from(when.minus(Duration.ofDays(1))).to(when.plus(Duration.ofDays(1))).build();
      for (Post p : client.posts().listAll(range)) found.add(p.getId());
      assertTrue(found.contains(created.getId()), found.toString());

      assertEquals(PostStatus.CANCELED, client.posts().cancel(created.getId()).getStatus());
    } finally {
      for (String id : made) client.posts().delete(id);
    }
    assertThrows(NotFoundException.class, () -> client.posts().get(created.getId()));
  }

  @Test
  void uploadsAnImageDirectlyAndStartsAnUploadLink() {
    // A 1x1 PNG.
    byte[] png = Base64.getDecoder().decode("iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==");
    Media direct = client.media().upload(png, UploadOptions.builder().filename("dot.png").alt("A dot").build());
    assertEquals("image/png", direct.getMime());
    assertEquals("A dot", direct.getAlt().orElse(null));
    Upload up = client.uploads().create(UploadCreateParams.builder().size(png.length).build());
    assertEquals(1, up.getParts());
  }
}
