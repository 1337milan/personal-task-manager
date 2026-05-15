package ua.edu.praktika.taskmanager.data.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import ua.edu.praktika.taskmanager.data.entity.RoleEntity;

/**
 * Мапер ролей.
 */
public class RoleMapper implements RowMapper<RoleEntity> {
  @Override
  public RoleEntity map(ResultSet resultSet) throws SQLException {
    RoleEntity entity = new RoleEntity();
    entity.setId(resultSet.getLong("id"));
    entity.setName(resultSet.getString("name"));
    entity.setDescription(resultSet.getString("description"));
    entity.setCreatedAt(resultSet.getTimestamp("created_at").toLocalDateTime());
    entity.setUpdatedAt(resultSet.getTimestamp("updated_at").toLocalDateTime());
    return entity;
  }
}
