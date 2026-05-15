package ua.edu.praktika.taskmanager.data.repository;

import java.util.List;
import java.util.Optional;
import ua.edu.praktika.taskmanager.data.entity.TaskEntity;

/**
 * Репозиторій завдань.
 */
public interface TaskRepository {
  Optional<TaskEntity> findById(long id);

  List<TaskEntity> findByCriteria(long currentUserId, boolean isAdmin, TaskSearchCriteria criteria);

  TaskEntity save(TaskEntity entity);

  void deleteById(long id, long currentUserId, boolean isAdmin);
}
