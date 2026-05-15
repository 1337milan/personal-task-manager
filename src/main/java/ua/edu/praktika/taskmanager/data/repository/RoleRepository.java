package ua.edu.praktika.taskmanager.data.repository;

import java.util.List;
import java.util.Optional;
import ua.edu.praktika.taskmanager.data.entity.RoleEntity;

/**
 * Репозиторій ролей.
 */
public interface RoleRepository {
  Optional<RoleEntity> findByName(String name);

  List<RoleEntity> findAll();

  List<RoleEntity> findByUserId(long userId);
}
