package com.taskflow.api.config;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.dataformat.yaml.YAMLGenerator;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.core.util.Json;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springdoc.core.properties.SpringDocConfigProperties;
import org.springdoc.core.providers.ObjectMapperProvider;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(TaskFlowProperties.class)
@OpenAPIDefinition(security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class AppConfig implements WebMvcConfigurer {

    @Bean
    public OpenAPI taskFlowOpenApi() {
        return new OpenAPI()
                .openapi("3.0.3")
                .info(new Info()
                        .title("TaskFlow API")
                        .version("1.0.0")
                        .description("API REST para gestionar tareas y categorías y consultar estadísticas y el estado del servicio."));
    }

    @Bean
    public ObjectMapperProvider springdocObjectMapperProvider(SpringDocConfigProperties properties) {
        ObjectMapperProvider provider = new ObjectMapperProvider(properties);
        YAMLFactory factory = (YAMLFactory) provider.yamlMapper().getFactory();
        factory.disable(YAMLGenerator.Feature.MINIMIZE_QUOTES);
        return provider;
    }

    @Bean
    public OpenApiCustomizer categoryAliasExamples() {
        return openApi -> {
            if (openApi.getPaths() == null) {
                return;
            }
            for (String path : List.of("/api/v1/category", "/api/v1/category/{id}")) {
                var alias = openApi.getPaths().get(path);
                if (alias != null) {
                    for (var operation : alias.readOperations()) {
                        operation.getResponses().replaceAll((code, response) -> categoryAliasResponse(response));
                    }
                }
            }
        };
    }

    private ApiResponse categoryAliasResponse(ApiResponse response) {
        var mapper = Json.mapper();
        var copy = mapper.convertValue(response, ApiResponse.class);
        if (copy.getContent() != null) {
            var content = copy.getContent().get(APPLICATION_JSON_VALUE);
            if (content != null && mapper.valueToTree(content.getExample()) instanceof ObjectNode example
                    && example.hasNonNull("path")) {
                example.put("path", example.path("path").asText()
                        .replace("/api/v1/categories", "/api/v1/category"));
                content.setExample(example);
            }
        }
        if (copy.getHeaders() != null && copy.getHeaders().get(HttpHeaders.LOCATION) != null) {
            var location = copy.getHeaders().get(HttpHeaders.LOCATION);
            if (location.getExample() instanceof String example) {
                location.setExample(example.replace("/api/v1/categories", "/api/v1/category"));
            }
        }
        return copy;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        for (String path : new String[] {"/api/**", "/v3/api-docs/**", "/v3/api-docs.yaml"}) {
            registry.addMapping(path)
                    .allowedOriginPatterns("http://localhost:[*]", "https://app.swaggerhub.com")
                    .allowedMethods("GET", "HEAD", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                    .allowedHeaders("*")
                    .exposedHeaders(HttpHeaders.LOCATION)
                    .allowCredentials(true);
        }
    }
}
