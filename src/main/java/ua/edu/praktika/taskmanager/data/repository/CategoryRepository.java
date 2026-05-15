package ua.edu.praktika.taskmanager.data.repository;

import java.util.List;
import java.util.Optional;
import ua.edu.praktika.taskmanager.data.entity.CategoryEntity;

/**
 * Репозиторій категорій.
 */
public interface CategoryRepository {
  Optional<CategoryEntity> findById(long id);

  List<CategoryEntity> findByUserId(long userId);

  CategoryEntity save(CategoryEntity entity);

  void deleteById(long id, long userId);
}
