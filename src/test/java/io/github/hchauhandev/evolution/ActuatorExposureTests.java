package io.github.hchauhandev.evolution;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Guards which Actuator addresses are open over the web.
 * The hosting platform needs health; the others can reveal settings.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestDatabase.class)
class ActuatorExposureTests {

    private final MockMvc mockMvc;

    @Autowired
    ActuatorExposureTests(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    @Test
    void healthAddressReportsUp() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void environmentAddressIsClosedEvenForSomebodySignedIn() throws Exception {
        mockMvc.perform(get("/actuator/env").with(user("ada"))).andExpect(status().isNotFound());
    }
}
