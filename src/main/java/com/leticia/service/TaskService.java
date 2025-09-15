package com.leticia.service;

import com.leticia.model.TaskEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;


public class TaskService {

    private static final Logger logger = LoggerFactory.getLogger(TaskService.class);
    
    private final Dao taskDao;
    private final DataBaseService dbService;


    public TaskService() {
        this.dbService = DataBaseService.getInstance();
        this.taskDao = new Dao();
    }


    public void initialize() {
        dbService.conection();
    }

    public TaskEntity createTask(String name) {
        validateTaskName(name);
        TaskEntity task = new TaskEntity(name, 0, false);
        taskDao.insert(task);
        return task;
    }


    public void toggleTaskStatus(int taskId) {
        TaskEntity task = findTaskById(taskId);
        boolean newStatus = !task.isDone();
        task.setDone(newStatus);

        taskDao.update(task);

        String status = newStatus ? "concluída" : "pendente";
        logger.debug("Tarefa {} marcada como {}", taskId, status);
    }


    public void updateTaskName(int taskId, String newName) {
        validateTaskName(newName);
        TaskEntity task = findTaskById(taskId);

        // Regra de negócio: não permitir nome duplicado (opcional)
        // if (isTaskNameExists(newName, taskId)) {
        //     throw new IllegalArgumentException("Já existe uma tarefa com este nome!");
        // }

        task.setName(newName);
        taskDao.update(task);
    }


    public void deleteTask(int taskId) {
        TaskEntity task = findTaskById(taskId);
        taskDao.delete(task.getId());

    }

    public List<TaskEntity> getAllTasks() {
        return taskDao.findAll();
    }

    public List<TaskEntity> getTasksByStatus(boolean done) {
        List<TaskEntity> tasks = taskDao.findByStatus(done);
        String status = done ? "concluídas" : "pendentes";
        logger.debug("Carregando {} tarefas {}", tasks.size(), status);
        return tasks;
    }

    public int[] getTaskStatistics() {
        List<TaskEntity> allTasks = getAllTasks();
        int total = allTasks.size();
        int completed = 0;
        int pending = 0;

        for (TaskEntity task : allTasks) {
            if (task.isDone()) {
                completed++;
            } else {
                pending++;
            }
        }

        return new int[]{total, completed, pending};
    }

    public int completeAllTasks() {
        List<TaskEntity> pendingTasks = getTasksByStatus(false);

        for (TaskEntity task : pendingTasks) {
            task.setDone(true);
            taskDao.update(task);
        }
        return pendingTasks.size();
    }

    public int clearCompletedTasks() throws Exception {
        List<TaskEntity> completedTasks = getTasksByStatus(true);

        for (TaskEntity task : completedTasks) {
            taskDao.delete(task.getId());
        }
        return completedTasks.size();
    }

    public void shutdown() {
        try {
            dbService.closedConnection();
        } catch (Exception e) {
            logger.error("Erro ao finalizar TaskService", e);
        }
    }


    private void validateTaskName(String name) throws IllegalArgumentException {
        if (name == null) {
            throw new IllegalArgumentException("Nome da tarefa não pode ser nulo!");
        }

        String trimmedName = name.trim();

        if (trimmedName.isEmpty()) {
            throw new IllegalArgumentException("Nome da tarefa não pode estar vazio!");
        }

        if (trimmedName.replaceAll("\\s+", "").isEmpty()) {
            throw new IllegalArgumentException("Nome da tarefa não pode conter apenas espaços!");
        }
    }

    private TaskEntity findTaskById(int taskId) {
        if (taskId <= 0) {
            throw new IllegalArgumentException("ID da tarefa deve ser positivo!");
        }

        TaskEntity task = taskDao.findById(taskId);
        if (task == null) {
            throw new IllegalArgumentException("Tarefa não encontrada (ID: " + taskId + ")!");
        }

        return task;
    }

    private boolean isTaskNameExists(String name, int excludeTaskId) {
        List<TaskEntity> allTasks = taskDao.findAll();

        for (TaskEntity task : allTasks) {
            if (task.getId() != excludeTaskId &&
                    task.getName() != null &&
                    task.getName().trim().equalsIgnoreCase(name.trim())) {
                return true;
            }
        }

        return false;
    }
}