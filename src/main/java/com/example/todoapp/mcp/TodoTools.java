package com.example.todoapp.mcp;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

import com.example.todoapp.Todo;
import com.example.todoapp.TodoService;
import com.example.todoapp.api.HolidayClient;
import com.example.todoapp.api.TodoDto;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Component
public class TodoTools {
    private static final Set<String> CATEGORIES = Set.of("デザイン", "マーケティング", "プログラミング", "資格", "就職活動");
    private static final ZoneId TOKYO = ZoneId.of("Asia/Tokyo");

    private final TodoService todoService;
    private final HolidayClient holidayClient;

    public TodoTools(TodoService todoService, HolidayClient holidayClient) {
        this.todoService = todoService;
        this.holidayClient = holidayClient;
    }

    @McpTool(name = "list_todos", description = "やることの一覧を返す（期間・ジャンルで絞れる）")
    public List<TodoDto> listTodos(
            @McpToolParam(required = false, description = "検索キーワード") String keyword,
            @McpToolParam(required = false, description = "ジャンル") String category,
            @McpToolParam(required = false, description = "期間の開始日（yyyy-MM-dd）") String from,
            @McpToolParam(required = false, description = "期間の終了日（yyyy-MM-dd）") String to) {
        LocalDate fromDate = from == null ? null : LocalDate.parse(from);
        LocalDate toDate = to == null ? null : LocalDate.parse(to);

        return todoService.search(keyword, category, "asc", fromDate, toDate).stream()
                .map(TodoDto::from)
                .toList();
    }

    public record WeekSummary(int totalCount, Map<String, Long> countsByCategory, long overdueCount) {}

    @McpTool(name = "summarize_week", description = "期限で期間を絞り、やることの総件数・ジャンル別件数・期限を過ぎた未完了の件数を数えて要約する")
    public WeekSummary summarizeWeek(
            @McpToolParam(required = false, description = "期間の開始日（yyyy-MM-dd、当日を含む。省略時は下限なし）") String from,
            @McpToolParam(required = false, description = "期間の終了日（yyyy-MM-dd、当日を含む。省略時は上限なし）") String to) {
        LocalDate fromDate = from == null ? null : LocalDate.parse(from);
        LocalDate toDate = to == null ? null : LocalDate.parse(to);
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("終了日は開始日と同じ日か、それより後の日にしてください");
        }

        List<Todo> todos = todoService.search(null, null, "asc", fromDate, toDate);
        Map<String, Long> countsByCategory = todos.stream()
                .collect(Collectors.groupingBy(Todo::getCategory, TreeMap::new, Collectors.counting()));
        LocalDate today = LocalDate.now(TOKYO);
        long overdueCount = todos.stream()
                .filter(todo -> !Boolean.TRUE.equals(todo.getCompleted()))
                .filter(todo -> todo.getDueDate() != null && todo.getDueDate().isBefore(today))
                .count();
        return new WeekSummary(todos.size(), countsByCategory, overdueCount);
    }

    @McpTool(name = "get_todo", description = "やることを1件返す")
    public TodoDto getTodo(@McpToolParam(required = true, description = "やることの番号") Long id) {
        Todo todo = todoService.findById(id);
        if (todo == null) {
            throw new IllegalArgumentException("指定されたやることが見つかりません");
        }
        return TodoDto.from(todo);
    }

    @McpTool(name = "add_todo", description = "やることを1件足す")
    public TodoDto addTodo(
            @McpToolParam(required = true, description = "やることの名前") String title,
            @McpToolParam(required = false, description = "メモ") String detail,
            @McpToolParam(required = true, description = "ジャンル（デザイン・マーケティング・プログラミング・資格・就職活動）") String category,
            @McpToolParam(required = true, description = "優先度（1・2・3）") Integer priority,
            @McpToolParam(required = false, description = "期限（yyyy-MM-dd）") String dueDate) {
        if (category == null || !CATEGORIES.contains(category)) {
            throw new IllegalArgumentException("ジャンルはデザイン・マーケティング・プログラミング・資格・就職活動から選んでください");
        }

        Todo todo = new Todo();
        todo.setTitle(title);
        todo.setDetail(detail);
        todo.setCategory(category);
        todo.setPriority(priority);
        todo.setDueDate(dueDate == null ? null : LocalDate.parse(dueDate));
        todo.setCompleted(false);
        todoService.create(todo);
        return getTodo(todo.getId());
    }

    @McpTool(name = "update_todo", description = "やることを1件直す（期限を変えるのもこれ）")
    public TodoDto updateTodo(
            @McpToolParam(required = true, description = "やることの番号") Long id,
            @McpToolParam(required = false, description = "新しい名前") String title,
            @McpToolParam(required = false, description = "新しいメモ") String detail,
            @McpToolParam(required = false, description = "新しいジャンル（デザイン・マーケティング・プログラミング・資格・就職活動）") String category,
            @McpToolParam(required = false, description = "新しい優先度（1・2・3）") Integer priority,
            @McpToolParam(required = false, description = "新しい期限（yyyy-MM-dd）") String dueDate) {
        Todo todo = todoService.findById(id);
        if (todo == null) {
            throw new IllegalArgumentException("指定されたやることが見つかりません");
        }
        if (category != null && !CATEGORIES.contains(category)) {
            throw new IllegalArgumentException("ジャンルはデザイン・マーケティング・プログラミング・資格・就職活動から選んでください");
        }

        if (title != null) {
            todo.setTitle(title);
        }
        if (detail != null) {
            todo.setDetail(detail);
        }
        if (category != null) {
            todo.setCategory(category);
        }
        if (priority != null) {
            todo.setPriority(priority);
        }
        if (dueDate != null) {
            todo.setDueDate(LocalDate.parse(dueDate));
        }
        todoService.update(todo);
        return getTodo(id);
    }

    @McpTool(name = "complete_todo", description = "やることを完了にする")
    public TodoDto completeTodo(@McpToolParam(required = true, description = "やることの番号") Long id) {
        Todo todo = todoService.findById(id);
        if (todo == null) {
            throw new IllegalArgumentException("指定されたやることが見つかりません");
        }

        todo.setCompleted(true);
        todoService.update(todo);
        return getTodo(id);
    }

    @McpTool(name = "delete_todo", description = "やることを1件消す")
    public String deleteTodo(@McpToolParam(required = true, description = "やることの番号") Long id) {
        if (todoService.delete(id) == 0) {
            throw new IllegalArgumentException("指定されたやることが見つかりません");
        }
        return "やることを削除しました（番号: " + id + "）";
    }

    @McpTool(name = "find_free_days", description = "期間の中で、期限のやることが無く、土日でも祝日でもない「空いている日」を返す。やることの期限を動かす先を決めるのに使う")
    public List<String> findFreeDays(
            @McpToolParam(required = true, description = "期間の開始日（yyyy-MM-dd）") String from,
            @McpToolParam(required = true, description = "期間の終了日（yyyy-MM-dd）") String to) {
        LocalDate fromDate = LocalDate.parse(from);
        LocalDate toDate = LocalDate.parse(to);
        if (fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("終了日は開始日と同じ日か、それより後の日にしてください");
        }

        Set<LocalDate> busyDays = todoService.search(null, null, "asc", fromDate, toDate).stream()
                .map(Todo::getDueDate)
                .collect(Collectors.toSet());
        Set<String> holidays = holidayClient.fetchHolidays()
                .orElseThrow(() -> new IllegalStateException("祝日を取得できなかったため、空いている日を確認できません"))
                .keySet();

        return fromDate.datesUntil(toDate.plusDays(1))
                .filter(day -> !busyDays.contains(day))
                .filter(day -> day.getDayOfWeek() != DayOfWeek.SATURDAY && day.getDayOfWeek() != DayOfWeek.SUNDAY)
                .map(LocalDate::toString)
                .filter(day -> !holidays.contains(day))
                .toList();
    }
}
