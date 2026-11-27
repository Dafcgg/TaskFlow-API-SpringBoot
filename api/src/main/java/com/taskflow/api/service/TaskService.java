package com.taskflow.api.service;

import com.taskflow.api.model.Task;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TaskService {

    private final List<Task> tasks = List.of(
            new Task(1L, "Configurar entorno Spring Boot", "Revisar dependencias iniciales de TaskFlow", false, LocalDateTime.now()),
            new Task(2L, "Implementar métricas básicas", "Exponer GET /api/v1/stats con Spring Beans", false, LocalDateTime.now())
    );

    public List<Task> getAllTasks() {
        return tasks;
    }
}
