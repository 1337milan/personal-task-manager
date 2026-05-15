package ua.edu.praktika.taskmanager.data.repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.stereotype.Repository;
import ua.edu.praktika.taskmanager.data.entity.TagEntity;
import ua.edu.praktika.taskmanager.data.mapper.TagMapper;

/**
 * JDBC-реалізація репозиторію міток.
 */
@Repository
public class JdbcTagRepository extends JdbcRepositorySupport implements TagRepository {
  private final TagMapper tagMapper = new TagMapper();

  public JdbcTagRepository(DataSource dataSource) {
    super(dataSource);
  }

  @Override
  public Optional<TagEntity> findById(long id) {
    return queryOne("select * from tags where id = ?", statement -> statement.setLong(1, id), tagMapper);
  }

  @Override
  public List<TagEntity> findByUserId(long userId) {
    return query(
        "select * from tags where user_id = ? order by name",
        statement -> statement.setLong(1, userId),
        tagMapper);
  }

  @Override
  public List<TagEntity> findByTaskId(long taskId) {
    return query(
        """
        select t.*
        from tags t
        inner join task_tags tt on tt.tag_id = t.id
        where tt.task_id = ?
        order by t.name
        """,
        statement -> statement.setLong(1, taskId),
        tagMapper);
  }

  @Override
  public TagEntity save(TagEntity entity) {
    if (entity.getId() == null) {
      long newId =
          insert(
              """
              insert into tags (user_id, name, created_at, updated_at)
              values (?, ?, ?, ?)
              """,
              statement -> {
                LocalDateTime now = LocalDateTime.now();
                statement.setLong(1, entity.getUserId());
                statement.setString(2, entity.getName());
                statement.setTimestamp(3, Timestamp.valueOf(now));
                statement.setTimestamp(4, Timestamp.valueOf(now));
              });
      return findById(newId).orElseThrow();
    }

    update(
        """
        update tags
        set name = ?, updated_at = ?
        where id = ? and user_id = ?
        """,
        statement -> {
          statement.setString(1, entity.getName());
          statement.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
          statement.setLong(3, entity.getId());
          statement.setLong(4, entity.getUserId());
        });
    return findById(entity.getId()).orElseThrow();
  }

  @Override
  public void deleteById(long id, long userId) {
    update("delete from tags where id = ? and user_id = ?", statement -> {
      statement.setLong(1, id);
      statement.setLong(2, userId);
    });
  }

  @Override
  public void replaceTaskTags(long taskId, List<Long> tagIds) {
    update("delete from task_tags where task_id = ?", statement -> statement.setLong(1, taskId));
    for (Long tagId : tagIds) {
      update(
          "insert into task_tags (task_id, tag_id, created_at) values (?, ?, ?)",
          statement -> {
            statement.setLong(1, taskId);
            statement.setLong(2, tagId);
            statement.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
          });
    }
  }
}
