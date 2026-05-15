package ua.edu.praktika.taskmanager.data.repository;

import java.util.List;
import java.util.Optional;
import ua.edu.praktika.taskmanager.data.entity.TagEntity;

/**
 * Репозиторій міток.
 */
public interface TagRepository {
  Optional<TagEntity> findById(long id);

  List<TagEntity> findByUserId(long userId);

  List<TagEntity> findByTaskId(long taskId);

  TagEntity save(TagEntity entity);

  void deleteById(long id, long userId);

  void replaceTaskTags(long taskId, List<Long> tagIds);
}
