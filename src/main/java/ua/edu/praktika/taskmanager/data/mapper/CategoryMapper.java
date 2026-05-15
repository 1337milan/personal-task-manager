package ua.edu.praktika.taskmanager.data.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import ua.edu.praktika.taskmanager.data.entity.CategoryEntity;

/**
 * Мапер категорій.
 */
public class CategoryMapper implements RowMapper<CategoryEntity> {
  @Override
  public CategoryEntity map(ResultSet resultSet) throws SQLException {
    CategoryEntity entity = new CategoryEntity();
    entity.setId(resultSet.getLong("id"));
    entity.setUserId(resultSet.getLong("user_id"));
    entity.setName(resultSet.getString("name"));
    entity.setColor(resultSet.getString("color"));
    entity.setCreatedAt(resultSet.getTimestamp("created_at").toLocalDateTime());
    entity.setUpdatedAt(resultSet.getTimestamp("updated_at").toLocalDateTime());
    return entity;
  }
}
