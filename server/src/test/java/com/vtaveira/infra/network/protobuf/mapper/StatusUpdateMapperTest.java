package com.vtaveira.infra.network.protobuf.mapper;

import com.vtaveira.domain.model.UserStatus;
import com.vtaveira.domain.usecases.dto.StatusUpdate;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;

public class StatusUpdateMapperTest {

  @Test
  public void mapsUsernameFullNameAndStatus() {
    var status = new StatusUpdate("alice", "Alice", UserStatus.ONLINE);
    var mapper = new StatusUpdateMapper();

    var restored = mapper.fromProto(mapper.toProto(status));

    assertEquals(restored, status);
  }
}
