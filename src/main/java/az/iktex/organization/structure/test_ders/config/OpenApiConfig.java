package az.iktex.organization.structure.test_ders.config;

import az.iktex.organization.structure.test_ders.enums.ErrorCode;
import az.iktex.organization.structure.test_ders.response.ErrorResponse;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI schoolApiOpenApi() {
        return new OpenAPI().info(new Info()
                .title("School API")
                .version("1.0.0")
                .description("Student, Course, Department, Employee, Author, Book, User/Passport API.\n\n"
                        + "### Xəta kodları\n\n" + errorCodeTable()));
    }

    @Bean
    public OpenApiCustomizer globalHeadersAndErrorsCustomizer() {
        return openApi -> {
            if (openApi.getComponents() == null) {
                openApi.setComponents(new Components());
            }
            // ErrorResponse heç bir controller-in return tipi deyil, əl ilə əlavə edirik
            ModelConverters.getInstance().read(ErrorResponse.class)
                    .forEach(openApi.getComponents()::addSchemas);

            if (openApi.getPaths() == null) {
                return;
            }
            openApi.getPaths().values().forEach(pathItem ->
                    pathItem.readOperations().forEach(operation -> {
                        addHeader(operation, "Accept-Language", "Cavab dili",
                                new StringSchema()._enum(List.of("az", "eng", "rus"))._default("az"));
                        addHeader(operation, "X-Trace-Id",
                                "İstəyə bağlı. 8-64 simvol: hərf, rəqəm, tire", new StringSchema());

                        addError(operation, "400", "Yanlış sorğu / validasiya xətası");
                        addError(operation, "404", "Tapılmadı");
                        addError(operation, "409", "Konflikt (artıq mövcuddur və s.)");
                        addError(operation, "500", "Daxili server xətası");
                    }));
        };
    }

    private void addHeader(Operation operation, String name, String description, Schema<?> schema) {
        boolean exists = operation.getParameters() != null && operation.getParameters().stream()
                .anyMatch(p -> name.equalsIgnoreCase(p.getName()) && "header".equals(p.getIn()));
        if (!exists) {
            operation.addParametersItem(new Parameter()
                    .in("header").name(name).description(description).required(false).schema(schema));
        }
    }

    private void addError(Operation operation, String code, String description) {
        operation.getResponses().computeIfAbsent(code, c -> new ApiResponse()
                .description(description)
                .content(new Content().addMediaType("application/json",
                        new MediaType().schema(new Schema<>().$ref("#/components/schemas/ErrorResponse")))));
    }

    // Bonus: ErrorCode.values()-dan avtomatik cədvəl
    private String errorCodeTable() {
        String rows = Arrays.stream(ErrorCode.values())
                .map(e -> "| " + e.getCode() + " | " + e.getStatus().value() + " | " + e.getMessageKey() + " |")
                .collect(Collectors.joining("\n"));
        return "| Kod | HTTP | Bundle açarı |\n|---|---|---|\n" + rows;
    }
}