package ua.edu.praktika.taskmanager.ui.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import ua.edu.praktika.taskmanager.ui.navigation.NavigationManager;
import ua.edu.praktika.taskmanager.ui.viewmodel.LoginViewModel;

/**
 * Контролер вікна входу.
 */
@Component
@Scope("prototype")
public class LoginController {
  private final LoginViewModel viewModel;
  private final NavigationManager navigationManager;

  @FXML private TextField usernameField;
  @FXML private PasswordField passwordField;
  @FXML private Label messageLabel;
  @FXML private Button loginButton;

  public LoginController(LoginViewModel viewModel, NavigationManager navigationManager) {
    this.viewModel = viewModel;
    this.navigationManager = navigationManager;
  }

  @FXML
  public void initialize() {
    usernameField.textProperty().bindBidirectional(viewModel.usernameProperty());
    passwordField.textProperty().bindBidirectional(viewModel.passwordProperty());
    messageLabel.textProperty().bind(viewModel.messageProperty());
    loginButton.disableProperty().bind(viewModel.canLoginProperty().not());
  }

  @FXML
  public void handleLogin() {
    viewModel.login(navigationManager::showDashboard);
  }

  @FXML
  public void handleShowRegister() {
    navigationManager.showRegister();
  }
}
