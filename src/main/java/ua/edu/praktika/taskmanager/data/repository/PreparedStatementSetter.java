package ua.edu.praktika.taskmanager.data.repository;

import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Дозволяє акуратно заповнити PreparedStatement параметрами.
 */
@FunctionalInterface
public interface PreparedStatementSetter {
  void accept(PreparedStatement statement) throws SQLException;
}
