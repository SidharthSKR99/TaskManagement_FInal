package com.management.springtask.model;

import jakarta.persistence.*;
import lombok.Data;
import java.util.List;

@Entity
@Data
public class BoardColumn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    // One Column has Many Tasks
    // "mappedBy" tells JPA: "Go look at the 'column' field in the Task class to figure this out"
    // CascadeType.ALL: If I delete a Column, delete all its Tasks too.
    @OneToMany(mappedBy = "column", cascade = CascadeType.ALL)
    private List<Task> tasks;
}
