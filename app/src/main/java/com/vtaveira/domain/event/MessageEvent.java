package com.vtaveira.domain.event;


public sealed interface MessageEvent {
  record LoginResponse(com.vtaveira.builds.java.LoginResponse response) implements MessageEvent {
  }

  record PrivateMessage(com.vtaveira.builds.java.ChatMessage message) implements MessageEvent {
  }

  record RegisterResponse(com.vtaveira.builds.java.RegisterResponse response) implements MessageEvent {
  }
}
