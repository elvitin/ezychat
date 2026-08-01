package com.vtaveira.infra.persistence.repository;

import com.vtaveira.domain.repository.FileStorage;

import java.util.Optional;

public final class FileStorageFactory {

  private FileStorageFactory() {}

  public static FileStorage create() {
    return s3Endpoint().isPresent() ? new AwsS3Storage() : new LocalFileStorage();
  }

  private static Optional<String> s3Endpoint() {
    return Optional.ofNullable(System.getProperty("EZY_CHAT_S3_ENDPOINT"))
        .or(() -> Optional.ofNullable(System.getenv("EZY_CHAT_S3_ENDPOINT")))
        .filter(endpoint -> !endpoint.isBlank());
  }
}
