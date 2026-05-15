package ua.edu.praktika.taskmanager.service;

import java.util.Optional;
import ua.edu.praktika.taskmanager.service.dto.UserDto;

/**
 * Зберігає поточного користувача у пам'яті програми.
 */
public final class SessionManager {
  private static final SessionManager INSTANCE = new SessionManager();
  private UserDto currentUser;

  private SessionManager() {}

  public static SessionManager getInstance() {
    return INSTANCE;
  }

  public synchronized void setCurrentUser(UserDto currentUser) {
    this.currentUser = currentUser;
  }

  public synchronized Optional<UserDto> getCurrentUser() {
    return Optional.ofNullable(currentUser);
  }

  public synchronized void clear() {
    currentUser = null;
  }
}
