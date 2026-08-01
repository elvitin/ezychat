package com.vtaveira.domain.usecases;

import com.vtaveira.domain.gateways.Messenger;
import com.vtaveira.domain.gateways.MessengerData;
import com.vtaveira.domain.model.Message;
import com.vtaveira.domain.model.Password;
import com.vtaveira.domain.model.User;
import com.vtaveira.domain.repository.MessageRepository;
import com.vtaveira.domain.repository.UserRepository;
import com.vtaveira.domain.repository.dto.SavedMessage;
import com.vtaveira.domain.usecases.dto.PrivateMessageConfirmation;
import com.vtaveira.domain.usecases.dto.PrivateMessageToSent;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.testng.Assert.assertEquals;

public class SentPrivateMessageTest {

  @Test
  public void savesAndDeliversMessageToSenderAndRecipient() {
    var alice = user("alice", "Alice");
    var bob = user("bob", "Bob");
    var users = new Users(List.of(alice, bob));
    var messages = new Messages();
    var messenger = new MessengerCapture();

    new SentPrivateMessage(messenger, users, messages)
        .execute(new PrivateMessageToSent("bob", "Hello Bob"));

    assertEquals(messages.saved.size(), 1);
    assertEquals(messenger.sent.stream().filter(PrivateMessageConfirmation.class::isInstance).count(), 1);
    var delivery = messenger.sentTo.getFirst();
    assertEquals(Set.of(delivery.recipients()), Set.of("alice", "bob"));
    var saved = (com.vtaveira.domain.usecases.dto.SavedMessage) delivery.message();
    assertEquals(saved.fromUsername(), "alice");
    assertEquals(saved.toUsername(), "bob");
    assertEquals(saved.content(), "Hello Bob");
  }

  private static User user(String username, String fullName) {
    return User.builder()
        .username(username)
        .fullName(fullName)
        .email(username + "@mail.com")
        .password(new Password("password"))
        .build();
  }

  private record Users(List<User> users) implements UserRepository {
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

  private static final class Messages implements MessageRepository {
    private final List<Message> saved = new ArrayList<>();

    @Override
    public List<Message> getAllUndelivered(String username) {
      return List.of();
    }

    @Override
    public Optional<SavedMessage> upsert(Message message) {
      message.setId(1L);
      message.setCreatedAt(new Date());
      this.saved.add(message);
      return Optional.of(new SavedMessage(1L, message.getCreatedAt()));
    }

    @Override
    public Set<String> getOpenChatUsernames(String username) {
      return Set.of();
    }
  }

  private static final class MessengerCapture implements Messenger {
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
