package com.example.todoapp;

import java.time.LocalDate;
import java.util.List;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class TodoService {
    private static final int PAGE_SIZE = 10;

    private final TodoMapper todoMapper;

    public TodoService(TodoMapper todoMapper) {
        this.todoMapper = todoMapper;
    }

    public record TodoPage(List<Todo> todos, int page, int totalPages) {}

    @Transactional(readOnly = true)
    public TodoPage searchPage(String keyword, String category, String order, boolean showCompleted,
            boolean trashView, int requestedPage) {
        int matchingCount = todoMapper.countMatching(keyword, category, showCompleted, trashView);
        int totalPages = Math.max(1, Math.ceilDiv(matchingCount, PAGE_SIZE));
        int page = Math.clamp(requestedPage, 1, totalPages);
        int offset = (page - 1) * PAGE_SIZE;
        List<Todo> todos = searchList(keyword, category, order, showCompleted, trashView, PAGE_SIZE, offset);
        return new TodoPage(todos, page, totalPages);
    }

    public List<Todo> searchForExport(String keyword, String category, String order, boolean showCompleted, boolean trashView) {
        return searchList(keyword, category, order, showCompleted, trashView, null, null);
    }

    private List<Todo> searchList(String keyword, String category, String order, boolean showCompleted,
            boolean trashView, Integer limit, Integer offset) {
        return todoMapper.search(keyword, category, order, null, null, showCompleted, trashView, true, limit, offset);
    }

    public List<Todo> search(String keyword, String category, String order, LocalDate from, LocalDate to) {
        return todoMapper.search(keyword, category, order, from, to, true, false, false, null, null);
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
        int deletedRows = todoMapper.markDeleted(id);
        if (deletedRows > 0) {
            log.info("削除 id={}", id);
        }
        return deletedRows;
    }

    public int setPinned(Long id, boolean pinned) {
        return todoMapper.setPinned(id, pinned);
    }

    public int restore(Long id) {
        int restoredRows = todoMapper.restore(id);
        if (restoredRows > 0) {
            log.info("復元 id={}", id);
        }
        return restoredRows;
    }
}
