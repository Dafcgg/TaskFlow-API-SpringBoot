package com.taskflow.api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "taskflow")
public record TaskFlowProperties(@DefaultValue("Desconocido") String environment) {
}
