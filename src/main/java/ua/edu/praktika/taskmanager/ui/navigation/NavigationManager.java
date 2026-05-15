package ua.edu.praktika.taskmanager.ui.navigation;

import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.springframework.context.ApplicationContext;

/**
 * Відповідає за перемикання між вікнами застосунку.
 */
public class NavigationManager {
  private final ApplicationContext applicationContext;
  private Stage primaryStage;

  public NavigationManager(ApplicationContext applicationContext) {
    this.applicationContext = applicationContext;
  }

  public void setPrimaryStage(Stage primaryStage) {
    this.primaryStage = primaryStage;
    this.primaryStage.setMinWidth(1200);
    this.primaryStage.setMinHeight(760);
  }

  public void showLogin() {
    show("/fxml/login-view.fxml", "Вхід до системи");
  }

  public void showRegister() {
    show("/fxml/register-view.fxml", "Реєстрація");
  }

  public void showDashboard() {
    show("/fxml/dashboard-view.fxml", "Управління особистими завданнями");
  }

  private void show(String fxmlPath, String title) {
    try {
      FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
      loader.setControllerFactory(applicationContext::getBean);
      Parent root = loader.load();
      Scene scene = new Scene(root);
      scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
      primaryStage.setTitle(title);
      primaryStage.setScene(scene);
      primaryStage.show();
    } catch (IOException exception) {
      throw new IllegalStateException("Не вдалося відкрити вікно: " + fxmlPath, exception);
    }
  }
}
