package com.example.todoapp;

import java.time.LocalDate;
import java.util.List;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class TodoService {
    private final TodoMapper todoMapper;

    public TodoService(TodoMapper todoMapper) {
        this.todoMapper = todoMapper;
    }

    public List<Todo> search(String keyword, String category, String order, boolean showCompleted) {
        return todoMapper.search(keyword, category, order, null, null, showCompleted);
    }

    public List<Todo> search(String keyword, String category, String order, LocalDate from, LocalDate to) {
        return todoMapper.search(keyword, category, order, from, to, true);
    }

    public Todo findById(Long id) {
        return todoMapper.findById(id);
    }

    public void create(Todo todo) {
        log.info("登録 id={}", todo.getId());
        todoMapper.insert(todo);
    }

    public int update(Todo todo) {
        int updatedRows = todoMapper.update(todo);
        if (updatedRows > 0) {
            log.info("編集 id={}", todo.getId());
        }
        return updatedRows;
    }

    public int delete(Long id) {
        int deletedRows = todoMapper.deleteById(id);
        if (deletedRows > 0) {
            log.info("削除 id={}", id);
        }
        return deletedRows;
    }
}
