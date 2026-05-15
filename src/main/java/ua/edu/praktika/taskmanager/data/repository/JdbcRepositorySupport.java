package ua.edu.praktika.taskmanager.data.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import ua.edu.praktika.taskmanager.data.mapper.RowMapper;

/**
 * Базовий клас з повторно використовуваним JDBC-кодом.
 */
public abstract class JdbcRepositorySupport {
  private final DataSource dataSource;

  protected JdbcRepositorySupport(DataSource dataSource) {
    this.dataSource = dataSource;
  }

  protected <T> List<T> query(
      String sql, PreparedStatementSetter setter, RowMapper<T> rowMapper) {
    try (Connection connection = dataSource.getConnection();
        PreparedStatement statement = connection.prepareStatement(sql)) {
      if (setter != null) {
        setter.accept(statement);
      }
      var resultSet = statement.executeQuery();
      List<T> results = new ArrayList<>();
      while (resultSet.next()) {
        results.add(rowMapper.map(resultSet));
      }
      connection.commit();
      return results;
    } catch (SQLException exception) {
      throw new IllegalStateException("Помилка виконання SQL-запиту", exception);
    }
  }

  protected <T> Optional<T> queryOne(
      String sql, PreparedStatementSetter setter, RowMapper<T> rowMapper) {
    List<T> results = query(sql, setter, rowMapper);
    return results.stream().findFirst();
  }

  protected long insert(String sql, PreparedStatementSetter setter) {
    try (Connection connection = dataSource.getConnection();
        PreparedStatement statement =
            connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
      setter.accept(statement);
      statement.executeUpdate();
      var resultSet = statement.getGeneratedKeys();
      if (resultSet.next()) {
        long id = resultSet.getLong(1);
        connection.commit();
        return id;
      }
      connection.commit();
      throw new IllegalStateException("База даних не повернула ідентифікатор запису.");
    } catch (SQLException exception) {
      throw new IllegalStateException("Помилка додавання запису", exception);
    }
  }

  protected int update(String sql, PreparedStatementSetter setter) {
    try (Connection connection = dataSource.getConnection();
        PreparedStatement statement = connection.prepareStatement(sql)) {
      if (setter != null) {
        setter.accept(statement);
      }
      int changed = statement.executeUpdate();
      connection.commit();
      return changed;
    } catch (SQLException exception) {
      throw new IllegalStateException("Помилка зміни запису", exception);
    }
  }
}
