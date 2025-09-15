package com.leticia.view;

import com.leticia.controller.TaskController;
import com.leticia.model.TaskEntity;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.graphics.Font;
import org.eclipse.swt.graphics.FontData;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.*;

import java.util.List;



public class TaskView {

    private TaskController controller;
    private Table table;
    private Text taskInput;
    private Shell shell;

    public TaskView(TaskController controller) {
        this.controller = controller;
    }


    public void run() {
        Display display = new Display();
        shell = new Shell(display);
        createUI();

        controller.startApplication();

        shell.open();
        while (!shell.isDisposed()) {
            if (!display.readAndDispatch()) {
                display.sleep();
            }
        }

        controller.shutdown();
        display.dispose();
    }

    private void createUI() {
        shell.setSize(1000, 600);
        shell.setLayout(new GridLayout(1, false));

        Label titleLabel = new Label(shell, SWT.NONE);
        titleLabel.setText(" Minha Lista de Tarefas ");

        Font titleFont = createFont(titleLabel.getFont(), 16, SWT.BOLD);
        titleLabel.setFont(titleFont);
        titleLabel.setLayoutData(new GridData(SWT.CENTER, SWT.CENTER, true, false));

        createInputArea();
        createTable();
        createButtons();
    }

    private void createInputArea() {
        Composite inputComposite = new Composite(shell, SWT.NONE);
        GridLayout inputLayout = new GridLayout(2, false);
        inputLayout.marginHeight = 15;
        inputLayout.marginWidth = 15;
        inputComposite.setLayout(inputLayout);
        inputComposite.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));

        taskInput = new Text(inputComposite, SWT.BORDER);
        GridData inputData = new GridData(SWT.FILL, SWT.CENTER, true, false);
        inputData.heightHint = 35;
        inputData.widthHint = 400;
        taskInput.setLayoutData(inputData);
        taskInput.setMessage("Digite uma nova tarefa...");

        Font inputFont = createFont(taskInput.getFont(), 12, SWT.NORMAL);
        taskInput.setFont(inputFont);

        Button addButton = new Button(inputComposite, SWT.PUSH);
        addButton.setText("Adicionar");

        GridData buttonData = new GridData(SWT.CENTER, SWT.CENTER, false, false);
        buttonData.heightHint = 35;
        buttonData.widthHint = 120;
        addButton.setLayoutData(buttonData);

        Font buttonFont = createFont(addButton.getFont(), 11, SWT.BOLD);
        addButton.setFont(buttonFont);

        addButton.addSelectionListener(new SelectionAdapter() {
            @Override
            public void widgetSelected(SelectionEvent e) {
                String taskName = taskInput.getText();
                controller.addTask(taskName);
            }
        });

        taskInput.addListener(SWT.KeyDown, event -> {
            if (event.keyCode == SWT.CR || event.keyCode == SWT.KEYPAD_CR) {
                String taskName = taskInput.getText();
                controller.addTask(taskName);
            }
        });
    }

    private void createTable() {
        table = new Table(shell, SWT.BORDER | SWT.FULL_SELECTION);
        GridData tableData = new GridData(SWT.FILL, SWT.FILL, true, true);
        tableData.heightHint = 200;
        table.setLayoutData(tableData);
        table.setHeaderVisible(true);
        table.setLinesVisible(true);

        Font tableFont = createFont(table.getFont(), 11, SWT.BOLD);
        table.setFont(tableFont);

        Display display = shell.getDisplay();

        table.setBackground(display.getSystemColor(SWT.COLOR_GRAY));

        table.setForeground(display.getSystemColor(SWT.COLOR_BLACK));

        TableColumn idColumn = new TableColumn(table, SWT.NONE);
        idColumn.setText("ID");
        idColumn.setWidth(80);

        TableColumn taskColumn = new TableColumn(table, SWT.NONE);
        taskColumn.setText("Tarefa");
        taskColumn.setWidth(700);

        TableColumn statusColumn = new TableColumn(table, SWT.NONE);
        statusColumn.setText("Status");
        statusColumn.setWidth(200);

        table.addListener(SWT.MouseDoubleClick, event -> {
            int selectedIndex = table.getSelectionIndex();
            if (selectedIndex != -1) {
                TableItem item = table.getItem(selectedIndex);
                int taskId = Integer.parseInt(item.getText(0));
                controller.toggleTaskStatus(taskId);
            }
        });
    }

    private void createButtons() {
        Composite buttonComposite = new Composite(shell, SWT.NONE);
        GridLayout buttonLayout = new GridLayout(3, true);
        buttonLayout.marginHeight = 15;
        buttonLayout.marginWidth = 15;
        buttonLayout.horizontalSpacing = 10;
        buttonComposite.setLayout(buttonLayout);
        buttonComposite.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));

        Font buttonFont = createFont(shell.getFont(), 10, SWT.BOLD);


        Button toggleButton = new Button(buttonComposite, SWT.PUSH);
        toggleButton.setText("Concluir/Pendente");
        GridData toggleData = new GridData(SWT.FILL, SWT.CENTER, true, false);
        toggleData.heightHint = 30;
        toggleButton.setLayoutData(toggleData);
        toggleButton.setFont(buttonFont);
        toggleButton.addSelectionListener(new SelectionAdapter() {
            @Override
            public void widgetSelected(SelectionEvent e) {
                int selectedIndex = table.getSelectionIndex();
                if (selectedIndex == -1) {
                    showMessage("Aviso", "Selecione uma tarefa!");
                    return;
                }
                TableItem item = table.getItem(selectedIndex);
                int taskId = Integer.parseInt(item.getText(0));
                controller.toggleTaskStatus(taskId);
            }
        });

        Button editButton = new Button(buttonComposite, SWT.PUSH);
        editButton.setText("Editar");
        GridData editData = new GridData(SWT.FILL, SWT.CENTER, true, false);
        editData.heightHint = 30;
        editButton.setLayoutData(editData);
        editButton.setFont(buttonFont);
        editButton.addSelectionListener(new SelectionAdapter() {
            @Override
            public void widgetSelected(SelectionEvent e) {
                showEditDialog();
            }
        });


        Button deleteButton = new Button(buttonComposite, SWT.PUSH);
        deleteButton.setText(" Deletar");
        GridData deleteData = new GridData(SWT.FILL, SWT.CENTER, true, false);
        deleteData.heightHint = 30;
        deleteButton.setLayoutData(deleteData);
        deleteButton.setFont(buttonFont);
        deleteButton.addSelectionListener(new SelectionAdapter() {
            @Override
            public void widgetSelected(SelectionEvent e) {
                showDeleteConfirmation();
            }
        });
    }

    public void updateTaskList(List<TaskEntity> tasks) {
        if (table == null || table.isDisposed()) {
            return;
        }

        table.removeAll();

        for (TaskEntity task : tasks) {
            TableItem item = new TableItem(table, SWT.NONE);
            item.setText(0, String.valueOf(task.getId()));
            item.setText(1, task.getName());
            item.setText(2, task.isDone() ? " Concluída" : " Pendente");
        }
    }

    public void showMessage(String title, String message) {
        if (shell == null || shell.isDisposed()) {
            return;
        }

        MessageBox msgBox = new MessageBox(shell, SWT.ICON_INFORMATION | SWT.OK);
        msgBox.setText(title);
        msgBox.setMessage(message);
        msgBox.open();
    }

    public void clearInput() {
        if (taskInput != null && !taskInput.isDisposed()) {
            taskInput.setText("");
        }
    }

    private void showEditDialog() {
        int selectedIndex = table.getSelectionIndex();
        if (selectedIndex == -1) {
            showMessage("Aviso", "Selecione uma tarefa para editar!");
            return;
        }

        TableItem item = table.getItem(selectedIndex);
        int taskId = Integer.parseInt(item.getText(0));
        String currentName = item.getText(1);

        Shell dialog = new Shell(shell, SWT.DIALOG_TRIM | SWT.APPLICATION_MODAL);
        dialog.setText("Editar Tarefa");
        dialog.setSize(400, 200);
        dialog.setLayout(new GridLayout(2, false));

        Label label = new Label(dialog, SWT.NONE);
        label.setText("Nome da tarefa:");
        Font labelFont = createFont(label.getFont(), 11, SWT.NORMAL);
        label.setFont(labelFont);
        label.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 2, 1));

        Text editText = new Text(dialog, SWT.BORDER);
        editText.setText(currentName);
        GridData editTextData = new GridData(SWT.FILL, SWT.CENTER, true, false, 2, 1);
        editTextData.heightHint = 30;
        editText.setLayoutData(editTextData);
        Font editFont = createFont(editText.getFont(), 11, SWT.NORMAL);
        editText.setFont(editFont);

        Button okButton = new Button(dialog, SWT.PUSH);
        okButton.setText("OK");
        GridData okData = new GridData(SWT.FILL, SWT.CENTER, true, false);
        okData.heightHint = 30;
        okButton.setLayoutData(okData);

        Button cancelButton = new Button(dialog, SWT.PUSH);
        cancelButton.setText("Cancelar");
        GridData cancelData = new GridData(SWT.FILL, SWT.CENTER, true, false);
        cancelData.heightHint = 30;
        cancelButton.setLayoutData(cancelData);

        okButton.addSelectionListener(new SelectionAdapter() {
            @Override
            public void widgetSelected(SelectionEvent e) {
                String newName = editText.getText();
                controller.editTask(taskId, newName);
                dialog.dispose();
            }
        });

        cancelButton.addSelectionListener(new SelectionAdapter() {
            @Override
            public void widgetSelected(SelectionEvent e) {
                dialog.dispose();
            }
        });

        dialog.open();
    }

    private void showDeleteConfirmation() {
        int selectedIndex = table.getSelectionIndex();
        if (selectedIndex == -1) {
            showMessage("Aviso", "Selecione uma tarefa para deletar!");
            return;
        }

        TableItem item = table.getItem(selectedIndex);
        int taskId = Integer.parseInt(item.getText(0));

        int result = ConfirmDialog.confirm(shell, "Confirmar", "Tem certeza que deseja deletar esta tarefa?");
        if (result == SWT.YES) {
            controller.deleteTask(taskId);
        }
    }

    private Font createFont(Font baseFont, int size, int style) {
        FontData[] fontData = baseFont.getFontData();
        for (FontData fd : fontData) {
            fd.setHeight(size);
            fd.setStyle(style);
        }
        return new Font(shell.getDisplay(), fontData);
    }

    public static class ConfirmDialog {
        public static int confirm(Shell parent, String title, String message) {
            MessageBox msgBox = new MessageBox(parent, SWT.ICON_QUESTION | SWT.YES | SWT.NO);
            msgBox.setText(title);
            msgBox.setMessage(message);
            return msgBox.open();
        }
    }
}