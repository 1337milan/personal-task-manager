package ua.edu.praktika.taskmanager.data.connection;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;
import javax.sql.DataSource;
import ua.edu.praktika.taskmanager.config.ApplicationProperties;

/**
 * Створює таблиці та тестові записи при старті програми.
 */
public class DatabaseInitializer {
  private final DataSource dataSource;
  private final ApplicationProperties properties;
  private final String schemaScriptPath;
  private final String seedScriptPath;

  public DatabaseInitializer(
      DataSource dataSource,
      ApplicationProperties properties,
      String schemaScriptPath,
      String seedScriptPath) {
    this.dataSource = dataSource;
    this.properties = properties;
    this.schemaScriptPath = schemaScriptPath;
    this.seedScriptPath = seedScriptPath;
  }

  public void initialize() {
    executeScript(schemaScriptPath);
    if (properties.getBoolean("app.seed.enabled", true) && isUsersTableEmpty()) {
      executeScript(seedScriptPath);
    }
  }

  private boolean isUsersTableEmpty() {
    try (Connection connection = dataSource.getConnection();
        Statement statement = connection.createStatement()) {
      var resultSet = statement.executeQuery("select count(*) from users");
      resultSet.next();
      return resultSet.getInt(1) == 0;
    } catch (SQLException exception) {
      return true;
    }
  }

  private void executeScript(String resourcePath) {
    String script = readResource(resourcePath);
    try (Connection connection = dataSource.getConnection();
        Statement statement = connection.createStatement()) {
      for (String command : script.split(";")) {
        String trimmed = command.trim();
        if (!trimmed.isEmpty()) {
          statement.execute(trimmed);
        }
      }
      connection.commit();
    } catch (SQLException exception) {
      throw new IllegalStateException("Не вдалося виконати SQL-скрипт: " + resourcePath, exception);
    }
  }

  private String readResource(String resourcePath) {
    try (InputStream inputStream = getClass().getResourceAsStream(resourcePath)) {
      if (inputStream == null) {
        throw new IllegalStateException("Не вдалося знайти ресурс: " + resourcePath);
      }
      try (BufferedReader reader =
          new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
        return reader.lines().collect(Collectors.joining("\n"));
      }
    } catch (IOException exception) {
      throw new IllegalStateException("Не вдалося прочитати ресурс: " + resourcePath, exception);
    }
  }
}
