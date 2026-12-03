package com.taskflow.api.service;

import com.taskflow.api.dto.TaskRequestDTO;
import com.taskflow.api.dto.TaskResponseDTO;
import com.taskflow.api.exception.ResourceNotFoundException;
import com.taskflow.api.model.Task;
import com.taskflow.api.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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
    public TaskResponseDTO getTaskById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la tarea con id: " + id));
        return toResponseDTO(task);
    }

    @Transactional
    public TaskResponseDTO createTask(TaskRequestDTO request) {
        Task task = new Task(request.title().trim(), request.description(), false);
        return toResponseDTO(taskRepository.save(task));
    }

    @Transactional
    public TaskResponseDTO updateTask(Long id, TaskRequestDTO request) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la tarea con id: " + id));
        task.setTitle(request.title().trim());
        task.setDescription(request.description());
        return toResponseDTO(taskRepository.save(task));
    }

    @Transactional
    public TaskResponseDTO markAsCompleted(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la tarea con id: " + id));
        task.setCompleted(true);
        return toResponseDTO(taskRepository.save(task));
    }

    @Transactional
    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new ResourceNotFoundException("No se encontró la tarea con id: " + id);
        }
        taskRepository.deleteById(id);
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
