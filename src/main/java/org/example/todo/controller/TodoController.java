package org.example.todo.controller;

import jakarta.validation.Valid;
import org.example.todo.dto.TodoRequest;
import org.example.todo.dto.mapper.TodoMapper;
import org.example.todo.entity.Todo;
import org.example.todo.service.TodoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/todos")
public class TodoController {

    private final TodoService todoService;

    private final TodoMapper todoMapper;

    public TodoController(TodoService todoService, TodoMapper todoMapper) {
        this.todoService = todoService;
        this.todoMapper = todoMapper;
    }

    @GetMapping
    List<Todo> index() {
        return todoService.index();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    Todo create(@Valid @RequestBody TodoRequest todoRequest) {
        return todoService.create(todoMapper.toEntity(todoRequest));
    }

    @PutMapping("/{id}")
    Todo update(@PathVariable String id, @Valid @RequestBody TodoRequest todoRequest) {
        return todoService.update(id, todoMapper.toEntity(todoRequest));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable String id) {
        todoService.delete(id);
    }
}
