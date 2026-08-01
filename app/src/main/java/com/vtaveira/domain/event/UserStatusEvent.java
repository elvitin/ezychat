package com.vtaveira.domain.event;

public record UserStatusEvent(String username, String fullName, String status) {
}
