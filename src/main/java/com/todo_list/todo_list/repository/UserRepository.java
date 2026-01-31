package com.todo_list.todo_list.repository;
import com.todo_list.todo_list.model.User;
import org.hibernate.query.Page;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);

    Optional<User> findById(long id);
    boolean existsById(long id);

    @Query("select u from User u where u.role = 'User'")
    List<User> findAllUser();

    @Query("select count(u) from User u where u.role= :role")
    long countAllUser(@Param("role") User.Role role);

    List<User> findByEnabledTrue();
}