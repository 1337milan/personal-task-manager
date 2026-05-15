package ua.edu.praktika.taskmanager.service.exception;

/**
 * Помилка бізнес-логіки.
 */
public class BusinessException extends RuntimeException {
  public BusinessException(String message) {
    super(message);
  }
}
