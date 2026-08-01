package com.vtaveira.ui.controller;

import com.vtaveira.builds.java.Conversation;
import com.vtaveira.builds.java.LoginResponse;
import com.vtaveira.builds.java.WrapperMessage;
import com.vtaveira.client.network.NetworkClient;
import com.vtaveira.domain.event.EventBus;
import com.vtaveira.domain.event.MessageEvent;
import com.vtaveira.domain.event.UserStatusEvent;
import com.vtaveira.util.ResourcesLoader;
import com.vtaveira.ui.components.ChatMessage;
import com.vtaveira.ui.components.FriendProfile;
import com.vtaveira.ui.components.RoundedImage;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.io.ByteArrayInputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.function.Consumer;

public class MainChatController implements Initializable, CleanableController {

  private final EventBus eventBus = EventBus.getInstance();
  private final NetworkClient networkClient = NetworkClient.getInstance();
  private final Map<String, FriendProfile> contacts = new LinkedHashMap<>();
  private final Map<String, String> fullNames = new HashMap<>();
  private final Map<String, String> statuses = new HashMap<>();
  private final Map<String, Image> profilePictures = new HashMap<>();
  private final Map<String, List<MessageView>> messagesByContact = new HashMap<>();
  private String currentUsername;
  private String selectedContact;

  @FXML
  private VBox chatHistory;
  @FXML
  private VBox chatContainer;
  @FXML
  private Text selectedUsername;
  @FXML
  private Text selectedDetails;
  @FXML
  private RoundedImage selectedProfileImage;
  @FXML
  private VBox messagesContainer;
  @FXML
  private TextField messageInput;
  @FXML
  private Button sendButton;

  private final Consumer<MessageEvent.PrivateMessage> privateMessageHandler = this::handlePrivateMessage;
  private final Consumer<UserStatusEvent> userStatusHandler = this::handleUserStatus;

  @Override
  public void initialize(URL location, ResourceBundle resources) {
    this.setupBackground();
    this.eventBus.subscribe(MessageEvent.PrivateMessage.class, this.privateMessageHandler);
    this.eventBus.subscribe(UserStatusEvent.class, this.userStatusHandler);
    this.sendButton.setOnAction(_ -> this.sendMessage());
    this.messageInput.setOnAction(_ -> this.sendMessage());
  }

  private void setupBackground() {
    var backgroundImage = new BackgroundImage(
        ResourcesLoader.loadImageFromAssets("background.png"),
        BackgroundRepeat.REPEAT,
        BackgroundRepeat.REPEAT,
        BackgroundPosition.DEFAULT,
        BackgroundSize.DEFAULT
    );
    this.chatContainer.setBackground(new Background(backgroundImage));
  }

  public void initializeSession(String username, LoginResponse response) {
    this.currentUsername = username;
    response.getConversationList().forEach(this::loadConversation);
    if (this.selectedContact == null && !this.contacts.isEmpty()) {
      this.selectContact(this.contacts.keySet().iterator().next());
    }
  }

  private void loadConversation(Conversation conversation) {
    var username = conversation.getToUsername();
    var profile = this.addContact(username, conversation.getFriendFullName(), "");
    if (conversation.hasFile() && !conversation.getFile().getData().isEmpty()) {
      var image = new Image(new ByteArrayInputStream(conversation.getFile().getData().toByteArray()));
      this.profilePictures.put(username, image);
      profile.setProfilePicture(image);
    }
    conversation.getMessagesList().forEach(message -> this.addMessage(
        username,
        new MessageView(message.getId(), message.getContent(), message.getFromMe())
    ));
  }

  private void handleUserStatus(UserStatusEvent event) {
    if (event.username().equals(this.currentUsername)) {
      return;
    }

    Platform.runLater(() -> this.addContact(event.username(), event.fullName(), event.status()));
  }

  private void handlePrivateMessage(MessageEvent.PrivateMessage event) {
    var message = event.message();
    var contact = message.getUsername().equals(this.currentUsername)
        ? message.getToUsername()
        : message.getUsername();

    if (contact.isBlank()) {
      return;
    }

    Platform.runLater(() -> {
      this.addContact(contact, message.getFullName(), "");
      this.addMessage(contact, new MessageView(
          message.getId(),
          message.getContent(),
          message.getUsername().equals(this.currentUsername)
      ));
      if (contact.equals(this.selectedContact)) {
        this.renderMessages();
      }
    });
  }

  private FriendProfile addContact(String username, String fullName, String status) {
    if (username == null || username.isBlank() || username.equals(this.currentUsername)) {
      return null;
    }

    var displayName = fullName == null || fullName.isBlank() ? username : fullName;
    var knownName = this.fullNames.putIfAbsent(username, displayName);
    var contactName = knownName == null ? displayName : knownName;
    if (status != null && !status.isBlank()) {
      this.statuses.put(username, status);
    }
    var contactStatus = this.statuses.getOrDefault(username, "");
    var profile = this.contacts.computeIfAbsent(username, key -> {
      var contact = new FriendProfile(key, this.contactDetails(contactName, contactStatus), () -> this.selectContact(key));
      this.chatHistory.getChildren().add(contact);
      return contact;
    });
    profile.setStatusContent(this.contactDetails(contactName, contactStatus));
    if (username.equals(this.selectedContact)) {
      this.selectedDetails.setText(this.contactDetails(contactName, contactStatus));
      this.selectedProfileImage.setImage(this.profilePictures.get(username));
    }
    return profile;
  }

  private String contactDetails(String fullName, String status) {
    return status == null || status.isBlank()
        ? fullName
        : fullName + " · " + status.toLowerCase();
  }

  private void selectContact(String username) {
    this.selectedContact = username;
    this.selectedUsername.setText(username);
    this.selectedDetails.setText(this.contactDetails(
        this.fullNames.getOrDefault(username, username),
        this.statuses.getOrDefault(username, "")
    ));
    this.selectedProfileImage.setImage(this.profilePictures.get(username));
    this.renderMessages();
  }

  private void addMessage(String username, MessageView message) {
    this.messagesByContact.computeIfAbsent(username, _ -> new ArrayList<>()).add(message);
  }

  private void renderMessages() {
    this.messagesContainer.getChildren().setAll(
        this.messagesByContact.getOrDefault(this.selectedContact, List.of()).stream()
            .map(message -> new ChatMessage(message.content(), message.fromMe()))
            .toList()
    );
  }

  private void sendMessage() {
    var content = this.messageInput.getText().trim();
    if (this.selectedContact == null || content.isEmpty()) {
      return;
    }

    var request = com.vtaveira.builds.java.PrivateMessageRequest.newBuilder()
        .setToUsername(this.selectedContact)
        .setContent(content)
        .build();
    this.networkClient.sendMessage(WrapperMessage.newBuilder().setPrivateMessageRequest(request).build());
    this.messageInput.clear();
  }

  @Override
  public void cleanup() {
    this.eventBus.unsubscribe(MessageEvent.PrivateMessage.class, this.privateMessageHandler);
    this.eventBus.unsubscribe(UserStatusEvent.class, this.userStatusHandler);
  }

  private record MessageView(long id, String content, boolean fromMe) {}
}
