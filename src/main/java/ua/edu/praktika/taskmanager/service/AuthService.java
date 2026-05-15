package ua.edu.praktika.taskmanager.service;

import java.util.Optional;
import ua.edu.praktika.taskmanager.service.dto.AuthResultDto;
import ua.edu.praktika.taskmanager.service.dto.RegistrationRequestDto;
import ua.edu.praktika.taskmanager.service.dto.UserDto;

/**
 * Робота з входом, виходом і реєстрацією.
 */
public interface AuthService {
  AuthResultDto login(String username, String password);

  AuthResultDto register(RegistrationRequestDto request);

  void logout();

  Optional<UserDto> getCurrentUser();
}
