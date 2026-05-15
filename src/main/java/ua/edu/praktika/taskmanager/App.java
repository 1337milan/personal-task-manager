package ua.edu.praktika.taskmanager;

import javafx.application.Application;
import javafx.stage.Stage;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import ua.edu.praktika.taskmanager.config.AppConfig;
import ua.edu.praktika.taskmanager.ui.navigation.NavigationManager;

/**
 * Головна точка входу в настільний застосунок.
 */
public class App extends Application {
  private AnnotationConfigApplicationContext context;

  @Override
  public void init() {
    context = new AnnotationConfigApplicationContext(AppConfig.class);
  }

  @Override
  public void start(Stage primaryStage) {
    NavigationManager navigationManager = context.getBean(NavigationManager.class);
    navigationManager.setPrimaryStage(primaryStage);
    navigationManager.showLogin();
  }

  @Override
  public void stop() {
    if (context != null) {
      context.close();
    }
  }

  public static void main(String[] args) {
    launch(args);
  }
}
