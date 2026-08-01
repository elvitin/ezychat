package com.vtaveira.ui.util;

import com.vtaveira.EzyChatApp;
import com.vtaveira.infra.config.AppConfig;
import com.vtaveira.ui.controller.CleanableController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import lombok.experimental.UtilityClass;

import java.io.IOException;
import java.util.Optional;
import java.util.function.Consumer;

@UtilityClass
public class FXMLLoaderUtil {

  private double previousWidth;
  private double previousHeight;

  public FXMLLoader createLoader(String fxmlPath) {
    return new FXMLLoader(EzyChatApp.class.getResource("fxml/" + fxmlPath));
  }

  public Scene loadScene(String fxmlName) throws IOException {
    return loadScene(fxmlName, _ -> {});
  }

  public Scene loadScene(String fxmlName, Consumer<Object> controllerInitializer) throws IOException {
    var loader = createLoader(fxmlName);
    Parent root = loader.load();
    var scene = new Scene(root, Optional.of(previousWidth).orElse(AppConfig.initialWidth()), Optional.of(previousHeight).orElse(AppConfig.initialHeight()));
    Object controller = loader.getController();
    controllerInitializer.accept(controller);
    if (controller instanceof CleanableController) scene.setUserData(controller);
    return scene;
  }

  public void changeScene(Stage stage, String fxmlPath) throws IOException {
    changeScene(stage, fxmlPath, _ -> {});
  }

  public void changeScene(Stage stage, String fxmlPath, Consumer<Object> controllerInitializer) throws IOException {
    var oldScene = stage.getScene();

    Optional.ofNullable(oldScene).ifPresent(scene -> {
      previousWidth = scene.getWidth();
      previousHeight = scene.getHeight();
    });

    if (oldScene != null && oldScene.getUserData() instanceof CleanableController cleanable) cleanable.cleanup();

    var scene = loadScene(fxmlPath, controllerInitializer);
    stage.setScene(scene);
  }
}
