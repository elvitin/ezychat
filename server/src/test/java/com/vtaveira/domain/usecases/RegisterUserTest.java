package com.vtaveira.domain.usecases;

import com.vtaveira.domain.gateways.Messenger;
import com.vtaveira.domain.gateways.MessengerData;
import com.vtaveira.domain.model.User;
import com.vtaveira.domain.repository.FileStorage;
import com.vtaveira.domain.repository.UserRepository;
import com.vtaveira.domain.repository.dto.StoredFile;
import com.vtaveira.domain.usecases.dto.RegisterResult;
import com.vtaveira.domain.usecases.dto.RegisterStatus;
import com.vtaveira.domain.usecases.dto.UserToRegister;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class RegisterUserTest {

  @Test
  public void registersUserAndSendsSuccess() {
    var users = new InMemoryUserRepository();
    var messenger = new CapturingMessenger();
    var storage = new RecordingFileStorage();

    new RegisterUser(users, messenger, storage).execute(
        new UserToRegister("elvitin", "Victor Taveira Rodrigues", "victor@mail.com", "123123", Optional.empty())
    );

    var saved = users.findByUsername("elvitin").orElseThrow();
    assertEquals(saved.getFullName(), "Victor Taveira Rodrigues");
    assertEquals(saved.getEmail(), "victor@mail.com");
    assertEquals(storage.saveCalls, 0);
    assertResult(messenger, true, RegisterStatus.SUCCESS);
  }

  @Test
  public void rejectsDuplicateUsername() {
    var users = new InMemoryUserRepository();
    users.save(User.builder().username("elvitin").email("old@mail.com").build());
    var messenger = new CapturingMessenger();

    new RegisterUser(users, messenger, new RecordingFileStorage()).execute(
        new UserToRegister("elvitin", "Another User", "new@mail.com", "123123", Optional.empty())
    );

    assertEquals(users.savedUsers, 1);
    assertResult(messenger, false, RegisterStatus.USERNAME_ALREADY_IN_USE);
  }

  @Test
  public void rejectsDuplicateEmail() {
    var users = new InMemoryUserRepository();
    users.save(User.builder().username("existing").email("victor@mail.com").build());
    var messenger = new CapturingMessenger();

    new RegisterUser(users, messenger, new RecordingFileStorage()).execute(
        new UserToRegister("new-user", "Another User", "victor@mail.com", "123123", Optional.empty())
    );

    assertEquals(users.savedUsers, 1);
    assertResult(messenger, false, RegisterStatus.EMAIL_ALREADY_IN_USE);
  }

  private static void assertResult(CapturingMessenger messenger, boolean success, RegisterStatus status) {
    var result = (RegisterResult) messenger.messages.getFirst();
    assertTrue(messenger.messages.size() == 1);
    assertEquals(result.success(), success);
    assertEquals(result.status(), status);
  }

  private static final class InMemoryUserRepository implements UserRepository {
    private final Map<String, User> usersByUsername = new HashMap<>();
    private int savedUsers;

    @Override
    public void save(User user) {
      usersByUsername.put(user.getUsername(), user);
      savedUsers++;
    }

    @Override
    public Optional<User> findByUsername(String username) {
      return Optional.ofNullable(usersByUsername.get(username));
    }

    @Override
    public Optional<User> findByEmail(String email) {
      return usersByUsername.values().stream()
          .filter(user -> email.equals(user.getEmail()))
          .findFirst();
    }

    @Override
    public List<User> findAll() {
      return new ArrayList<>(usersByUsername.values());
    }
  }

  private static final class CapturingMessenger implements Messenger {
    private final List<MessengerData> messages = new ArrayList<>();

    @Override
    public void markAsAvailable(String uniqueIdentity) {
    }

    @Override
    public Optional<String> getAvailableIdentity() {
      return Optional.empty();
    }

    @Override
    public void sent(MessengerData message) {
      messages.add(message);
    }

    @Override
    public void sentTo(MessengerData message, String uniqueIdentity) {
    }

    @Override
    public void sentTo(MessengerData message, String... uniqueIdentities) {
    }
  }

  private static final class RecordingFileStorage implements FileStorage {
    private int saveCalls;

    @Override
    public void save(String fileId, String contentType, byte[] fileContent) {
      saveCalls++;
    }

    @Override
    public Optional<StoredFile> load(String fileId) {
      return Optional.empty();
    }
  }
}
