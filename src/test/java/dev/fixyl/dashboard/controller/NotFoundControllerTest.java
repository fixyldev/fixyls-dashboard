package dev.fixyl.dashboard.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = TemplateController.class)
@Import(NotFoundController.class)
class NotFoundControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void givenMissingPath_whenRequested_thenReturnsEmptyNotFoundResponse() throws Exception {
        mockMvc.perform(get("/missing"))
            .andExpect(status().isNotFound())
            .andExpect(content().string(""));
    }

    @Test
    void givenDebugProfileIsInactive_whenControllerIsCreated_thenControllerIsActive() {
        new ApplicationContextRunner()
            .withUserConfiguration(NotFoundController.class)
            .run(context -> assertThat(context).hasSingleBean(NotFoundController.class));
    }

    @Test
    void givenDebugProfileIsActive_whenControllerIsCreated_thenControllerIsInactive() {
        new ApplicationContextRunner()
            .withInitializer(context -> context.getEnvironment().setActiveProfiles("debug"))
            .withUserConfiguration(NotFoundController.class)
            .run(context -> assertThat(context).doesNotHaveBean(NotFoundController.class));
    }

}
