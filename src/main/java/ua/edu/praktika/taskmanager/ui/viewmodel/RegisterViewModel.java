package ua.edu.praktika.taskmanager.ui.viewmodel;

import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import ua.edu.praktika.taskmanager.service.TaskManagerFacade;
import ua.edu.praktika.taskmanager.service.dto.RegistrationRequestDto;
import ua.edu.praktika.taskmanager.ui.util.AsyncTaskRunner;

/**
 * ViewModel для вікна реєстрації.
 */
@Component
@Scope("prototype")
public class RegisterViewModel {
  private final TaskManagerFacade facade;
  private final AsyncTaskRunner asyncTaskRunner;
  private final StringProperty username = new SimpleStringProperty("");
  private final StringProperty displayName = new SimpleStringProperty("");
  private final StringProperty email = new SimpleStringProperty("");
  private final StringProperty password = new SimpleStringProperty("");
  private final StringProperty confirmPassword = new SimpleStringProperty("");
  private final StringProperty message = new SimpleStringProperty("");
  private final BooleanProperty busy = new SimpleBooleanProperty(false);
  private final BooleanBinding canRegister =
      username
          .isNotEmpty()
          .and(displayName.isNotEmpty())
          .and(email.isNotEmpty())
          .and(password.isNotEmpty())
          .and(confirmPassword.isNotEmpty())
          .and(busy.not());

  public RegisterViewModel(TaskManagerFacade facade, AsyncTaskRunner asyncTaskRunner) {
    this.facade = facade;
    this.asyncTaskRunner = asyncTaskRunner;
  }

  public void register(Runnable onSuccess) {
    message.set("");
    asyncTaskRunner.run(
        () -> facade.register(buildRequest()),
        result -> {
          message.set(result.getMessage());
          password.set("");
          confirmPassword.set("");
          if (result.isSuccess()) {
            onSuccess.run();
          }
        },
        error -> message.set(error.getMessage()),
        busy);
  }

  private RegistrationRequestDto buildRequest() {
    RegistrationRequestDto request = new RegistrationRequestDto();
    request.setUsername(username.get());
    request.setDisplayName(displayName.get());
    request.setEmail(email.get());
    request.setPassword(password.get());
    request.setConfirmPassword(confirmPassword.get());
    return request;
  }

  public StringProperty usernameProperty() {
    return username;
  }

  public StringProperty displayNameProperty() {
    return displayName;
  }

  public StringProperty emailProperty() {
    return email;
  }

  public StringProperty passwordProperty() {
    return password;
  }

  public StringProperty confirmPasswordProperty() {
    return confirmPassword;
  }

  public StringProperty messageProperty() {
    return message;
  }

  public BooleanProperty busyProperty() {
    return busy;
  }

  public BooleanBinding canRegisterProperty() {
    return canRegister;
  }
}
