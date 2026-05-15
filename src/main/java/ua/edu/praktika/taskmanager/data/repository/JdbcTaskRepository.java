package ua.edu.praktika.taskmanager.data.repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.stereotype.Repository;
import ua.edu.praktika.taskmanager.data.entity.TaskEntity;
import ua.edu.praktika.taskmanager.data.mapper.TaskMapper;

/**
 * JDBC-реалізація репозиторію завдань.
 */
@Repository
public class JdbcTaskRepository extends JdbcRepositorySupport implements TaskRepository {
  private final TaskMapper taskMapper = new TaskMapper();

  public JdbcTaskRepository(DataSource dataSource) {
    super(dataSource);
  }

  @Override
  public Optional<TaskEntity> findById(long id) {
    return queryOne("select * from tasks where id = ?", statement -> statement.setLong(1, id), taskMapper);
  }

  @Override
  public List<TaskEntity> findByCriteria(
      long currentUserId, boolean isAdmin, TaskSearchCriteria criteria) {
    StringBuilder sql = new StringBuilder("select * from tasks where 1 = 1");
    List<Object> parameters = new ArrayList<>();

    if (!isAdmin || !criteria.isShowAllTasks()) {
      sql.append(" and user_id = ?");
      parameters.add(currentUserId);
    }
    if (criteria.getCategoryId() != null) {
      sql.append(" and category_id = ?");
      parameters.add(criteria.getCategoryId());
    }
    if (criteria.getPriority() != null) {
      sql.append(" and priority = ?");
      parameters.add(criteria.getPriority().name());
    }
    if (criteria.getStatus() != null) {
      sql.append(" and status = ?");
      parameters.add(criteria.getStatus().name());
    }
    if (criteria.getSearchText() != null && !criteria.getSearchText().isBlank()) {
      sql.append(" and (lower(title) like ? or lower(description) like ?)");
      String searchValue = "%" + criteria.getSearchText().toLowerCase() + "%";
      parameters.add(searchValue);
      parameters.add(searchValue);
    }
    sql.append(" order by case when due_date is null then 1 else 0 end, due_date, updated_at desc");

    return query(
        sql.toString(),
        statement -> {
          for (int index = 0; index < parameters.size(); index++) {
            statement.setObject(index + 1, parameters.get(index));
          }
        },
        taskMapper);
  }

  @Override
  public TaskEntity save(TaskEntity entity) {
    if (entity.getId() == null) {
      long newId =
          insert(
              """
              insert into tasks (user_id, category_id, title, description, due_date, priority, status, created_at, updated_at)
              values (?, ?, ?, ?, ?, ?, ?, ?, ?)
              """,
              statement -> bindTask(statement, entity, false));
      return findById(newId).orElseThrow();
    }

    update(
        """
        update tasks
        set category_id = ?, title = ?, description = ?, due_date = ?, priority = ?, status = ?, updated_at = ?
        where id = ? and user_id = ?
        """,
        statement -> bindTask(statement, entity, true));
    return findById(entity.getId()).orElseThrow();
  }

  @Override
  public void deleteById(long id, long currentUserId, boolean isAdmin) {
    if (isAdmin) {
      update("delete from tasks where id = ?", statement -> statement.setLong(1, id));
    } else {
      update(
          "delete from tasks where id = ? and user_id = ?",
          statement -> {
            statement.setLong(1, id);
            statement.setLong(2, currentUserId);
          });
    }
  }

  private void bindTask(java.sql.PreparedStatement statement, TaskEntity entity, boolean updateMode)
      throws java.sql.SQLException {
    int index = 1;
    if (!updateMode) {
      statement.setLong(index++, entity.getUserId());
    }
    if (entity.getCategoryId() == null) {
      statement.setNull(index++, java.sql.Types.BIGINT);
    } else {
      statement.setLong(index++, entity.getCategoryId());
    }
    statement.setString(index++, entity.getTitle());
    statement.setString(index++, entity.getDescription());
    if (entity.getDueDate() == null) {
      statement.setNull(index++, java.sql.Types.TIMESTAMP);
    } else {
      statement.setTimestamp(index++, Timestamp.valueOf(entity.getDueDate().atStartOfDay()));
    }
    statement.setString(index++, entity.getPriority().name());
    statement.setString(index++, entity.getStatus().name());
    Timestamp now = Timestamp.valueOf(LocalDateTime.now());
    if (!updateMode) {
      statement.setTimestamp(index++, now);
    }
    statement.setTimestamp(index++, now);
    if (updateMode) {
      statement.setLong(index++, entity.getId());
      statement.setLong(index, entity.getUserId());
    }
  }
}
