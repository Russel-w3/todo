package org.example.todo.service;

import org.example.todo.entity.Todo;
import org.example.todo.repository.TodoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class TodoService {

    private final TodoRepository todoRepository;

    public TodoService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    public List<Todo> index() {
        return todoRepository.findAll();
    }

    public Todo create(Todo todo) {
        return todoRepository.save(todo);
    }

    public Todo update(String id, Todo todo) {
        Optional<Todo> toUpdateTodo = todoRepository.findById(id);
        if (toUpdateTodo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Todo not found!");
        }
        Todo todoToSave = toUpdateTodo.get();
        String text = todo.getText();
        Boolean done = todo.getDone();
        if (text != null) {
            todoToSave.setText(text);
        }
        if (done != null) {
            todoToSave.setDone(done);
        }
        return todoRepository.save(todoToSave);
    }

    public void delete(String id) {
        Optional<Todo> toDeleteTodo = todoRepository.findById(id);
        if (toDeleteTodo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Todo not found!");
        }
        todoRepository.delete(toDeleteTodo.get());
    }
}
