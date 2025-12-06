package com.management.springtask;

import com.management.springtask.model.BoardColumn;
import com.management.springtask.model.Task;
import com.management.springtask.repository.ColumnRepository;
import com.management.springtask.repository.TaskRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final ColumnRepository columnRepository;
    private final TaskRepository taskRepository;

    public DataLoader(ColumnRepository columnRepository, TaskRepository taskRepository) {
        this.columnRepository = columnRepository;
        this.taskRepository = taskRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // 1. Create Columns
        BoardColumn todo = new BoardColumn();
        todo.setTitle("To Do");
        columnRepository.save(todo);

        BoardColumn doing = new BoardColumn();
        doing.setTitle("In Progress");
        columnRepository.save(doing);

        // 2. Create Tasks
        Task t1 = new Task();
        t1.setTitle("Learn Spring Boot");
        t1.setPosition(1.0);
        t1.setColumn(todo); // Link to Column
        taskRepository.save(t1);

        Task t2 = new Task();
        t2.setTitle("Build Trello Clone");
        t2.setPosition(2.0);
        t2.setColumn(todo);
        taskRepository.save(t2);

        System.out.println("✅ Database initialized with dummy data!");
    }
}
