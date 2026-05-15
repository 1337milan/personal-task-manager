package ua.edu.praktika.taskmanager.data.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import ua.edu.praktika.taskmanager.data.entity.TaskEntity;
import ua.edu.praktika.taskmanager.data.entity.TaskPriority;
import ua.edu.praktika.taskmanager.data.entity.TaskStatus;

/**
 * Мапер завдань.
 */
public class TaskMapper implements RowMapper<TaskEntity> {
  @Override
  public TaskEntity map(ResultSet resultSet) throws SQLException {
    TaskEntity entity = new TaskEntity();
    entity.setId(resultSet.getLong("id"));
    entity.setUserId(resultSet.getLong("user_id"));
    long categoryId = resultSet.getLong("category_id");
    entity.setCategoryId(resultSet.wasNull() ? null : categoryId);
    entity.setTitle(resultSet.getString("title"));
    entity.setDescription(resultSet.getString("description"));
    Timestamp dueDate = resultSet.getTimestamp("due_date");
    entity.setDueDate(dueDate == null ? null : dueDate.toLocalDateTime().toLocalDate());
    entity.setPriority(TaskPriority.valueOf(resultSet.getString("priority")));
    entity.setStatus(TaskStatus.valueOf(resultSet.getString("status")));
    entity.setCreatedAt(resultSet.getTimestamp("created_at").toLocalDateTime());
    entity.setUpdatedAt(resultSet.getTimestamp("updated_at").toLocalDateTime());
    return entity;
  }
}
