package ua.edu.praktika.taskmanager.service.exception;

/**
 * Помилка перевірки даних.
 */
public class ValidationException extends RuntimeException {
  public ValidationException(String message) {
    super(message);
  }
}
