package com.taskflow.api.service;

import com.taskflow.api.dto.TaskRequestDTO;
import com.taskflow.api.dto.TaskResponseDTO;
import com.taskflow.api.model.Task;
import com.taskflow.api.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Transactional(readOnly = true)
    public List<TaskResponseDTO> getAllTasks(Boolean completed, String search) {
        List<Task> tasks;
        if (completed != null) {
            tasks = taskRepository.findByCompleted(completed);
        } else if (search != null && !search.isBlank()) {
            tasks = taskRepository.findByTitleContainingIgnoreCase(search.trim());
        } else {
            tasks = taskRepository.findAll();
        }
        return tasks.stream().map(this::toResponseDTO).toList();
    }

    @Transactional(readOnly = true)
    public Optional<TaskResponseDTO> getTaskById(Long id) {
        return taskRepository.findById(id).map(this::toResponseDTO);
    }

    @Transactional
    public TaskResponseDTO createTask(TaskRequestDTO request) {
        Task task = new Task(request.title(), request.description(), false);
        return toResponseDTO(taskRepository.save(task));
    }

    @Transactional
    public Optional<TaskResponseDTO> updateTask(Long id, TaskRequestDTO request) {
        return taskRepository.findById(id).map(task -> {
            task.setTitle(request.title());
            task.setDescription(request.description());
            return toResponseDTO(taskRepository.save(task));
        });
    }

    @Transactional
    public Optional<TaskResponseDTO> markAsCompleted(Long id) {
        return taskRepository.findById(id).map(task -> {
            task.setCompleted(true);
            return toResponseDTO(taskRepository.save(task));
        });
    }

    @Transactional
    public boolean deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            return false;
        }
        taskRepository.deleteById(id);
        return true;
    }

    private TaskResponseDTO toResponseDTO(Task task) {
        return new TaskResponseDTO(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.isCompleted(),
                task.getCreatedAt()
        );
    }
}
