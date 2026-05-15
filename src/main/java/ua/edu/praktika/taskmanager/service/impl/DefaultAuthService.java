package ua.edu.praktika.taskmanager.service.impl;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ua.edu.praktika.taskmanager.data.entity.RoleEntity;
import ua.edu.praktika.taskmanager.data.entity.UserEntity;
import ua.edu.praktika.taskmanager.data.repository.RoleRepository;
import ua.edu.praktika.taskmanager.data.repository.UserRepository;
import ua.edu.praktika.taskmanager.service.AuthService;
import ua.edu.praktika.taskmanager.service.SessionManager;
import ua.edu.praktika.taskmanager.service.dto.AuthResultDto;
import ua.edu.praktika.taskmanager.service.dto.RegistrationRequestDto;
import ua.edu.praktika.taskmanager.service.dto.UserDto;
import ua.edu.praktika.taskmanager.service.exception.BusinessException;
import ua.edu.praktika.taskmanager.service.validation.AppValidator;

/**
 * Реалізація аутентифікації та реєстрації.
 */
@Service
public class DefaultAuthService implements AuthService {
  private final UserRepository userRepository;
  private final RoleRepository roleRepository;
  private final PasswordEncoder passwordEncoder;
  private final AppValidator validator;
  private final SessionManager sessionManager = SessionManager.getInstance();

  public DefaultAuthService(
      UserRepository userRepository,
      RoleRepository roleRepository,
      PasswordEncoder passwordEncoder,
      AppValidator validator) {
    this.userRepository = userRepository;
    this.roleRepository = roleRepository;
    this.passwordEncoder = passwordEncoder;
    this.validator = validator;
  }

  @Override
  public AuthResultDto login(String username, String password) {
    validator.requireText(username, "Логін");
    validator.requirePassword(password);

    UserEntity user =
        userRepository
            .findByUsername(username)
            .orElseThrow(() -> new BusinessException("Користувача з таким логіном не знайдено."));
    user.setRoles(new java.util.LinkedHashSet<>(roleRepository.findByUserId(user.getId())));

    if (!user.isActive()) {
      throw new BusinessException("Обліковий запис вимкнений.");
    }
    if (!passwordMatches(password, user.getPasswordHash())) {
      throw new BusinessException("Неправильний пароль.");
    }

    UserDto userDto = toDto(user);
    sessionManager.setCurrentUser(userDto);
    AuthResultDto result = new AuthResultDto();
    result.setSuccess(true);
    result.setMessage("Вхід виконано успішно.");
    result.setUser(userDto);
    return result;
  }

  @Override
  public AuthResultDto register(RegistrationRequestDto request) {
    validator.requireText(request.getUsername(), "Логін");
    validator.requireText(request.getDisplayName(), "Ім'я");
    validator.requireEmail(request.getEmail());
    validator.requirePassword(request.getPassword());

    if (!request.getPassword().equals(request.getConfirmPassword())) {
      throw new BusinessException("Паролі не співпадають.");
    }
    if (userRepository.findByUsername(request.getUsername()).isPresent()) {
      throw new BusinessException("Логін уже зайнятий.");
    }
    if (userRepository.findByEmail(request.getEmail()).isPresent()) {
      throw new BusinessException("Email уже використовується.");
    }

    UserEntity entity = new UserEntity();
    entity.setUsername(request.getUsername().trim());
    entity.setDisplayName(request.getDisplayName().trim());
    entity.setEmail(request.getEmail().trim().toLowerCase());
    entity.setPasswordHash(passwordEncoder.encode(request.getPassword()));
    entity.setActive(true);
    UserEntity savedUser = userRepository.save(entity);

    RoleEntity userRole =
        roleRepository
            .findByName("USER")
            .orElseThrow(() -> new BusinessException("Базова роль USER не знайдена."));
    userRepository.assignRole(savedUser.getId(), userRole.getId());
    savedUser.setRoles(new java.util.LinkedHashSet<>(List.of(userRole)));

    AuthResultDto result = new AuthResultDto();
    result.setSuccess(true);
    result.setMessage("Реєстрація завершена. Тепер можна увійти.");
    result.setUser(toDto(savedUser));
    return result;
  }

  @Override
  public void logout() {
    sessionManager.clear();
  }

  @Override
  public Optional<UserDto> getCurrentUser() {
    return sessionManager.getCurrentUser();
  }

  private UserDto toDto(UserEntity entity) {
    UserDto dto = new UserDto();
    dto.setId(entity.getId());
    dto.setUsername(entity.getUsername());
    dto.setDisplayName(entity.getDisplayName());
    dto.setEmail(entity.getEmail());
    dto.setActive(entity.isActive());
    dto.setRoles(entity.getRoles().stream().map(RoleEntity::getName).collect(Collectors.toList()));
    return dto;
  }

  private boolean passwordMatches(String rawPassword, String storedPassword) {
    if (storedPassword != null && storedPassword.startsWith("$2")) {
      return passwordEncoder.matches(rawPassword, storedPassword);
    }
    return storedPassword != null && storedPassword.equals(rawPassword);
  }
}
