package com.suleman.backend.service;

import com.suleman.backend.model.Todo;
import com.suleman.backend.model.User;
import com.suleman.backend.repository.TodoRepository;
import com.suleman.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class TodoService {
    @Autowired
    TodoRepository todoRepository;

    @Autowired
    UserRepository userRepository;

    public List<Todo> getAllTodos(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        List<Todo> ownedTodos = todoRepository.findByUser(user);
        List<Todo> sharedTodos = todoRepository.findBySharedWithContaining(user);
        
        List<Todo> allTodos = new ArrayList<>(ownedTodos);
        allTodos.addAll(sharedTodos);
        return allTodos;
    }

    public Todo createTodo(Todo todo, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        todo.setUser(user);
        return todoRepository.save(todo);
    }

    public Todo updateTodo(Long id, Todo todoDetails, String username) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Todo not found"));
        
        // Check if user is owner or has shared access
        if (!todo.getUser().getUsername().equals(username) && 
            todo.getSharedWith().stream().noneMatch(u -> u.getUsername().equals(username))) {
            throw new RuntimeException("Not authorized to update this todo");
        }

        todo.setTitle(todoDetails.getTitle());
        todo.setDescription(todoDetails.getDescription());
        todo.setCompleted(todoDetails.isCompleted());
        return todoRepository.save(todo);
    }

    public void deleteTodo(Long id, String username) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Todo not found"));
        
        if (!todo.getUser().getUsername().equals(username)) {
            throw new RuntimeException("Not authorized to delete this todo");
        }
        
        todoRepository.delete(todo);
    }

    @Transactional
    public Todo shareTodo(Long id, String usernameToShareWith, String ownerUsername) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Todo not found"));

        if (!todo.getUser().getUsername().equals(ownerUsername)) {
            throw new RuntimeException("Not authorized to share this todo");
        }

        User userToShareWith = userRepository.findByUsername(usernameToShareWith)
                .orElseThrow(() -> new RuntimeException("User to share with not found"));

        todo.getSharedWith().add(userToShareWith);
        return todoRepository.save(todo);
    }
}
