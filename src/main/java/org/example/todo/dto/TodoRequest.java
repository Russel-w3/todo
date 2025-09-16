package org.example.todo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TodoRequest {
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

