package com.vtaveira.infra.persistence.repository;

import com.vtaveira.domain.repository.FileStorage;
import com.vtaveira.domain.repository.dto.StoredFile;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public class LocalFileStorage implements FileStorage {

  private final Path directory;

  public LocalFileStorage() {
    var configuredDirectory = Optional.ofNullable(System.getProperty("EZY_CHAT_FILE_STORAGE_DIR"))
        .orElseGet(() -> System.getenv("EZY_CHAT_FILE_STORAGE_DIR"));
    this.directory = Path.of(Optional.ofNullable(configuredDirectory).orElse("files"))
        .toAbsolutePath()
        .normalize();

    try {
      Files.createDirectories(this.directory);
    } catch (IOException e) {
      throw new UncheckedIOException("could not create file storage directory", e);
    }
  }

  @Override
  public void save(String fileId, String contentType, byte[] fileContent) {
    try (var output = new DataOutputStream(Files.newOutputStream(this.pathFor(fileId)))) {
      output.writeUTF(contentType);
      output.writeInt(fileContent.length);
      output.write(fileContent);
    } catch (IOException e) {
      throw new UncheckedIOException("could not save file", e);
    }
  }

  @Override
  public Optional<StoredFile> load(String fileId) {
    var path = this.pathFor(fileId);
    if (!Files.exists(path)) {
      return Optional.empty();
    }

    try (var input = new DataInputStream(Files.newInputStream(path))) {
      var contentType = input.readUTF();
      var content = input.readNBytes(input.readInt());
      return Optional.of(new StoredFile(content, contentType, extensionOf(contentType)));
    } catch (IOException e) {
      throw new UncheckedIOException("could not load file", e);
    }
  }

  private Path pathFor(String fileId) {
    var path = this.directory.resolve(fileId).normalize();
    if (!path.startsWith(this.directory)) {
      throw new IllegalArgumentException("invalid file id");
    }
    return path;
  }

  private static String extensionOf(String contentType) {
    var separator = contentType.indexOf('/');
    return separator < 0 ? contentType : contentType.substring(separator + 1);
  }
}
