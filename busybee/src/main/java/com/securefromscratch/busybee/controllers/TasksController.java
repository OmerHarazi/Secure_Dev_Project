package com.securefromscratch.busybee.controllers;

import com.securefromscratch.busybee.safety.Name;
import com.securefromscratch.busybee.storage.Task;
import com.securefromscratch.busybee.storage.TasksStorage;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.Transformer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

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
    public Collection<TaskOut> getTasks() {
        List<Task> allTasks = m_tasks.getAll();
        Transformer<Task, TaskOut> transformer = t-> TaskOut.fromTask((Task)t);
        return CollectionUtils.collect(allTasks, transformer);
    }

    public record MarkTaskDoneRequest(UUID taskid) {}
    public record MarkAsDoneResponse(boolean success) {}

    // Request: { "taskid": "<uuid>" }
    // Expected Response: { "success": true/false }
    @PostMapping("/done")
    public ResponseEntity<MarkAsDoneResponse> markTaskDone(@RequestBody MarkTaskDoneRequest request) {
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

    public record CreateTaskRequest(String name, String desc, LocalDate dueDate, LocalTime dueTime, List<String> responsibilityOf) {}
    public record CreateTaskResponse(UUID taskid) {}

    @PostMapping("/create")
    public ResponseEntity<CreateTaskResponse> createTask(@RequestBody CreateTaskRequest request) {
        UUID taskId;
        try {
            taskId = m_tasks.add(request.name(), request.desc(), request.dueDate(), request.dueTime(), request.responsibilityOf());
            return ResponseEntity.ok().body(new CreateTaskResponse(taskId));
        } catch (IOException e) {
            e.printStackTrace();
            LOGGER.error("Failed to create task: ", request, e);  //We log the request object here, but it only contains non-sensitive information
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new CreateTaskResponse(null));
        }
    }
}
