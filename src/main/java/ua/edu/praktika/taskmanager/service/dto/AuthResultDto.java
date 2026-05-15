package ua.edu.praktika.taskmanager.service.dto;

/**
 * Результат входу або реєстрації.
 */
public class AuthResultDto {
  private boolean success;
  private String message;
  private UserDto user;

  public boolean isSuccess() {
    return success;
  }

  public void setSuccess(boolean success) {
    this.success = success;
  }

  public String getMessage() {
    return message;
  }

  public void setMessage(String message) {
    this.message = message;
  }

  public UserDto getUser() {
    return user;
  }

  public void setUser(UserDto user) {
    this.user = user;
  }
}
