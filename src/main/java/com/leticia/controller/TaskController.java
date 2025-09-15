package com.leticia.controller;

import com.leticia.model.TaskEntity;
import com.leticia.service.TaskService;
import com.leticia.view.TaskView;

import java.util.List;


public class TaskController {

    private final TaskService taskService;
    private TaskView view;

    public TaskController() {
        this.taskService = new TaskService();
    }

    public void setView(TaskView view) {
        this.view = view;
    }

    public void startApplication() {
        try {
            taskService.initialize();
            refreshTaskList();
        } catch (Exception e) {
            if (view != null) {
                view.showMessage("Erro", "Erro ao iniciar aplicação: " + e.getMessage());
            }
        }
    }

    public void addTask(String taskName) {
        try {
            if (taskName == null || taskName.trim().isEmpty()) {
                view.showMessage("Aviso", "Digite o nome da tarefa!");
                return;
            }
            taskService.createTask(taskName.trim());
            refreshTaskList();
            view.clearInput();

        } catch (IllegalArgumentException e) {
            view.showMessage("Aviso", e.getMessage());
        } catch (Exception e) {
            view.showMessage("Erro", "Erro ao adicionar tarefa: " + e.getMessage());
        }
    }

    public void toggleTaskStatus(int taskId) {
        try {
            taskService.toggleTaskStatus(taskId);
            refreshTaskList();
        } catch (IllegalArgumentException e) {
            view.showMessage("Aviso", e.getMessage());
        } catch (Exception e) {
            view.showMessage("Erro", "Erro ao atualizar tarefa: " + e.getMessage());
        }
    }

    public void editTask(int taskId, String newName) {
        try {
            if (newName == null || newName.trim().isEmpty()) {
                view.showMessage("Aviso", "Nome da tarefa não pode estar vazio!");
                return;
            }

            taskService.updateTaskName(taskId, newName.trim());
            refreshTaskList();
            view.showMessage("Sucesso", "Tarefa editada com sucesso!");

        } catch (IllegalArgumentException e) {
            view.showMessage("Aviso", e.getMessage());
        } catch (Exception e) {
            view.showMessage("Erro", "Erro ao editar tarefa: " + e.getMessage());
        }
    }

    public void deleteTask(int taskId) {
        try {
            taskService.deleteTask(taskId);
            refreshTaskList();

        } catch (IllegalArgumentException e) {
            view.showMessage("Aviso", e.getMessage());
        } catch (Exception e) {
            view.showMessage("Erro", "Erro ao deletar tarefa: " + e.getMessage());
        }
    }

    public void refreshTaskList() {
        try {
            List<TaskEntity> tasks = taskService.getAllTasks();
            view.updateTaskList(tasks);
        } catch (Exception e) {
            view.showMessage("Erro", "Erro ao carregar tarefas: " + e.getMessage());
        }
    }

    public void filterTasks(boolean showCompleted) {
        try {
            List<TaskEntity> tasks = taskService.getTasksByStatus(showCompleted);
            view.updateTaskList(tasks);
        } catch (Exception e) {
            view.showMessage("Erro", "Erro ao filtrar tarefas: " + e.getMessage());
        }
    }

    public int[] getTaskStats() {
        try {
            return taskService.getTaskStatistics();
        } catch (Exception e) {
            return new int[]{0, 0, 0};
        }
    }

    public void shutdown() {
        try {
            taskService.shutdown();
        } catch (Exception e) {
            view.showMessage("Erro", "Erro ao finalizar aplicação: " + e.getMessage());
        }
    }
}