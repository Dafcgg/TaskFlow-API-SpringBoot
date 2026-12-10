package com.taskflow.api.service;

import com.taskflow.api.dto.TaskRequestDTO;
import com.taskflow.api.dto.TaskResponseDTO;
import com.taskflow.api.exception.InvalidRequestException;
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
    public List<TaskResponseDTO> getAllTasks(Boolean completed, String title) {
        String search = title == null ? "" : title.strip();
        List<Task> tasks;

        if (completed != null && !search.isEmpty()) {
            tasks = taskRepository.findByCompletedAndTitleContainingIgnoreCase(completed, search);
        } else if (completed != null) {
            tasks = taskRepository.findByCompleted(completed);
        } else if (!search.isEmpty()) {
            tasks = taskRepository.findByTitleContainingIgnoreCase(search);
        } else {
            tasks = taskRepository.findAll();
        }

        return tasks.stream().map(TaskResponseDTO::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public TaskResponseDTO getTaskById(Long id) {
        return TaskResponseDTO.fromEntity(findTask(id));
    }

    @Transactional
    public TaskResponseDTO createTask(TaskRequestDTO requestDTO) {
        Task task = new Task(requestDTO.title(), requestDTO.description());
        return TaskResponseDTO.fromEntity(taskRepository.save(task));
    }

    @Transactional
    public TaskResponseDTO updateTask(Long id, TaskRequestDTO requestDTO) {
        Task task = findTask(id);
        if (requestDTO == null) {
            throw new InvalidRequestException("El cuerpo de la solicitud es obligatorio");
        }
        task.setTitle(requestDTO.title());
        task.setDescription(requestDTO.description());
        return TaskResponseDTO.fromEntity(task);
    }

    @Transactional
    public TaskResponseDTO markAsCompleted(Long id) {
        Task task = findTask(id);
        task.setCompleted(true);
        return TaskResponseDTO.fromEntity(task);
    }

    @Transactional
    public void deleteTask(Long id) {
        taskRepository.delete(findTask(id));
    }

    private Task findTask(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe una tarea con el ID indicado"));
    }
}
