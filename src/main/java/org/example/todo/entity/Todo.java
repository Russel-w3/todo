package org.example.todo.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Getter
@Setter
public class Todo {
    @Id
    private String id;
    @NotBlank(message = "Text cannot be empty!")
    private String text;
    private Boolean done;

    public Todo(String id, String text, Boolean done) {
        this.id = id;
        this.text = text;
        this.done = done;
    }

    public Todo() {

    }

    @PrePersist
    public void ensureId() {
        this.id = UUID.randomUUID().toString();
    }
}
