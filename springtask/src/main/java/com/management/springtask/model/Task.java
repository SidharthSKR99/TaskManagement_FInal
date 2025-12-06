package com.management.springtask.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity // Tells Hibernate: "Make a table out of this class"
@Data // Lombok: Generates Getters, Setters, toString
@NoArgsConstructor // JPA needs an empty constructor
@AllArgsConstructor
public class Task {

    @Id // The Primary Key
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-increment (1, 2, 3...)
    private Long id;

    private String title;
    private String description;

    // "Double" allows us to insert between 1 and 2 (e.g., 1.5)
    // This is the secret to fast drag-and-drop reordering!
    private Double position;

    // Relationships
    // Many Tasks belong to One Column
    @ManyToOne
    @JoinColumn(name = "column_id") // The Foreign Key column name in the DB
    @JsonIgnore
    private BoardColumn column;
}
