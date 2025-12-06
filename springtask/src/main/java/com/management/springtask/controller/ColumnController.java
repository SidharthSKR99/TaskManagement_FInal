package com.management.springtask.controller;

import com.management.springtask.model.BoardColumn;
import com.management.springtask.repository.ColumnRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/columns")
public class ColumnController {

    private final ColumnRepository columnRepository;

    public ColumnController(ColumnRepository columnRepository) {
        this.columnRepository = columnRepository;
    }

    @GetMapping
    public List<BoardColumn> getAllColumns() {
        // JPA is smart enough to fetch the associated Tasks automatically
        // because of the @OneToMany relationship we defined in Phase 1!
        return columnRepository.findAll();
    }
}
