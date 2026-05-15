package ua.edu.praktika.taskmanager.data.connection;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import javax.sql.DataSource;
import ua.edu.praktika.taskmanager.config.ApplicationProperties;

/**
 * Ліниво створює пул з'єднань до бази даних.
 */
public final class DataSourceFactory {
  private static volatile HikariDataSource instance;

  private DataSourceFactory() {}

  public static DataSource getInstance(ApplicationProperties properties) {
    if (instance == null) {
      synchronized (DataSourceFactory.class) {
        if (instance == null) {
          HikariConfig config = new HikariConfig();
          config.setJdbcUrl(properties.getRequired("app.datasource.url"));
          config.setUsername(properties.getRequired("app.datasource.username"));
          config.setPassword(properties.getRequired("app.datasource.password"));
          config.setDriverClassName(properties.getRequired("app.datasource.driver-class-name"));
          config.setMaximumPoolSize(properties.getInt("app.datasource.pool.max-size", 10));
          config.setMinimumIdle(properties.getInt("app.datasource.pool.min-idle", 2));
          config.setAutoCommit(properties.getBoolean("app.datasource.auto-commit", false));
          instance = new HikariDataSource(config);
        }
      }
    }
    return instance;
  }
}
