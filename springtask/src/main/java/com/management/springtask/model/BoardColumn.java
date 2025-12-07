package com.management.springtask.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
public class BoardColumn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    // One Column has Many Tasks
    @OneToMany(mappedBy = "column", cascade = CascadeType.ALL)
    private List<Task> tasks;

    public BoardColumn() {
    }

    public BoardColumn(Long id, String title, List<Task> tasks) {
        this.id = id;
        this.title = title;
        this.tasks = tasks;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<Task> getTasks() {
        return tasks;
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
    }

    @Override
    public String toString() {
        return "BoardColumn{" +
                "id=" + id +
                ", title='" + title + '\'' +
                '}';
    }
}
