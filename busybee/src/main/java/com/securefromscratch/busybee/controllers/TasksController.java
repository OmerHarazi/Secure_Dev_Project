package com.securefromscratch.busybee.controllers;

import com.securefromscratch.busybee.auth.TaskAuth;
import com.securefromscratch.busybee.safety.Name;
import com.securefromscratch.busybee.storage.Task;
import com.securefromscratch.busybee.safety.TaskDescription;
import com.securefromscratch.busybee.safety.TaskName;
import com.securefromscratch.busybee.storage.TasksStorage;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.Transformer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;
import java.security.Principal;

@RestController
@CrossOrigin(origins = "null")
public class TasksController {
    private static final Logger LOGGER = LoggerFactory.getLogger(TasksController.class);

    @Autowired
    private TasksStorage m_tasks;

    // Request: No arguments
    // Expected Response: [
    //    {
    //       "taskid": "<UUID>",
    //       "name": "<name>",
    //       "desc": "<desc>",
    //       "dueDate": "<date>",  // this is optional
    //       "dueTime": "<time>",  // this is optional
    //       "createdBy": "<name of user>",
    //       "responsibilityOf": [ "<user1">, "<user2>", ...],
    //       "creationDatetime": "<date+time>",
    //       "done": false/true,
    //       "comments": [ { comment1 }, { comment2 }, ... ] (see TaskCommentOut for fields)
    //    }, ...
    // ]
    @GetMapping("/tasks")
    public Collection<TaskOut> getTasks(Principal principal) {
        String username = principal == null ? null : principal.getName();
        List<Task> allTasks = m_tasks.getForUser(username);
            return m_tasks.getAll().stream()
            .map(TaskOut::fromTask)
            .filter(t -> TaskAuth.UserAllowedToViewTask(t, username))
            .toList();
    }

    public record MarkTaskDoneRequest(UUID taskid) {}
    public record MarkAsDoneResponse(boolean success) {}

    // Request: { "taskid": "<uuid>" }
    // Expected Response: { "success": true/false }
    @PostMapping("/done")
    public ResponseEntity<MarkAsDoneResponse> markTaskDone(@RequestBody MarkTaskDoneRequest request) {
        // Validate the request to ensure that the task ID is not null. If it is null, return a bad request response.
        if (request == null || request.taskid() == null) {
            LOGGER.error("Failed to mark task as done: ", request, new IllegalArgumentException("Task ID cannot be null"));
            return ResponseEntity.badRequest().body(new MarkAsDoneResponse(false));
        }
        // Attempt to mark the task as done using the provided task ID. If successful, return a success response.
        // If an error occurs, log the error and return an internal server error response.
        try {
            m_tasks.markDone(request.taskid());
            return ResponseEntity.ok().body(new MarkAsDoneResponse(true));
        } catch (IOException e) {
            e.printStackTrace();
            LOGGER.error("Failed to mark task as done: ", request, e);  //We log the request object here, but it only contains a UUID, so it's not sensitive
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new MarkAsDoneResponse(false));
        }
    }

    // Request: {
    //     "name": "<task name>",
    //     "desc": "<description>",
    //     "dueDate": "<date>", // or null
    //     "dueTime": "<time>", // or null
    //     "responsibilityOf": [ "<name1>", "<name2>", ... ]
    // }
    // Expected Response: { "taskid": "<uuid>" }

    private static final int MAX_RESPONSIBLE_USERS = 20;

    public record CreateTaskRequest(
            TaskName name,
            TaskDescription desc,
            LocalDate dueDate,
            LocalTime dueTime,
            List<Name> responsibilityOf
    ) {}

    public record CreateTaskResponse(UUID taskid) {}
    
    //  SecurityContextHolder secHolder //Test code. not needed in production.
    //  This code retrieves the authorities of the currently authenticated user from the security context and prints them to the console.
    //  This can be useful for debugging purposes to verify that the user has the expected roles and permissions.
    // 
    //  Collection<? extends GrantedAuthority> authorities = SecurityContextHolder.getContext().getAuthentication().getAuthorities();
    //  for (GrantedAuthority authority : authorities) {
    //     System.out.println("Authority: " + authority.getAuthority());
    //  }

    @PostMapping("/create")
    public ResponseEntity<CreateTaskResponse> createTask(@RequestBody CreateTaskRequest request, @AuthenticationPrincipal UserDetails user) throws IOException {
        // Check if the user has the necessary roles to create a task. If not, return a forbidden response.
        if(!TaskAuth.ContainsRole(user.getAuthorities(), new String[]{"ADMIN", "CREATOR"})) {
            LOGGER.error("Failed to create task: ", request, new IOException("Forbidden: User does not have permission to create tasks"));
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new CreateTaskResponse(null));
        }
        // Get the authorities of the currently authenticated user from the security context. This is used to determine if the user has the necessary permissions to create a task.
        
        // The following checks ensure that the request is valid and that all required fields are present and correctly formatted.
        //  If any of these checks fail, a bad request response is returned.
        if (request == null
                || request.name() == null
                || request.desc() == null
                || request.responsibilityOf() == null
                || request.responsibilityOf().isEmpty()
                || request.responsibilityOf().size() > MAX_RESPONSIBLE_USERS
                || request.responsibilityOf().stream().anyMatch(Objects::isNull)) { //Any matching nulls in the list of responsible users will cause a bad request response
            return ResponseEntity.badRequest().body(new CreateTaskResponse(null));
        }

        // The following check ensures that if a due time is provided, a due date must also be provided.
        if (request.dueDate() == null && request.dueTime() != null) {
            LOGGER.error("Failed to create task: ", request, new IOException("Bad Request: Due time provided without due date"));
            return ResponseEntity.badRequest().body(new CreateTaskResponse(null));
        } 

        // Extract the values from the request object, converting them to the appropriate types.
        // Now It is safe to use the values from the request object, as they have been validated and are guaranteed to be non-null and correctly formatted.
        String name = request.name().get();
        String desc = request.desc().get();
        String[] responsibilityOf = request.responsibilityOf().stream()
                .map(Name::get)
                .toArray(String[]::new); // Convert the list of responsible users to an array of strings

        // Attempt to create the task using the extracted values. If successful, return the task ID in the response.
        try {
            UUID taskId;
            if (request.dueDate() == null) {
                taskId = m_tasks.add(name, desc, responsibilityOf);
            } else if (request.dueTime() == null) {
                taskId = m_tasks.add(name, desc, request.dueDate(), responsibilityOf);
            } else {
                taskId = m_tasks.add(name, desc, request.dueDate(), request.dueTime(), responsibilityOf);
            }
            return ResponseEntity.ok().body(new CreateTaskResponse(taskId));
        } catch (IOException e) {
            LOGGER.error("Failed to create task", request, e); //We log the request object here, but it only contains non-sensitive data
            // (task name, description, and responsible users), so it's safe to log
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new CreateTaskResponse(null));
        }
    }
}
