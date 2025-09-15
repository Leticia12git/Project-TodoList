package com.leticia.service;

import com.leticia.model.TaskEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private Dao taskDao;

    @Mock
    private DataBaseService dbService;

    @InjectMocks
    private TaskService taskService;

    private TaskEntity mockTask;

    @BeforeEach
    void setUp() {
        mockTask = new TaskEntity("Tarefa Teste", 1, false);
        
        try {
            java.lang.reflect.Field daoField = TaskService.class.getDeclaredField("taskDao");
            daoField.setAccessible(true);
            daoField.set(taskService, taskDao);
            
            java.lang.reflect.Field dbField = TaskService.class.getDeclaredField("dbService");
            dbField.setAccessible(true);
            dbField.set(taskService, dbService);
        } catch (Exception e) {
            fail("Erro ao configurar mocks: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("Create Task With Valid Name Should Create Task")
    void createTask() {
        String taskName = "Nova Tarefa";
        
        TaskEntity result = taskService.createTask(taskName);
        
        assertNotNull(result);
        assertEquals(taskName, result.getName());
        assertEquals(0, result.getId());
        assertFalse(result.isDone());
        verify(taskDao).insert(any(TaskEntity.class));
    }

    @Test
    @DisplayName("Create Task With Null Name Should ThrowException")
    void createTaskWithError() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> taskService.createTask(null)
        );
        assertEquals("Nome da tarefa não pode ser nulo!", exception.getMessage());
        verify(taskDao, never()).insert(any(TaskEntity.class));
    }

    @Test
    @DisplayName("Create Task With Empty Name Should ThrowException")
    void createTaskWithEmptyName() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> taskService.createTask("")
        );
        assertEquals("Nome da tarefa não pode estar vazio!", exception.getMessage());
        verify(taskDao, never()).insert(any(TaskEntity.class));
    }

    @Test
    @DisplayName("Create Task With WhitespaceName Should ThrowException")
    void createTaskWithWhitespaceName() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> taskService.createTask("   ")
        );
        assertEquals("Nome da tarefa não pode estar vazio!", exception.getMessage());
        verify(taskDao, never()).insert(any(TaskEntity.class));
    }

    @Test
    @DisplayName("Toggle Task Status With Valid Id Should Toggle Status")
    void toggleTaskStatus() {
        when(taskDao.findById(1)).thenReturn(mockTask);
        
        taskService.toggleTaskStatus(1);
        
        assertTrue(mockTask.isDone());
        verify(taskDao).update(mockTask);
    }

    @Test
    @DisplayName("Toggle Task Status With Invalid Id Should ThrowException")
    void toggleTaskStatusWithThrowException() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> taskService.toggleTaskStatus(0)
        );
        assertEquals("ID da tarefa deve ser positivo!", exception.getMessage());
        verify(taskDao, never()).update(any(TaskEntity.class));
    }

    @Test
    @DisplayName("Toggle Task Status With Non Existent Id Should ThrowException")
    void toggleTaskStatusWithNonExistentId() {
        when(taskDao.findById(999)).thenReturn(null);
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> taskService.toggleTaskStatus(999)
        );
        assertEquals("Tarefa não encontrada (ID: 999)!", exception.getMessage());
    }

    @Test
    @DisplayName("Update Task Name With ValidData Should Update Task")
    void updateTaskName() {
        String newName = "Nome Atualizado";
        when(taskDao.findById(1)).thenReturn(mockTask);
        
        taskService.updateTaskName(1, newName);
        
        assertEquals(newName, mockTask.getName());
        verify(taskDao).update(mockTask);
    }

    @Test
    @DisplayName("Update Task Name With Null Name Should ThrowException")
    void updateTaskNameWithError() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> taskService.updateTaskName(1, null)
        );
        assertEquals("Nome da tarefa não pode ser nulo!", exception.getMessage());
        verify(taskDao, never()).update(any(TaskEntity.class));
    }

    @Test
    @DisplayName("Delete Task With Valid Id Should Delete Task")
    void deleteTask() {
        when(taskDao.findById(1)).thenReturn(mockTask);
        
        taskService.deleteTask(1);
        
        verify(taskDao).delete(1);
    }

    @Test
    @DisplayName("Delete Task With Invalid Id Should ThrowException")
    void deleteTaskWithThrowException() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> taskService.deleteTask(-1)
        );
        assertEquals("ID da tarefa deve ser positivo!", exception.getMessage());
        verify(taskDao, never()).delete(anyInt());
    }

    @Test
    @DisplayName("Get All Tasks Should Return All Tasks")
    void getAllTasks() {
        List<TaskEntity> expectedTasks = Collections.singletonList(mockTask);
        when(taskDao.findAll()).thenReturn(expectedTasks);
        
        List<TaskEntity> result = taskService.getAllTasks();
        
        assertEquals(expectedTasks, result);
        verify(taskDao).findAll();
    }

    @Test
    @DisplayName("Get Tasks By Status With Done True Should Return Completed Tasks")
    void getTasksByStatus() {
        List<TaskEntity> completedTasks = Collections.singletonList(mockTask);
        when(taskDao.findByStatus(true)).thenReturn(completedTasks);
        
        List<TaskEntity> result = taskService.getTasksByStatus(true);
        
        assertEquals(completedTasks, result);
        verify(taskDao).findByStatus(true);
    }

    @Test
    @DisplayName("Get Task Statistics Should Return Correct Stats")
    void getTaskStatistics() {
        TaskEntity completedTask = new TaskEntity("Completa", 2, true);
        List<TaskEntity> allTasks = Arrays.asList(mockTask, completedTask);
        when(taskDao.findAll()).thenReturn(allTasks);
        
        int[] stats = taskService.getTaskStatistics();
        
        assertEquals(3, stats.length);
        assertEquals(2, stats[0]); // total
        assertEquals(1, stats[1]); // completed
        assertEquals(1, stats[2]); // pending
    }

    @Test
    @DisplayName("Get Task Statistics With EmptyList Should Return Zeros")
    void getTaskStatisticsWithEmptyList() {
        when(taskDao.findAll()).thenReturn(Collections.emptyList());
        
        int[] stats = taskService.getTaskStatistics();
        
        assertEquals(3, stats.length);
        assertEquals(0, stats[0]); // total
        assertEquals(0, stats[1]); // completed
        assertEquals(0, stats[2]); // pending
    }

    @Test
    @DisplayName("Complete All Tasks Should Mark All Pending Tasks As Complete")
    void completeAllTasks() {
        TaskEntity pendingTask2 = new TaskEntity("Pendente 2", 3, false);
        List<TaskEntity> pendingTasks = Arrays.asList(mockTask, pendingTask2);
        when(taskDao.findByStatus(false)).thenReturn(pendingTasks);
        
        int result = taskService.completeAllTasks();
        
        assertEquals(2, result);
        assertTrue(mockTask.isDone());
        assertTrue(pendingTask2.isDone());
        verify(taskDao, times(2)).update(any(TaskEntity.class));
    }

    @Test
    @DisplayName("Clear Completed Tasks Should Delete All Completed Tasks")
    void clearCompletedTasks() throws Exception {
        TaskEntity completedTask1 = new TaskEntity("Completa 1", 2, true);
        TaskEntity completedTask2 = new TaskEntity("Completa 2", 3, true);
        List<TaskEntity> completedTasks = Arrays.asList(completedTask1, completedTask2);
        when(taskDao.findByStatus(true)).thenReturn(completedTasks);
        
        int result = taskService.clearCompletedTasks();
        
        assertEquals(2, result);
        verify(taskDao).delete(2);
        verify(taskDao).delete(3);
    }
}