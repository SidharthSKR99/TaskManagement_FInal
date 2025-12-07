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
    private final com.management.springtask.repository.UserRepository userRepository;

    public DataLoader(ColumnRepository columnRepository,
            TaskRepository taskRepository,
            com.management.springtask.repository.UserRepository userRepository) {
        this.columnRepository = columnRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // Only load data if the DB is empty
        if (columnRepository.count() == 0) {

            // 1. Create Users
            com.management.springtask.model.User alice = new com.management.springtask.model.User(
                    null,
                    "Alice (Leader)",
                    "alice@test.com",
                    "$2a$10$sW.d./8KeX8v.5sW/8KeX.sW.d./8KeX8v.5sW/8KeX.sW.d./", // "password" hash (placeholder)
                    com.management.springtask.model.Role.LEADER);
            userRepository.save(alice);

            com.management.springtask.model.User bob = new com.management.springtask.model.User(
                    null,
                    "Bob (Member)",
                    "bob@test.com",
                    "$2a$10$sW.d./8KeX8v.5sW/8KeX.sW.d./8KeX8v.5sW/8KeX.sW.d./",
                    com.management.springtask.model.Role.MEMBER);
            userRepository.save(bob);

            com.management.springtask.model.User charlie = new com.management.springtask.model.User(
                    null,
                    "Charlie (Member)",
                    "charlie@test.com",
                    "$2a$10$sW.d./8KeX8v.5sW/8KeX.sW.d./8KeX8v.5sW/8KeX.sW.d./",
                    com.management.springtask.model.Role.MEMBER);
            userRepository.save(charlie);

            // 2. Create Columns
            BoardColumn todo = new BoardColumn();
            todo.setTitle("To Do");
            columnRepository.save(todo);

            BoardColumn progress = new BoardColumn();
            progress.setTitle("In Progress");
            columnRepository.save(progress);

            BoardColumn done = new BoardColumn();
            done.setTitle("Done");
            columnRepository.save(done);

            // 3. Create Task
            Task t1 = new Task();
            t1.setTitle("Learn Spring Boot");
            t1.setPosition(1.0);
            t1.setColumn(todo);
            t1.setAssignee(bob); // Assign to Bob
            t1.setDeadline(java.time.LocalDateTime.now().plusDays(2)); // Due in 2 days
            taskRepository.save(t1);

            System.out.println("✅ Database initialized with dummy data & users!");
        }
    }
}