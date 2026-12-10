package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Resumen de tareas calculado para el entorno actual de TaskFlow.")
public class TaskStatsResponse {

    @Schema(description = "Cantidad total de tareas registradas.", example = "12", minimum = "0")
    private final int totalTasks;
    @Schema(description = "Cantidad de tareas marcadas como completadas.", example = "5", minimum = "0")
    private final int completedTasks;
    @Schema(description = "Cantidad de tareas pendientes de completar.", example = "7", minimum = "0")
    private final int pendingTasks;
    @Schema(description = "Nombre configurado para el entorno de ejecución.", example = "Desarrollo Local")
    private final String environment;
    @Schema(description = "Fecha y hora local del cálculo en formato ISO 8601, sin desplazamiento UTC.",
            implementation = String.class, example = "2026-11-30T09:30:00.123")
    private final LocalDateTime generatedAt;

    public TaskStatsResponse(int totalTasks, int completedTasks, int pendingTasks, String environment) {
        this.totalTasks = totalTasks;
        this.completedTasks = completedTasks;
        this.pendingTasks = pendingTasks;
        this.environment = environment;
        this.generatedAt = LocalDateTime.now();
    }

    public int getTotalTasks() {
        return totalTasks;
    }

    public int getCompletedTasks() {
        return completedTasks;
    }

    public int getPendingTasks() {
        return pendingTasks;
    }

    public String getEnvironment() {
        return environment;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }
}
