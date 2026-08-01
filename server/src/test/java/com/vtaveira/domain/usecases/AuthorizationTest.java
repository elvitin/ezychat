package com.vtaveira.domain.usecases;

import com.vtaveira.domain.gateways.Messenger;
import com.vtaveira.domain.gateways.MessengerData;
import com.vtaveira.domain.model.Message;
import com.vtaveira.domain.model.Password;
import com.vtaveira.domain.model.User;
import com.vtaveira.domain.repository.MessageRepository;
import com.vtaveira.domain.repository.UserRepository;
import com.vtaveira.domain.repository.dto.SavedMessage;
import com.vtaveira.domain.usecases.dto.GroupedMessages;
import com.vtaveira.domain.usecases.dto.StatusUpdate;
import com.vtaveira.domain.usecases.dto.UserKey;
import com.vtaveira.domain.usecases.dto.UserToAuth;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class AuthorizationTest {

  @Test
  public void loginReturnsEveryOtherUserAndBroadcastsPresence() {
    var alice = user("alice", "Alice");
    var bob = user("bob", "Bob");
    var carol = user("carol", "Carol");
    var users = new InMemoryUserRepository(List.of(alice, bob, carol));
    var pending = new Message(bob, alice, "Hello");
    pending.setId(7L);
    pending.setCreatedAt(new Date());
    var messenger = new CapturingMessenger();

    new Authorization(users, new InMemoryMessageRepository(List.of(pending)), messenger)
        .execute(new UserToAuth("alice", "password"));

    var grouped = messenger.sent.stream()
        .filter(GroupedMessages.class::isInstance)
        .map(GroupedMessages.class::cast)
        .findFirst()
        .orElseThrow();

    assertEquals(grouped.groups().keySet(), Set.of(new UserKey("bob", "Bob"), new UserKey("carol", "Carol")));
    assertEquals(grouped.groups().get(new UserKey("bob", "Bob")).size(), 1);
    assertTrue(grouped.groups().get(new UserKey("carol", "Carol")).isEmpty());

    var presence = messenger.sentTo.stream()
        .filter(delivery -> delivery.message() instanceof StatusUpdate)
        .findFirst()
        .orElseThrow();
    var status = (StatusUpdate) presence.message();
    assertEquals(status.username(), "alice");
    assertEquals(status.fullName(), "Alice");
    assertEquals(status.status().name(), "ONLINE");
    assertEquals(Set.of(presence.recipients()), Set.of("bob", "carol"));
    assertFalse(Set.of(presence.recipients()).contains("alice"));
  }

  private static User user(String username, String fullName) {
    return User.builder()
        .username(username)
        .fullName(fullName)
        .email(username + "@mail.com")
        .password(new Password("password"))
        .build();
  }

  private static final class InMemoryUserRepository implements UserRepository {
    private final List<User> users;

    private InMemoryUserRepository(List<User> users) {
      this.users = users;
    }

    @Override
    public void save(User user) {
      users.add(user);
    }

    @Override
    public Optional<User> findByUsername(String username) {
      return users.stream().filter(user -> user.getUsername().equals(username)).findFirst();
    }

    @Override
    public Optional<User> findByEmail(String email) {
      return users.stream().filter(user -> user.getEmail().equals(email)).findFirst();
    }

    @Override
    public List<User> findAll() {
      return users;
    }
  }

  private record InMemoryMessageRepository(List<Message> pending) implements MessageRepository {
    @Override
    public List<Message> getAllUndelivered(String username) {
      return pending;
    }

    @Override
    public Optional<SavedMessage> upsert(Message message) {
      return Optional.empty();
    }

    @Override
    public Set<String> getOpenChatUsernames(String username) {
      return Set.of();
    }
  }

  private static final class CapturingMessenger implements Messenger {
    private final List<MessengerData> sent = new ArrayList<>();
    private final List<Delivery> sentTo = new ArrayList<>();

    @Override
    public void markAsAvailable(String uniqueIdentity) {
    }

    @Override
    public Optional<String> getAvailableIdentity() {
      return Optional.of("alice");
    }

    @Override
    public void sent(MessengerData message) {
      sent.add(message);
    }

    @Override
    public void sentTo(MessengerData message, String uniqueIdentity) {
      sentTo.add(new Delivery(message, new String[]{uniqueIdentity}));
    }

    @Override
    public void sentTo(MessengerData message, String... uniqueIdentities) {
      sentTo.add(new Delivery(message, uniqueIdentities));
    }
  }

  private record Delivery(MessengerData message, String[] recipients) {
  }
}
