package com.suleman.backend.controller;

import com.suleman.backend.model.Todo;
import com.suleman.backend.security.JwtUtils;
import com.suleman.backend.service.TodoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/todos")
public class TodoController {
    @Autowired
    TodoService todoService;

    private String getAuthenticatedUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return userDetails.getUsername();
    }

    @GetMapping
    public List<Todo> getAllTodos() {
        return todoService.getAllTodos(getAuthenticatedUsername());
    }

    @PostMapping
    public Todo createTodo(@RequestBody Todo todo) {
        return todoService.createTodo(todo, getAuthenticatedUsername());
    }

    @PutMapping("/{id}")
    public Todo updateTodo(@PathVariable Long id, @RequestBody Todo todo) {
        return todoService.updateTodo(id, todo, getAuthenticatedUsername());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTodo(@PathVariable Long id) {
        todoService.deleteTodo(id, getAuthenticatedUsername());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/share")
    public Todo shareTodo(@PathVariable Long id, @RequestParam String username) {
        return todoService.shareTodo(id, username, getAuthenticatedUsername());
    }
}
