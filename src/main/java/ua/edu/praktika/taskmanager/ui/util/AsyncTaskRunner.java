package ua.edu.praktika.taskmanager.ui.util;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.function.Consumer;
import javafx.beans.property.BooleanProperty;
import javafx.concurrent.Task;
import org.springframework.stereotype.Component;

/**
 * Запускає довгі операції у фоновому потоці, щоб UI не зависав.
 */
@Component
public class AsyncTaskRunner {
  private final ExecutorService executorService;

  public AsyncTaskRunner(ExecutorService executorService) {
    this.executorService = executorService;
  }

  public <T> void run(
      Callable<T> action,
      Consumer<T> onSuccess,
      Consumer<Throwable> onError,
      BooleanProperty busyProperty) {
    if (busyProperty != null) {
      busyProperty.set(true);
    }

    Task<T> task =
        new Task<>() {
          @Override
          protected T call() throws Exception {
            return action.call();
          }
        };

    task.setOnSucceeded(
        event -> {
          if (busyProperty != null) {
            busyProperty.set(false);
          }
          onSuccess.accept(task.getValue());
        });

    task.setOnFailed(
        event -> {
          if (busyProperty != null) {
            busyProperty.set(false);
          }
          onError.accept(task.getException());
        });

    executorService.submit(task);
  }
}
