package com.todo_list.todo_list.config;

import com.todo_list.todo_list.model.Task;
import com.todo_list.todo_list.model.User;
import com.todo_list.todo_list.repository.TaskRepository;
import com.todo_list.todo_list.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public void run(String... args) throws Exception {
    try {
        taskRepository.deleteAll();
        userRepository.deleteAll();

        User owner = createUser("haidar", "issa", "haidarissa21@gmail.com", User.Role.OWNER);
        User user1 = createUser("ali", "issa", "aliissa@gmail.com", User.Role.USER);
        User user2 = createUser("ahmad", "ali", "ahmad@gmail.com", User.Role.USER);

        List<User> users = Arrays.asList(owner, user1, user2);
        userRepository.saveAll(users);

        log.info("users saved {}", users.size());

        createSampleTasks(owner , "System Owner") ;
        createSampleTasks(user1 , "System User") ;
        createSampleTasks(user2 , "System User") ;

        log.info("The first Data is created successfully");

    }catch (Exception e ){
        log.error("Error in create the first Data : {}" ,e.getMessage());
        throw new RuntimeException();
    }

}
    User createUser(String firstName, String lastName, String email, User.Role role) {
        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode("123123"));
        user.setRole(role);
        user.setEnabled(true);
        return user;
    }

    private void createSampleTasks(User user, String userType) {
        List<Task> tasks = Arrays.asList(
                createTask(" ELKOOD is Done", "Create a task management by Using Spring Boot",
                        Task.Priority.HIGH, Task.Category.WORK,
                        LocalDateTime.now().plusDays(7), user),

                createTask("Meet Between Group Job", "Project Requirements and Progress Discussion",
                        Task.Priority.MEDIUM, Task.Category.WORK,
                        LocalDateTime.now().plusDays(2), user),

                createTask("Weakly Shopping", "Buy the House Required ",
                        Task.Priority.LOW, Task.Category.SHOPPING,
                        LocalDateTime.now().plusDays(1), user),

                createTask("Play Sport", "Go to the GYM",
                        Task.Priority.MEDIUM, Task.Category.HEALTH,
                        LocalDateTime.now().plusDays(1), user),

                createTask("Read a Book ", "Finish Read a Book is Spring Boot",
                        Task.Priority.LOW, Task.Category.EDUCATION,
                        LocalDateTime.now().plusDays(14), user)
        );

        taskRepository.saveAll(tasks);
        log.info("User Task {} was created: {}", tasks.size(), userType);
    }

    private Task createTask(String title, String description, Task.Priority priority,
                            Task.Category category, LocalDateTime dueDate, User user) {
        Task task = new Task();
        task.setTitle(title);
        task.setDescription(description);
        task.setPriority(priority);
        task.setCategory(category);
        task.setDueDate(dueDate);
        task.setUser(user);
        return task;
    }
}


