package com.example.todoapp;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class HomeController {
    private final TodoService todoService;

    public HomeController(TodoService todoService) {
        this.todoService = todoService;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("title", "やること管理");
        return "index";
    }

    @GetMapping("/todos")
    public String todos(@RequestParam(name = "keyword", defaultValue = "") String keyword,
            @RequestParam(name = "category", defaultValue = "") String category,
            @RequestParam(name = "order", defaultValue = "asc") String order,
            @RequestParam(name = "showCompleted", defaultValue = "false") boolean showCompleted,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "trash", defaultValue = "") String trash, Model model) {
        String sortOrder = "desc".equals(order) ? "desc" : "asc";
        boolean trashView = "1".equals(trash);
        TodoService.TodoPage todoPage = todoService.searchPage(keyword, category, sortOrder, showCompleted, trashView, page);
        model.addAttribute("todos", todoPage.todos());
        model.addAttribute("page", todoPage.page());
        model.addAttribute("totalPages", todoPage.totalPages());
        model.addAttribute("keyword", keyword);
        model.addAttribute("category", category);
        model.addAttribute("order", sortOrder);
        model.addAttribute("showCompleted", showCompleted);
        model.addAttribute("trashView", trashView);
        return "todos";
    }

    @PostMapping("/todos")
    public String createTodo(@ModelAttribute("todo") Todo todo, RedirectAttributes redirectAttributes) {
        todoService.create(todo);
        redirectAttributes.addFlashAttribute("message", "登録しました");
        return "redirect:/todos";
    }

    @GetMapping("/todos/new")
    public String newTodo(Model model) {
        model.addAttribute("todo", new Todo());
        return "create";
    }

    @PostMapping("/todos/confirm")
    public String confirmTodo(@Valid @ModelAttribute("todo") Todo todo, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "create";
        }
        return "create-confirm";
    }

    @PostMapping("/todos/new")
    public String editNewTodo(@ModelAttribute("todo") Todo todo) {
        return "create";
    }

    @GetMapping("/todos/{id}/edit")
    public String editTodo(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        Todo todo = todoService.findById(id);
        if (todo == null) {
            redirectAttributes.addFlashAttribute("message", "見つかりませんでした");
            return "redirect:/todos";
        }
        model.addAttribute("id", id);
        model.addAttribute("todo", todo);
        return "edit";
    }

    @PostMapping("/todos/{id}/confirm")
    public String confirmEditTodo(@PathVariable("id") Long id, @Valid @ModelAttribute("todo") Todo todo,
            BindingResult bindingResult, Model model) {
        model.addAttribute("id", id);
        if (bindingResult.hasErrors()) {
            return "edit";
        }
        return "edit-confirm";
    }

    @PostMapping("/todos/{id}/edit")
    public String rewriteTodo(@PathVariable("id") Long id, @ModelAttribute("todo") Todo todo, Model model) {
        model.addAttribute("id", id);
        return "edit";
    }

    @PostMapping("/todos/{id}")
    public String updateTodo(@PathVariable("id") Long id, @ModelAttribute("todo") Todo todo,
            RedirectAttributes redirectAttributes) {
        todo.setId(id);
        int updatedRows = todoService.update(todo);
        String message = updatedRows == 0 ? "見つかりませんでした" : "保存しました";
        redirectAttributes.addFlashAttribute("message", message);
        return "redirect:/todos";
    }

    @GetMapping("/todos/{id}/delete")
    public String confirmDeleteTodo(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        Todo todo = todoService.findById(id);
        if (todo == null) {
            redirectAttributes.addFlashAttribute("message", "見つかりませんでした");
            return "redirect:/todos";
        }
        model.addAttribute("todo", todo);
        return "delete";
    }

    @PostMapping("/todos/{id}/delete")
    public String deleteTodo(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        int deletedRows = todoService.delete(id);
        String message = deletedRows == 0 ? "見つかりませんでした" : "削除しました";
        redirectAttributes.addFlashAttribute("message", message);
        return "redirect:/todos";
    }

    @PostMapping("/todos/{id}/restore")
    public String restoreTodo(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        int restoredRows = todoService.restore(id);
        redirectAttributes.addFlashAttribute("message", restoredRows == 0 ? "見つかりませんでした" : "一覧に戻しました");
        redirectAttributes.addAttribute("trash", 1);
        return "redirect:/todos";
    }

    @PostMapping("/todos/{id}/pin")
    public String pinTodo(@PathVariable("id") Long id,
            @RequestParam(name = "pinned") boolean pinned,
            @RequestParam(name = "keyword", defaultValue = "") String keyword,
            @RequestParam(name = "category", defaultValue = "") String category,
            @RequestParam(name = "order", defaultValue = "asc") String order,
            @RequestParam(name = "showCompleted", defaultValue = "false") boolean showCompleted,
            RedirectAttributes redirectAttributes) {
        String message = pinned ? "印を付けました" : "印を外しました";
        if (todoService.setPinned(id, pinned) == 0) {
            message = "見つかりませんでした";
        }
        redirectAttributes.addFlashAttribute("message", message);
        redirectAttributes.addAttribute("keyword", keyword)
                .addAttribute("category", category)
                .addAttribute("order", order)
                .addAttribute("showCompleted", showCompleted);
        return "redirect:/todos";
    }
}
