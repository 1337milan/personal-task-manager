package ua.edu.praktika.taskmanager.config;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.sql.DataSource;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import ua.edu.praktika.taskmanager.data.connection.DataSourceFactory;
import ua.edu.praktika.taskmanager.data.connection.DatabaseInitializer;
import ua.edu.praktika.taskmanager.service.validation.AppValidator;
import ua.edu.praktika.taskmanager.ui.navigation.NavigationManager;

/**
 * Центральна конфігурація застосунку.
 */
@Configuration
@ComponentScan(basePackages = "ua.edu.praktika.taskmanager")
public class AppConfig {

  @Bean
  public ApplicationProperties applicationProperties() {
    return ApplicationProperties.load("app.properties");
  }

  @Bean(destroyMethod = "close")
  public DataSource dataSource(ApplicationProperties properties) {
    return DataSourceFactory.getInstance(properties);
  }

  @Bean(initMethod = "initialize")
  public DatabaseInitializer databaseInitializer(
      DataSource dataSource, ApplicationProperties properties) {
    return new DatabaseInitializer(dataSource, properties, "/db/schema.sql", "/db/data.sql");
  }

  @Bean(destroyMethod = "shutdown")
  public ExecutorService executorService() {
    return Executors.newCachedThreadPool();
  }

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  public AppValidator appValidator() {
    return new AppValidator();
  }

  @Bean
  public NavigationManager navigationManager(ApplicationContext applicationContext) {
    return new NavigationManager(applicationContext);
  }
}
