package ua.edu.praktika.taskmanager.data.repository;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;
import java.util.stream.Collectors;
import javax.sql.DataSource;
import org.junit.jupiter.api.AfterEach;

/**
 * Базовий клас для тестів репозиторіїв з H2 у пам'яті.
 */
public abstract class RepositoryTestSupport {
  private HikariDataSource dataSource;

  protected DataSource createDataSource() {
    HikariConfig config = new HikariConfig();
    config.setJdbcUrl(
        "jdbc:h2:mem:testdb_"
            + UUID.randomUUID()
            + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE");
    config.setUsername("sa");
    config.setPassword("");
    config.setDriverClassName("org.h2.Driver");
    config.setAutoCommit(false);
    dataSource = new HikariDataSource(config);
    runScript("/db/test-schema.sql");
    runScript("/db/test-data.sql");
    return dataSource;
  }

  protected void runScript(String resourcePath) {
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
      throw new IllegalStateException("Не вдалося виконати скрипт " + resourcePath, exception);
    }
  }

  private String readResource(String resourcePath) {
    try (InputStream inputStream = getClass().getResourceAsStream(resourcePath)) {
      if (inputStream == null) {
        throw new IllegalStateException("Не знайдено ресурс " + resourcePath);
      }
      try (BufferedReader reader =
          new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
        return reader.lines().collect(Collectors.joining("\n"));
      }
    } catch (IOException exception) {
      throw new IllegalStateException("Не вдалося прочитати ресурс " + resourcePath, exception);
    }
  }

  @AfterEach
  void closeDataSource() {
    if (dataSource != null) {
      dataSource.close();
    }
  }
}
