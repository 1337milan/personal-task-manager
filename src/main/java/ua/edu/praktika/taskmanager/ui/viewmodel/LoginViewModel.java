package ua.edu.praktika.taskmanager.ui.viewmodel;

import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import ua.edu.praktika.taskmanager.service.TaskManagerFacade;
import ua.edu.praktika.taskmanager.ui.util.AsyncTaskRunner;

/**
 * ViewModel для вікна входу.
 */
@Component
@Scope("prototype")
public class LoginViewModel {
  private final TaskManagerFacade facade;
  private final AsyncTaskRunner asyncTaskRunner;
  private final StringProperty username = new SimpleStringProperty("");
  private final StringProperty password = new SimpleStringProperty("");
  private final StringProperty message = new SimpleStringProperty("");
  private final BooleanProperty busy = new SimpleBooleanProperty(false);
  private final BooleanBinding canLogin =
      username.isNotEmpty().and(password.isNotEmpty()).and(busy.not());

  public LoginViewModel(TaskManagerFacade facade, AsyncTaskRunner asyncTaskRunner) {
    this.facade = facade;
    this.asyncTaskRunner = asyncTaskRunner;
  }

  public void login(Runnable onSuccess) {
    message.set("");
    asyncTaskRunner.run(
        () -> facade.login(username.get(), password.get()),
        result -> {
          message.set(result.getMessage());
          password.set("");
          if (result.isSuccess()) {
            onSuccess.run();
          }
        },
        error -> message.set(error.getMessage()),
        busy);
  }

  public StringProperty usernameProperty() {
    return username;
  }

  public StringProperty passwordProperty() {
    return password;
  }

  public StringProperty messageProperty() {
    return message;
  }

  public BooleanProperty busyProperty() {
    return busy;
  }

  public BooleanBinding canLoginProperty() {
    return canLogin;
  }
}
