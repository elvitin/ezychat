package com.vtaveira.domain.usecases;

import com.vtaveira.domain.gateways.Messenger;
import com.vtaveira.domain.model.Message;
import com.vtaveira.domain.model.User;
import com.vtaveira.domain.model.UserStatus;
import com.vtaveira.domain.repository.MessageRepository;
import com.vtaveira.domain.repository.UserRepository;
import com.vtaveira.domain.usecases.dto.*;
import com.vtaveira.domain.usecases.interfaces.DomainUseCase;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class Authorization implements DomainUseCase<UserToAuth> {


  private final UserRepository userRepository;
  private final MessageRepository messageRepository;
  private final Messenger messenger;

  public Authorization(
      UserRepository userRepository,
      MessageRepository messageRepository,
      Messenger messenger
  ) {
    this.userRepository = userRepository;
    this.messenger = messenger;
    this.messageRepository = messageRepository;
  }

  @Override
  public void execute(UserToAuth userToAuth) {
    var username = userToAuth.username();
    var password = userToAuth.password();

    Optional<User> userOpt = this.userRepository.findByUsername(username);

    if (userOpt.isEmpty()) {
      messenger.sent(new LoginResult(false, LoginStatus.USER_NOT_FOUND));
      return;
    }

    var user = userOpt.get();
    var pass = user.getPassword();
    if (pass.isEqualTo(password)) {
      this.messenger.markAsAvailable(username);
      this.announcePresence(user);
      this.restorePendingMessages(username);
      return;
    }

    messenger.sent(new LoginResult(false, LoginStatus.INVALID_PASSWORD));
  }

  private void announcePresence(User user) {
    var usernames = this.userRepository.findAll().stream()
        .map(User::getUsername)
        .filter(username -> !username.equals(user.getUsername()))
        .toArray(String[]::new);
    this.messenger.sentTo(new StatusUpdate(user.getUsername(), user.getFullName(), UserStatus.ONLINE), usernames);
  }

  private void restorePendingMessages(String username) {
    var groups = this.getPendingMessagesGroupedByConversation(username);
    messenger.sent(new GroupedMessages(groups));
  }

  public Map<UserKey, List<Message>> getPendingMessagesGroupedByConversation(String username) {
    var pendingMessages = this.messageRepository.getAllUndelivered(username).stream().collect(Collectors.groupingBy(
        message -> {
          var sender = message.getSender();
          var receiver = message.getReceiver();
          return sender.getUsername().equals(username)
              ? new UserKey(receiver.getUsername(), receiver.getFullName())
              : new UserKey(sender.getUsername(), sender.getFullName());
        }, LinkedHashMap::new, Collectors.toList()));

    return this.userRepository.findAll().stream()
        .filter(user -> !user.getUsername().equals(username))
        .collect(Collectors.toMap(
            user -> new UserKey(user.getUsername(), user.getFullName()),
            user -> pendingMessages.entrySet().stream()
                .filter(entry -> entry.getKey().username().equals(user.getUsername()))
                .findFirst()
                .map(Map.Entry::getValue)
                .orElseGet(List::of),
            (left, right) -> left,
            LinkedHashMap::new
        ));
  }
}
