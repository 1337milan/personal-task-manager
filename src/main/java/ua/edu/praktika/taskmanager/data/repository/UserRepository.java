package ua.edu.praktika.taskmanager.data.repository;

import java.util.List;
import java.util.Optional;
import ua.edu.praktika.taskmanager.data.entity.UserEntity;

/**
 * Репозиторій користувачів.
 */
public interface UserRepository {
  Optional<UserEntity> findById(long id);

  Optional<UserEntity> findByUsername(String username);

  Optional<UserEntity> findByEmail(String email);

  List<UserEntity> findAll();

  UserEntity save(UserEntity entity);

  void assignRole(long userId, long roleId);
}
