package com.example.servicedemo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI/Swagger Configuration.
 * 
 * Key Configuration Annotations:
 * 
 * @Configuration - Indicates class contains @Bean definitions
 *   - Spring container processes this class and generates bean definitions
 *   - Beans are singleton by default
 * 
 * @Bean - Declares a method produces a bean to be managed by Spring
 *   - Method name becomes bean name (unless overridden)
 *   - Return value is registered as a bean in the application context
 * 
 * Interview Notes:
 * - @Configuration classes are processed at startup
 * - Beans can be injected using @Autowired or constructor injection
 * - This configuration customizes the OpenAPI documentation
 * 
 * Access Points:
 * - Swagger UI: http://localhost:8080/swagger-ui.html
 * - API Docs JSON: http://localhost:8080/v3/api-docs
 * - API Docs YAML: http://localhost:8080/v3/api-docs.yaml
 */
@Configuration
public class OpenApiConfig {

    /**
     * Configures OpenAPI documentation metadata.
     * 
     * This bean customizes the API documentation that appears in Swagger UI.
     * Provides information about the API, contact details, license, etc.
     * 
     * @return OpenAPI configuration object
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Service Demo API")
                        .version("1.0.0")
                        .description("Spring Boot REST API Demo - Study Reference Project\n\n" +
                                "This API demonstrates common Spring Boot patterns including:\n" +
                                "- RESTful endpoints (GET, POST, PUT, DELETE)\n" +
                                "- Request/Response handling\n" +
                                "- Path variables and request parameters\n" +
                                "- OpenAPI/Swagger documentation")
                        .contact(new Contact()
                                .name("API Support")
                                .email("support@example.com")
                                .url("https://example.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Local Development Server"),
                        new Server()
                                .url("https://api.example.com")
                                .description("Production Server (Example)")
                ));
    }

    /*
     * OPENAPI/SWAGGER KEY ANNOTATIONS (Reference):
     * 
     * Class Level:
     * @Tag - Groups endpoints under a category in Swagger UI
     * 
     * Method Level:
     * @Operation - Describes what the endpoint does (summary, description)
     * @ApiResponses - Documents all possible HTTP responses
     * @ApiResponse - Individual response (status code, description, content type)
     * 
     * Parameter Level:
     * @Parameter - Documents parameters (path, query, header)
     * @Schema - Defines data model/structure for request/response
     * 
     * Additional Configuration:
     * - Can customize via application.properties:
     *   springdoc.api-docs.path=/api-docs
     *   springdoc.swagger-ui.path=/swagger-ui.html
     *   springdoc.swagger-ui.operationsSorter=method
     */
}
