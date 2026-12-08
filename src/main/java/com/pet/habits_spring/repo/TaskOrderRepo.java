package com.pet.habits_spring.repo;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class TaskOrderRepo {
    private final JdbcTemplate jdbcTemplate;

    public void updatePositions(List<Long> taskIds) {
        String sql = "UPDATE tasks SET position = ? WHERE id = ?";

        jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                ps.setInt(1, i); // Индекс в массиве становится новой позицией (0, 1, 2...)
                ps.setLong(2, taskIds.get(i)); // ID задачи (замени на setObject для UUID)
            }

            @Override
            public int getBatchSize() {
                return taskIds.size();
            }
        });
    }
}
