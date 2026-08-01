package com.vtaveira.client.network;

import com.vtaveira.builds.java.WrapperMessage;
import com.vtaveira.domain.event.EventBus;
import com.vtaveira.domain.event.MessageEvent;
import com.vtaveira.domain.event.UserStatusEvent;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@NoArgsConstructor
public class ProtobufHandler {

  private static ProtobufHandler instance;
  private final EventBus eventBus = EventBus.getInstance();

  public static synchronized ProtobufHandler getInstance() {
    if (ProtobufHandler.instance == null) {
      ProtobufHandler.instance = new ProtobufHandler();
    }
    return ProtobufHandler.instance;
  }

  public void handleIncomingMessage(WrapperMessage message) {
    switch (message.getPayloadCase()) {
      case LOGINRESPONSE -> this.handleLoginResponse(message);
      case CHATMESSAGE -> this.handleChatMessage(message);
      case REGISTERRESPONSE -> this.handleRegisterResponse(message);
      case USERSTATUSUPDATE -> this.handleUserStatusUpdate(message);
      case PRIVATEMESSAGERESPONSE -> log.debug("private message sent: {}", message.getPrivateMessageResponse());
      default -> log.warn("unrecognized message type: {}", message.getPayloadCase());
    }
  }

  private void handleLoginResponse(WrapperMessage message) {
    var loginResponse = message.getLoginResponse();
    eventBus.publish(new MessageEvent.LoginResponse(loginResponse));
  }

  private void handleChatMessage(WrapperMessage message) {
    eventBus.publish(new MessageEvent.PrivateMessage(message.getChatMessage()));
  }

  private void handleRegisterResponse(WrapperMessage message) {
    eventBus.publish(new MessageEvent.RegisterResponse(message.getRegisterResponse()));
  }

  private void handleUserStatusUpdate(WrapperMessage message) {
    var statusUpdate = message.getUserStatusUpdate();
    eventBus.publish(new UserStatusEvent(
        statusUpdate.getUsername(),
        statusUpdate.getFullName(),
        statusUpdate.getStatus()
    ));
  }

}
