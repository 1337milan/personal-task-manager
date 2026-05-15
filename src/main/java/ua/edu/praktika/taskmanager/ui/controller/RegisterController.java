package ua.edu.praktika.taskmanager.ui.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import ua.edu.praktika.taskmanager.ui.navigation.NavigationManager;
import ua.edu.praktika.taskmanager.ui.viewmodel.RegisterViewModel;

/**
 * Контролер вікна реєстрації.
 */
@Component
@Scope("prototype")
public class RegisterController {
  private final RegisterViewModel viewModel;
  private final NavigationManager navigationManager;

  @FXML private TextField usernameField;
  @FXML private TextField displayNameField;
  @FXML private TextField emailField;
  @FXML private PasswordField passwordField;
  @FXML private PasswordField confirmPasswordField;
  @FXML private Label messageLabel;
  @FXML private Button registerButton;

  public RegisterController(RegisterViewModel viewModel, NavigationManager navigationManager) {
    this.viewModel = viewModel;
    this.navigationManager = navigationManager;
  }

  @FXML
  public void initialize() {
    usernameField.textProperty().bindBidirectional(viewModel.usernameProperty());
    displayNameField.textProperty().bindBidirectional(viewModel.displayNameProperty());
    emailField.textProperty().bindBidirectional(viewModel.emailProperty());
    passwordField.textProperty().bindBidirectional(viewModel.passwordProperty());
    confirmPasswordField.textProperty().bindBidirectional(viewModel.confirmPasswordProperty());
    messageLabel.textProperty().bind(viewModel.messageProperty());
    registerButton.disableProperty().bind(viewModel.canRegisterProperty().not());
  }

  @FXML
  public void handleRegister() {
    viewModel.register(navigationManager::showLogin);
  }

  @FXML
  public void handleBack() {
    navigationManager.showLogin();
  }
}
