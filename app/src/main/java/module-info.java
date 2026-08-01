module com.vtaveira.ui {
  requires com.vtaveira.common;
  requires com.google.protobuf;
  requires javafx.controls;
  requires javafx.fxml;
  requires javafx.web;
  requires java.logging;
  requires org.slf4j;
  requires static lombok;

  opens com.vtaveira.ui.controller to javafx.fxml;
  opens com.vtaveira.ui.components to javafx.fxml;
  exports com.vtaveira;
  exports com.vtaveira.ui.components;
}
