package com.todo;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springdoc.core.properties.SpringDocConfigProperties;
import org.springdoc.core.service.GenericResponseService;
import org.springdoc.core.service.OpenAPIService;
import org.springdoc.webmvc.api.OpenApiWebMvcResource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK,
    properties = {
        "DB_PASSWORD=test",
        "REDIS_PASSWORD=test",
        "RABBITMQ_PASSWORD=test",
        "OSS_ACCESS_KEY=test",
        "OSS_SECRET_KEY=test"
    })
@ActiveProfiles("generate-api")
public class OpenApiGenerator {

    @Autowired
    private WebApplicationContext ctx;

    @MockitoBean
    private ConnectionFactory connectionFactory;

    @MockitoBean
    private RabbitTemplate rabbitTemplate;

    @Test
    void generateOpenApiSpec() throws Exception {
        MockMvc mvc = MockMvcBuilders.webAppContextSetup(ctx).build();
        String json = mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .get("/v3/api-docs"))
                .andReturn().getResponse().getContentAsString();

        Path out = Paths.get("../todo-vue/src/api/openapi.json");
        Files.createDirectories(out.getParent());
        Files.writeString(out, json);

        System.out.println("OpenAPI spec written to: " + out.toAbsolutePath());
        System.out.println("json length: " + json.length());

        if (json.contains("\"code\":500")) {
            System.out.println("ERROR response: " + json.substring(0, Math.min(500, json.length())));
        }
    }
}
