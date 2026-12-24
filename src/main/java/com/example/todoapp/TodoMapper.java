package com.example.todoapp;

import java.time.LocalDate;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TodoMapper {
    List<Todo> search(@Param("keyword") String keyword, @Param("category") String category,
            @Param("order") String order, @Param("from") LocalDate from, @Param("to") LocalDate to,
            @Param("showCompleted") boolean showCompleted, @Param("trashView") boolean trashView,
            @Param("listOrder") boolean listOrder, @Param("limit") Integer limit, @Param("offset") Integer offset);

    int countMatching(@Param("keyword") String keyword, @Param("category") String category,
            @Param("showCompleted") boolean showCompleted, @Param("trashView") boolean trashView);

    Todo findById(@Param("id") Long id);

    void insert(Todo todo);

    int update(Todo todo);

    int setPinned(@Param("id") Long id, @Param("pinned") boolean pinned);

    int markDeleted(@Param("id") Long id);

    int restore(@Param("id") Long id);
}
