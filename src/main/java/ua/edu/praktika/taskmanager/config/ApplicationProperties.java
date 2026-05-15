package ua.edu.praktika.taskmanager.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import java.util.Properties;

/**
 * Простий клас для читання налаштувань з файлу властивостей.
 */
public final class ApplicationProperties {
  private final Properties properties;

  private ApplicationProperties(Properties properties) {
    this.properties = properties;
  }

  public static ApplicationProperties load(String resourceName) {
    Properties properties = new Properties();
    try (InputStream inputStream =
        ApplicationProperties.class.getClassLoader().getResourceAsStream(resourceName)) {
      if (inputStream == null) {
        throw new IllegalStateException("Не вдалося знайти файл налаштувань: " + resourceName);
      }
      properties.load(inputStream);
      return new ApplicationProperties(properties);
    } catch (IOException exception) {
      throw new IllegalStateException("Не вдалося прочитати файл налаштувань", exception);
    }
  }

  public String getRequired(String key) {
    return Objects.requireNonNull(properties.getProperty(key), "Відсутня властивість: " + key);
  }

  public String get(String key, String defaultValue) {
    return properties.getProperty(key, defaultValue);
  }

  public int getInt(String key, int defaultValue) {
    String rawValue = properties.getProperty(key);
    return rawValue == null ? defaultValue : Integer.parseInt(rawValue);
  }

  public boolean getBoolean(String key, boolean defaultValue) {
    String rawValue = properties.getProperty(key);
    return rawValue == null ? defaultValue : Boolean.parseBoolean(rawValue);
  }
}
