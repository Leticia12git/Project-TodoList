package com.leticia;

import com.leticia.controller.TaskController;
import com.leticia.view.TaskView;

public class Main {
    public static void main(String[] args) {
        try {
            TaskController controller = new TaskController();
            TaskView view = new TaskView(controller);
            controller.setView(view);
            view.run();

        } catch (Exception e) {
            System.err.println("Erro crítico na aplicação: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }

    }
}