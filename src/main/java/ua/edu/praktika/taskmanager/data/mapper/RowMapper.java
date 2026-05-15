package ua.edu.praktika.taskmanager.data.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Перетворює один рядок ResultSet у Java-об'єкт.
 */
@FunctionalInterface
public interface RowMapper<T> {
  T map(ResultSet resultSet) throws SQLException;
}
