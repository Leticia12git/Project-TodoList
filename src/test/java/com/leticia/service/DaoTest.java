package com.leticia.service;

import com.leticia.model.TaskEntity;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DaoTest {

    private Dao dao;
    private Connection testConnection;

    @BeforeEach
    void setUp() throws Exception {
        testConnection = DriverManager.getConnection("jdbc:h2:mem:testdb_dao;DB_CLOSE_DELAY=-1", "sa", "");
        
        try (Statement stmt = testConnection.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS tasks (" +
                        "id INT PRIMARY KEY AUTO_INCREMENT, " +
                        "name VARCHAR(255) NOT NULL, " +
                        "done BOOLEAN DEFAULT FALSE)");
        }

        DataBaseService dbService = DataBaseService.getInstance();
        Field connectionField = DataBaseService.class.getDeclaredField("connection");
        connectionField.setAccessible(true);
        connectionField.set(dbService, testConnection);
        
        dao = new Dao();
        java.lang.reflect.Field daoDbField = Dao.class.getDeclaredField("dbService");
        daoDbField.setAccessible(true);
        daoDbField.set(dao, dbService);
    }

    @AfterEach
    void tearDown() throws Exception {
        try (Statement stmt = testConnection.createStatement()) {
            stmt.execute("DROP TABLE IF EXISTS tasks");
        }
        if (testConnection != null && !testConnection.isClosed()) {
            testConnection.close();
        }
    }

    @Test
    @DisplayName("Insert With Valid Task Should Insert And Set Id")
    void insertTaskWithAttributes() {
        TaskEntity task = new TaskEntity("Nova Tarefa", 0, false);
        
        dao.insert(task);
        
        assertTrue(task.getId() > 0);
        assertEquals("Nova Tarefa", task.getName());
        assertFalse(task.isDone());
    }

    @Test
    @DisplayName("Insert With Completed Task Should Insert Correctly")
    void insertTaskWithSucess() {
        TaskEntity task = new TaskEntity("Tarefa Completa", 0, true);
        
        dao.insert(task);
        
        assertTrue(task.getId() > 0);
        assertEquals("Tarefa Completa", task.getName());
        assertTrue(task.isDone());
    }

    @Test
    @DisplayName("Update With Existing Task Should Update Successfully")
    void updateTaskWithSucessfully() {
        TaskEntity task = new TaskEntity("Tarefa Original", 0, false);
        dao.insert(task);
        
        task.setName("Tarefa Atualizada");
        task.setDone(true);
        dao.update(task);
        
        TaskEntity updatedTask = dao.findById(task.getId());
        assertNotNull(updatedTask);
        assertEquals("Tarefa Atualizada", updatedTask.getName());
        assertTrue(updatedTask.isDone());
    }

    @Test
    @DisplayName("Update With Non Existent Task Should Not ThrowException")
    void updateTaskWithError() {
        TaskEntity nonExistentTask = new TaskEntity("Inexistente", 999, false);
        
        assertDoesNotThrow(() -> dao.update(nonExistentTask));
    }

    @Test
    @DisplayName("Delete With Existing Id Should Delete Task")
    void deleteTaskWithSucess() {
        TaskEntity task = new TaskEntity("Tarefa para Deletar", 0, false);
        dao.insert(task);
        int taskId = task.getId();
        
        dao.delete(taskId);
        
        TaskEntity deletedTask = dao.findById(taskId);
        assertNull(deletedTask);
    }

    @Test
    @DisplayName("Delete With Non Existent Id Should Not ThrowException")
    void deleteTaskWithError() {
        assertDoesNotThrow(() -> dao.delete(999));
    }

    @Test
    @DisplayName("Find By Id With Existing Id Should Return Task")
    void findTaskByIdWithSucessfully() {
        TaskEntity originalTask = new TaskEntity("Tarefa Busca", 0, true);
        dao.insert(originalTask);
        
        TaskEntity foundTask = dao.findById(originalTask.getId());
        
        assertNotNull(foundTask);
        assertEquals(originalTask.getId(), foundTask.getId());
        assertEquals("Tarefa Busca", foundTask.getName());
        assertTrue(foundTask.isDone());
    }

    @Test
    @DisplayName("Find By Id With Non Existent Id Should Return Null")
    void findTaskByIdAndReturnNull() {
        TaskEntity result = dao.findById(999);
        
        assertNull(result);
    }

    @Test
    @DisplayName("Find All With Empty Database Should Return EmptyList")
    void findAllTaskEmptyList() {
        List<TaskEntity> tasks = dao.findAll();
        
        assertNotNull(tasks);
        assertTrue(tasks.isEmpty());
    }

    @Test
    @DisplayName("Find All With Multiple Tasks Should Return All Tasks")
    void findAllTaskWithSucessufuly() {
        TaskEntity task1 = new TaskEntity("Tarefa 1", 0, false);
        TaskEntity task2 = new TaskEntity("Tarefa 2", 0, true);
        TaskEntity task3 = new TaskEntity("Tarefa 3", 0, false);
        
        dao.insert(task1);
        dao.insert(task2);
        dao.insert(task3);
        
        List<TaskEntity> tasks = dao.findAll();
        
        assertNotNull(tasks);
        assertEquals(3, tasks.size());
        assertEquals("Tarefa 1", tasks.get(0).getName());
        assertEquals("Tarefa 2", tasks.get(1).getName());
        assertEquals("Tarefa 3", tasks.get(2).getName());
    }

    @Test
    @DisplayName("Find By Status With Pending Tasks Should Return Only Pending")
    void findTasksByStatusPending() {
        TaskEntity pendingTask = new TaskEntity("Pendente", 0, false);
        TaskEntity completedTask = new TaskEntity("Completa", 0, true);
        
        dao.insert(pendingTask);
        dao.insert(completedTask);
        
        List<TaskEntity> pendingTasks = dao.findByStatus(false);
        
        assertNotNull(pendingTasks);
        assertEquals(1, pendingTasks.size());
        assertEquals("Pendente", pendingTasks.get(0).getName());
        assertFalse(pendingTasks.get(0).isDone());
    }

    @Test
    @DisplayName("Find By Status With Completed Task Should Return Only Completed(")
    void findTasksByStatusCompleted() {
        TaskEntity pendingTask = new TaskEntity("Pendente", 0, false);
        TaskEntity completedTask = new TaskEntity("Completa", 0, true);
        
        dao.insert(pendingTask);
        dao.insert(completedTask);
        
        List<TaskEntity> completedTasks = dao.findByStatus(true);
        
        assertNotNull(completedTasks);
        assertEquals(1, completedTasks.size());
        assertEquals("Completa", completedTasks.get(0).getName());
        assertTrue(completedTasks.get(0).isDone());
    }

    @Test
    @DisplayName("Find By Status With No Matching Status Should Return EmptyList")
    void findTaskByStatusWithEmptyList() {
        TaskEntity pendingTask = new TaskEntity("Pendente", 0, false);
        dao.insert(pendingTask);
        
        List<TaskEntity> completedTasks = dao.findByStatus(true);
        
        assertNotNull(completedTasks);
        assertTrue(completedTasks.isEmpty());
    }

    @Test
    @DisplayName("Integration Test Complete Workflow Should Work Correctly")
    void integrationTestWithWorkflow() {
        TaskEntity task = new TaskEntity("Workflow Test", 0, false);
        
        dao.insert(task);
        assertTrue(task.getId() > 0);
        
        TaskEntity foundTask = dao.findById(task.getId());
        assertNotNull(foundTask);
        assertEquals("Workflow Test", foundTask.getName());
        assertFalse(foundTask.isDone());
        
        foundTask.setDone(true);
        dao.update(foundTask);
        
        TaskEntity updatedTask = dao.findById(task.getId());
        assertTrue(updatedTask.isDone());
        
        List<TaskEntity> allTasks = dao.findAll();
        assertEquals(1, allTasks.size());
        
        List<TaskEntity> completedTasks = dao.findByStatus(true);
        assertEquals(1, completedTasks.size());
        
        dao.delete(task.getId());
        TaskEntity deletedTask = dao.findById(task.getId());
        assertNull(deletedTask);
        
        List<TaskEntity> finalTasks = dao.findAll();
        assertTrue(finalTasks.isEmpty());
    }
}