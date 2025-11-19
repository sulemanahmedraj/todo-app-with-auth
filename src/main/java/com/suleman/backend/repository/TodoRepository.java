package com.suleman.backend.repository;

import com.suleman.backend.model.Todo;
import com.suleman.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {
    List<Todo> findByUser(User user);
    List<Todo> findBySharedWithContaining(User user);
}
