package az.iktex.organization.structure.test_ders.config;

import az.iktex.organization.structure.test_ders.enums.ErrorCode;
import az.iktex.organization.structure.test_ders.response.ErrorResponse;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.HeaderParameter;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("School API")
                        .version("1.0.0")
                        .description(buildDescription()))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }

    @Bean
    public OpenApiCustomizer globalCustomizer() {
        return openApi -> {
            if (openApi.getComponents() == null) {
                openApi.setComponents(new Components());
            }

            // ErrorResponse heç bir controller-in return tipi olmadığı üçün əl ilə əlavə edirik
            ModelConverters.getInstance().read(ErrorResponse.class)
                    .forEach(openApi.getComponents()::addSchemas);

            Schema<?> errorRef = new Schema<>().$ref("#/components/schemas/ErrorResponse");

            // Bütün endpoint-lərə
            Map<String, String> errorResponses = Map.of(
                    "400", "Yanlış sorğu / validasiya xətası",
                    "404", "Tapılmadı",
                    "409", "Konflikt (artıq mövcuddur / əlaqə pozulur)",
                    "500", "Daxili server xətası"
            );

            // Yalnız qorunan endpoint-lərə
            Map<String, String> securedResponses = Map.of(
                    "401", "Token yoxdur, etibarsızdır, bitib və ya ləğv edilib",
                    "403", "İcazə yoxdur və ya hesab söndürülüb"
            );

            if (openApi.getPaths() == null) {
                return;
            }

            openApi.getPaths().values().forEach(pathItem ->
                    pathItem.readOperations().forEach(operation -> {

                        operation.addParametersItem(new HeaderParameter()
                                .name("Accept-Language")
                                .description("Cavab dili")
                                .required(false)
                                .schema(new StringSchema()._enum(List.of("az", "eng", "rus"))._default("az")));

                        operation.addParametersItem(new HeaderParameter()
                                .name("X-Trace-Id")
                                .description("İstəyə bağlı. Verilməsə server özü yaradır")
                                .required(false)
                                .schema(new StringSchema()));

                        if (operation.getResponses() == null) {
                            operation.setResponses(new ApiResponses());
                        }

                        errorResponses.forEach((code, description) ->
                                addErrorResponse(operation.getResponses(), code, description, errorRef));

                        // @SecurityRequirements() ilə açıq edilən endpoint-də security boş siyahıdır
                        boolean isPublic = operation.getSecurity() != null
                                && operation.getSecurity().isEmpty();
                        if (!isPublic) {
                            securedResponses.forEach((code, description) ->
                                    addErrorResponse(operation.getResponses(), code, description, errorRef));
                        }
                    }));
        };
    }

    private void addErrorResponse(ApiResponses responses, String code,
                                  String description, Schema<?> errorRef) {
        if (responses.get(code) == null) {
            responses.addApiResponse(code, new ApiResponse()
                    .description(description)
                    .content(new Content().addMediaType(
                            "application/json", new MediaType().schema(errorRef))));
        }
    }

    // Bonus: enum-a yeni kod əlavə olunanda cədvəl özü yenilənir
    private String buildDescription() {
        StringBuilder sb = new StringBuilder("Məktəb idarəetmə API-si.\n\n");
        sb.append("### Xəta kodları\n\n");
        sb.append("| Kod | HTTP | Bundle açarı |\n");
        sb.append("|---|---|---|\n");
        for (ErrorCode ec : ErrorCode.values()) {
            sb.append("| ").append(ec.getCode())
                    .append(" | ").append(ec.getStatus().value())
                    .append(" | ").append(ec.getMessageKey())
                    .append(" |\n");
        }
        return sb.toString();
    }
}