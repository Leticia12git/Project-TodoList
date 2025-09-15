package com.leticia.controller;

import com.leticia.model.TaskEntity;
import com.leticia.service.TaskService;
import com.leticia.view.TaskView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskControllerTest {

    @Mock
    private TaskService taskService;

    @Mock
    private TaskView view;

    @InjectMocks
    private TaskController controller;

    @BeforeEach
    void setUp() throws Exception {
        controller.setView(view);
        
        Field serviceField = TaskController.class.getDeclaredField("taskService");
        serviceField.setAccessible(true);
        serviceField.set(controller, taskService);
    }

    @Test
    @DisplayName("Should Initialize Service And Update List")
    void startApplicationWithSucessufly() {
        List<TaskEntity> mockTasks = Collections.singletonList(new TaskEntity("Test", 1, false));
        when(taskService.getAllTasks()).thenReturn(mockTasks);
        
        controller.startApplication();
        
        verify(taskService).initialize();
        verify(taskService).getAllTasks();
        verify(view).updateTaskList(mockTasks);
    }

    @Test
    @DisplayName("Should Show Error Message When Service ThrowsException ")
    void startApplicationErrorMessage() {
        doThrow(new RuntimeException("Database error")).when(taskService).initialize();
        
        controller.startApplication();
        
        verify(view).showMessage("Erro", "Erro ao iniciar aplicação: Database error");
    }

    @Test
    @DisplayName("Should add task with name valid and update tasks")
    void addTaskWithValidName() {
        String taskName = "Nova Tarefa";
        TaskEntity mockTask = new TaskEntity(taskName, 1, false);
        when(taskService.createTask(taskName)).thenReturn(mockTask);
        when(taskService.getAllTasks()).thenReturn(Collections.singletonList(mockTask));
        
        controller.addTask(taskName);
        
        verify(taskService).createTask(taskName);
        verify(taskService).getAllTasks();
        verify(view).updateTaskList(any());
        verify(view).clearInput();
    }

    @Test
    @DisplayName("Shoul show error message add task with null name")
    void addTaskShowWarning() {
        controller.addTask(null);
        
        verify(view).showMessage("Aviso", "Digite o nome da tarefa!");
        verify(taskService, never()).createTask(any());
    }

    @Test
    @DisplayName("Should show message warning when add task with empty name")
    void addTaskWithEmptyName() {
        controller.addTask("   ");
        
        verify(view).showMessage("Aviso", "Digite o nome da tarefa!");
        verify(taskService, never()).createTask(any());
    }

    @Test
    @DisplayName("Should show message warning when add task with throws IllegalArgumentException")
    void addTaskMessageWarning() {
        String taskName = "Invalid Task";
        doThrow(new IllegalArgumentException("Nome inválido")).when(taskService).createTask(taskName);
        
        controller.addTask(taskName);
        
        verify(view).showMessage("Aviso", "Nome inválido");
        verify(view, never()).clearInput();
    }

    @Test
    @DisplayName("Should show message error when service add task")
    void addTaskWithError() {
        String taskName = "Task Name";
        doThrow(new RuntimeException("Database error")).when(taskService).createTask(taskName);
        
        controller.addTask(taskName);
        
        verify(view).showMessage("Erro", "Erro ao adicionar tarefa: Database error");
    }

    @Test
    @DisplayName("Should toggle status with valid id and update")
    void toggleTaskStatus() {
        int taskId = 1;
        List<TaskEntity> mockTasks = Collections.singletonList(new TaskEntity("Test", 1, true));
        when(taskService.getAllTasks()).thenReturn(mockTasks);
        
        controller.toggleTaskStatus(taskId);
        
        verify(taskService).toggleTaskStatus(taskId);
        verify(taskService).getAllTasks();
        verify(view).updateTaskList(mockTasks);
    }

    @Test
    @DisplayName("Should show warning  toggle status when service ThrowsIllegalArgumentException ")
    void toggleTaskStatusWithError() {
        int taskId = 999;
        doThrow(new IllegalArgumentException("Tarefa não encontrada")).when(taskService).toggleTaskStatus(taskId);
        
        controller.toggleTaskStatus(taskId);
        
        verify(view).showMessage("Aviso", "Tarefa não encontrada");
    }

    @Test
    @DisplayName("Sould when edit task with valid data update")
    void editTaskWithValidData() {
        int taskId = 1;
        String newName = "Nome Atualizado";
        List<TaskEntity> mockTasks = Collections.singletonList(new TaskEntity(newName, 1, false));
        when(taskService.getAllTasks()).thenReturn(mockTasks);
        
        controller.editTask(taskId, newName);
        
        verify(taskService).updateTaskName(taskId, newName);
        verify(taskService).getAllTasks();
        verify(view).updateTaskList(mockTasks);
        verify(view).showMessage("Sucesso", "Tarefa editada com sucesso!");
    }

    @Test
    @DisplayName("Should show warning when edit task with null name")
    void editTaskWithNullName() {
        controller.editTask(1, null);
        
        verify(view).showMessage("Aviso", "Nome da tarefa não pode estar vazio!");
        verify(taskService, never()).updateTaskName(anyInt(), any());
    }

    @Test
    @DisplayName("Should show warning when edit task with empty name ")
    void editTaskWithEmptyName() {
        controller.editTask(1, "  ");
        
        verify(view).showMessage("Aviso", "Nome da tarefa não pode estar vazio!");
        verify(taskService, never()).updateTaskName(anyInt(), any());
    }

    @Test
    @DisplayName("Should delete task with id and update ")
    void deleteTaskWithValidId() {
        int taskId = 1;
        when(taskService.getAllTasks()).thenReturn(Collections.emptyList());
        
        controller.deleteTask(taskId);
        
        verify(taskService).deleteTask(taskId);
        verify(taskService).getAllTasks();
        verify(view).updateTaskList(Collections.emptyList());
    }

    @Test
    @DisplayName("Should show message erro whens service delete task ")
    void deleteTaskWithError() {
        int taskId = 1;
        doThrow(new RuntimeException("Delete error")).when(taskService).deleteTask(taskId);
        
        controller.deleteTask(taskId);
        
        verify(view).showMessage("Erro", "Erro ao deletar tarefa: Delete error");
    }

    @Test
    @DisplayName("Should update task list and get All task show view")
    void updateTaskList() {
        List<TaskEntity> mockTasks = Arrays.asList(
            new TaskEntity("Task 1", 1, false),
            new TaskEntity("Task 2", 2, true)
        );
        when(taskService.getAllTasks()).thenReturn(mockTasks);
        
        controller.refreshTaskList();
        
        verify(taskService).getAllTasks();
        verify(view).updateTaskList(mockTasks);
    }

    @Test
    @DisplayName("Should show message error when service throwsException")
    void updateTaskListWithError() {
        doThrow(new RuntimeException("Refresh error")).when(taskService).getAllTasks();
        
        controller.refreshTaskList();
        
        verify(view).showMessage("Erro", "Erro ao carregar tarefas: Refresh error");
    }

    @Test
    @DisplayName("Should filter task completes")
    void filterTasksWithFilter() {
        List<TaskEntity> completedTasks = Collections.singletonList(new TaskEntity("Completed", 1, true));
        when(taskService.getTasksByStatus(true)).thenReturn(completedTasks);
        
        controller.filterTasks(true);
        
        verify(taskService).getTasksByStatus(true);
        verify(view).updateTaskList(completedTasks);
    }

    @Test
    @DisplayName("Should filter task with pending and update")
    void filterTasksWithPendingFilter() {
        List<TaskEntity> pendingTasks = Collections.singletonList(new TaskEntity("Pending", 1, false));
        when(taskService.getTasksByStatus(false)).thenReturn(pendingTasks);
        
        controller.filterTasks(false);
        
        verify(taskService).getTasksByStatus(false);
        verify(view).updateTaskList(pendingTasks);
    }

    @Test
    @DisplayName("Should filter tasks whens service ThrowsException  show error")
    void filterTasksWithError() {
        doThrow(new RuntimeException("Filter error")).when(taskService).getTasksByStatus(true);
        
        controller.filterTasks(true);
        
        verify(view).showMessage("Erro", "Erro ao filtrar tarefas: Filter error");
    }

    @Test
    @DisplayName("Should get tasks and return statistics")
    void getTaskStats() {
        int[] expectedStats = {10, 5, 5};
        when(taskService.getTaskStatistics()).thenReturn(expectedStats);
        
        int[] result = controller.getTaskStats();
        
        assertArrayEquals(expectedStats, result);
        verify(taskService).getTaskStatistics();
    }

    @Test
    @DisplayName("Should get task stats when service throwsException return zeros ")
    void getTaskStatsWithError() {
        doThrow(new RuntimeException("Stats error")).when(taskService).getTaskStatistics();
        
        int[] result = controller.getTaskStats();
        
        assertArrayEquals(new int[]{0, 0, 0}, result);
    }

    @Test
    @DisplayName("Should shutdown when call service shutdown")
    void shutdown() {
        controller.shutdown();
        
        verify(taskService).shutdown();
    }

    @Test
    @DisplayName("Should show error when service throwsException")
    void shutdownWithError() {
        doThrow(new RuntimeException("Shutdown error")).when(taskService).shutdown();
        
        controller.shutdown();
        
        verify(view).showMessage("Erro", "Erro ao finalizar aplicação: Shutdown error");
    }
}