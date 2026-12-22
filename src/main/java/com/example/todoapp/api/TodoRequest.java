package com.example.todoapp.api;

import java.time.LocalDate;

import com.example.todoapp.Todo;
import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TodoRequest(
        @NotBlank(message = "やることを入力してください")
        @Size(max = 255, message = "やることは255文字以内で入力してください")
        String title,

        @Size(max = 255, message = "メモは255文字以内で入力してください")
        String detail,

        @NotBlank(message = "ジャンルを選んでください")
        String category,

        @NotNull(message = "優先度を選んでください")
        Integer priority,

        @JsonAlias("due_date") LocalDate dueDate,
        Boolean completed) {

    Todo toTodo() {
        Todo todo = new Todo();
        todo.setTitle(title);
        todo.setDetail(detail);
        todo.setCategory(category);
        todo.setPriority(priority);
        todo.setDueDate(dueDate);
        todo.setCompleted(completed);
        return todo;
    }
}
