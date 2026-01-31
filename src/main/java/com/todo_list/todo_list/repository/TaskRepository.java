package com.todo_list.todo_list.repository;

import com.todo_list.todo_list.model.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Integer> {
    //find tasks by user
    Page<Task> findByUserId(long userid ,Pageable pageable);
    List<Task> findByUserId(long userid);

    //find by user id
    Optional<Task> findById(Long id);
    boolean existsById(Long id);

    //find tasks by status and user
    Page<Task> findByUserIdAndStatus(long userid,Task.Status status, Pageable pageable);

    //find tasks by user and Category
    Page<Task> findByUserIdAndCategory(long userid,Task.Category category, Pageable pageable);
    //find Task by user and priority
    Page<Task> findByUserIdAndPriority(long userid,Task.Priority priority, Pageable pageable);

    //search Task by title or description
    @Query("select t from Task t where t.user.id = :userId AND" +
            "(lower(t.title) like lower(concat('%' , :keyword ,'%'))OR "+
            "lower(t.description) like lower(concat('%' , :keyword ,'%') ) )")
    Page<Task> searchByKeyword(@Param("userId") long userid,
                                         @Param("keyword") String keyword,
                                             Pageable pageable);
    //find completed Tasks
    Page<Task> findByUserIdAndCompletedTrue(long userid, Pageable pageable);
    Page<Task> findByUserIdAndCompletedFalse(long userid, Pageable pageable);

    //find overdue Tasks
    @Query("select t from Task t where t.user.id = :userId And t.dueDate < :now And t.completed = false")
    List<Task> findOverdueTasks(@Param("userId") long userid , @Param("now") LocalDateTime now );

    // Count tasks by status for a user
    @Query("SELECT COUNT(t) FROM Task t WHERE t.user.id = :userId AND t.status = :status")
    long countByUserIdAndStatus(@Param("userId") Long userId, @Param("status") Task.Status status);
}
