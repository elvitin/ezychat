package com.vtaveira.ui;

import com.vtaveira.EzyChatApp;
import com.vtaveira.ui.components.ChatMessage;
import com.vtaveira.ui.components.FriendProfile;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import org.testng.SkipException;
import org.testng.annotations.Test;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

public class MainChatFxmlTest {

  @Test
  public void mainChatHasNoMockContent() throws Exception {
    var resource = mainChatResource();
    var fxml = new String(resource.openStream().readAllBytes(), StandardCharsets.UTF_8);

    assertFalse(fxml.contains("Victor Rodrigues"));
    assertFalse(fxml.contains("Emily Taveira"));
    assertFalse(fxml.contains("Come have lunch, son"));
    assertFalse(fxml.contains("I'm coming, Mom"));
  }

  @Test
  public void profileFallbackAndMessageLayoutRemainPresent() throws Exception {
    var profile = resource("fxml/components/friend-profile.fxml");
    var message = resource("fxml/components/chat-message.fxml");

    assertTrue(profile.contains("friend_profile__profile_fallback"));
    assertTrue(profile.contains("RoundedImage"));
    assertTrue(message.contains("messageCard"));
  }

  @Test(timeOut = 15000)
  public void loadsMainChatAndCustomComponents() throws Exception {
    var resource = mainChatResource();
    try {
      Platform.startup(() -> {});
    } catch (UnsupportedOperationException | IllegalStateException error) {
      throw new SkipException("JavaFX display is unavailable", error);
    }

    var failure = new AtomicReference<Throwable>();
    var loaded = new CountDownLatch(1);
    Platform.runLater(() -> {
      try {
        new FXMLLoader(resource).load();
        new FriendProfile("bob", "Bob");
        new ChatMessage("Hello", false);
      } catch (Throwable error) {
        failure.set(error);
      } finally {
        loaded.countDown();
      }
    });

    assertTrue(loaded.await(10, TimeUnit.SECONDS));
    Platform.exit();
    if (failure.get() != null) {
      throw new AssertionError("main-chat.fxml could not be loaded", failure.get());
    }
  }

  private static java.net.URL mainChatResource() {
    var resource = EzyChatApp.class.getResource("fxml/main-chat.fxml");
    assertNotNull(resource);
    return resource;
  }

  private static String resource(String path) throws Exception {
    var resource = EzyChatApp.class.getResource(path);
    assertNotNull(resource);
    return new String(resource.openStream().readAllBytes(), StandardCharsets.UTF_8);
  }
}
