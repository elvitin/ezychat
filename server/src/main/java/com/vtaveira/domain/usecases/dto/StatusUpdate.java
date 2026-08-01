package com.vtaveira.domain.usecases.dto;

import com.vtaveira.domain.gateways.MessengerData;
import com.vtaveira.domain.model.UserStatus;

public record StatusUpdate(
    String username,
    String fullName,
    UserStatus status
) implements MessengerData {}
