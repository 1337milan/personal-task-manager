package ua.edu.praktika.taskmanager.service.validation;

import java.time.LocalDate;
import java.util.Collection;
import ua.edu.praktika.taskmanager.service.exception.ValidationException;

/**
 * Централізована перевірка вхідних даних.
 */
public class AppValidator {

  public void requireText(String value, String fieldName) {
    if (value == null || value.isBlank()) {
      throw new ValidationException("Поле \"" + fieldName + "\" не може бути порожнім.");
    }
  }

  public void requireEmail(String value) {
    requireText(value, "Email");
    if (!value.contains("@") || value.startsWith("@") || value.endsWith("@")) {
      throw new ValidationException("Email має неправильний формат.");
    }
  }

  public void requirePassword(String value) {
    requireText(value, "Пароль");
    if (value.length() < 6) {
      throw new ValidationException("Пароль має містити щонайменше 6 символів.");
    }
  }

  public void requireDateNotTooOld(LocalDate date, String fieldName) {
    if (date != null && date.isBefore(LocalDate.now().minusYears(1))) {
      throw new ValidationException(
          "Дата у полі \"" + fieldName + "\" виглядає занадто старою для активного завдання.");
    }
  }

  public void requireCollection(Collection<?> value, String fieldName) {
    if (value == null) {
      throw new ValidationException("Колекція \"" + fieldName + "\" не може бути відсутньою.");
    }
  }
}
