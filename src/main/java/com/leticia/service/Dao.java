package com.leticia.service;

import com.leticia.model.TaskEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Dao {

    private static final Logger logger = LoggerFactory.getLogger(Dao.class);
    
    private final DataBaseService dbService;

    public Dao() {
        this.dbService = DataBaseService.getInstance();
        this.dbService.conection();
    }

    public void insert(TaskEntity task) {
        String sql = "INSERT INTO tasks (name, done) VALUES (?, ?)";

        try (PreparedStatement stmt = dbService.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, task.getName());
            stmt.setBoolean(2, task.isDone());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        task.setId(generatedKeys.getInt(1));
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("Erro ao inserir task", e);
            throw new RuntimeException("Falha ao inserir task", e);
        }
    }

    public void update(TaskEntity task) {
        String sql = "UPDATE tasks SET name = ?, done = ? WHERE id = ?";

        try (PreparedStatement stmt = dbService.getConnection().prepareStatement(sql)) {
            stmt.setString(1, task.getName());
            stmt.setBoolean(2, task.isDone());
            stmt.setInt(3, task.getId());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                logger.debug("Task atualizada com sucesso: ID {}", task.getId());
            } else {
                logger.warn("Nenhuma task encontrada com ID: {}", task.getId());
            }
        } catch (SQLException e) {
            logger.error("Erro ao atualizar task", e);
            throw new RuntimeException("Falha ao atualizar task", e);
        }
    }

    public void delete(int taskId) {
        String sql = "DELETE FROM tasks WHERE id = ?";

        try (PreparedStatement stmt = dbService.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, taskId);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                logger.debug("Task deletada com sucesso: ID {}", taskId);
            } else {
                logger.warn("Nenhuma task encontrada com ID: {}", taskId);
            }
        } catch (SQLException e) {
            logger.error("Erro ao deletar task", e);
            throw new RuntimeException("Falha ao deletar task", e);
        }
    }

    public TaskEntity findById(int id) {
        String sql = "SELECT id, name, done FROM tasks WHERE id = ?";

        try (PreparedStatement stmt = dbService.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new TaskEntity(
                            rs.getString("name"),
                            rs.getInt("id"),
                            rs.getBoolean("done")
                                        );
                }
            }
        } catch (SQLException e) {
            logger.error("Erro ao buscar task por ID: {}", id, e);
            throw new RuntimeException("Falha ao buscar task", e);
        }

        return null;
    }

    public List<TaskEntity> findAll() {
        List<TaskEntity> tasks = new ArrayList<>();
        String sql = "SELECT id, name, done FROM tasks ORDER BY id";

        try (PreparedStatement stmt = dbService.getConnection().prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                TaskEntity task = new TaskEntity(
                        rs.getString("name"),
                        rs.getInt("id"),
                        rs.getBoolean("done")
                                );
                tasks.add(task);
            }
        } catch (SQLException e) {
            logger.error("Erro ao buscar todas as tasks", e);
            throw new RuntimeException("Falha ao buscar tasks", e);
        }

        return tasks;
    }

    public List<TaskEntity> findByStatus(boolean done) {
        List<TaskEntity> tasks = new ArrayList<>();
        String sql = "SELECT id, name, done FROM tasks WHERE done = ? ORDER BY id";

        try (PreparedStatement stmt = dbService.getConnection().prepareStatement(sql)) {
            stmt.setBoolean(1, done);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    TaskEntity task = new TaskEntity(
                            rs.getString("name"),
                            rs.getInt("id"),
                            rs.getBoolean("done")
                                        );
                    tasks.add(task);
                }
            }
        } catch (SQLException e) {
            logger.error("Erro ao buscar tasks por status: {}", done, e);
            throw new RuntimeException("Falha ao buscar tasks por status", e);
        }
        return tasks;
    }
}