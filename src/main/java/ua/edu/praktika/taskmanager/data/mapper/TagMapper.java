package ua.edu.praktika.taskmanager.data.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import ua.edu.praktika.taskmanager.data.entity.TagEntity;

/**
 * Мапер міток.
 */
public class TagMapper implements RowMapper<TagEntity> {
  @Override
  public TagEntity map(ResultSet resultSet) throws SQLException {
    TagEntity entity = new TagEntity();
    entity.setId(resultSet.getLong("id"));
    entity.setUserId(resultSet.getLong("user_id"));
    entity.setName(resultSet.getString("name"));
    entity.setCreatedAt(resultSet.getTimestamp("created_at").toLocalDateTime());
    entity.setUpdatedAt(resultSet.getTimestamp("updated_at").toLocalDateTime());
    return entity;
  }
}
