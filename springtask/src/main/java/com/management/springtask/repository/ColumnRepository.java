package com.management.springtask.repository;

import com.management.springtask.model.BoardColumn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ColumnRepository extends JpaRepository<BoardColumn, Long> {
    // Standard CRUD operations are built-in
}
