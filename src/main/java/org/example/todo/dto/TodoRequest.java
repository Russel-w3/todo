package org.example.todo.dto;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class TodoRequest {
    @Id
    private String id;
    @NotBlank(message = "Text cannot be empty!")
    private String text;
    private Boolean done;

    public TodoRequest(String text, Boolean done) {
        this.text = text;
        this.done = done;
    }

    public TodoRequest() {

    }
}

