package io.github.hchauhandev.evolution.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.validation.constraints.Min;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Every error leaves the API in one format, whichever controller it came from. Who may call is tested elsewhere. */
@WebMvcTest(ApiExceptionHandlerTests.SampleController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(ApiExceptionHandlerTests.SampleController.class)
class ApiExceptionHandlerTests {

    private final MockMvc mockMvc;

    @Autowired
    ApiExceptionHandlerTests(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    @Test
    void valueThatBreaksARuleIsNamedInTheReply() throws Exception {
        mockMvc.perform(get("/sample").param("amount", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.length()").value(1))
                .andExpect(jsonPath("$.errors[0].field").value("amount"))
                .andExpect(jsonPath("$.errors[0].message").value("must be greater than or equal to 1"));
    }

    @Test
    void missingValueIsNamedInTheReply() throws Exception {
        mockMvc.perform(get("/sample"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(containsString("amount")));
    }

    @Test
    void valueOfTheWrongTypeIsNamedInTheReply() throws Exception {
        mockMvc.perform(get("/sample").param("amount", "many"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(containsString("amount")));
    }

    @Test
    void wrongMethodUsesTheSameFormat() throws Exception {
        mockMvc.perform(post("/sample"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void unknownAddressUsesTheSameFormat() throws Exception {
        mockMvc.perform(get("/no-such-address"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void unexpectedFailureShowsNoInternalDetail() throws Exception {
        mockMvc.perform(get("/sample/broken"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(content().string(not(containsString("secret"))))
                .andExpect(content().string(not(containsString("IllegalStateException"))));
    }

    @RestController
    static class SampleController {

        @GetMapping("/sample")
        int sample(@RequestParam @Min(1) int amount) {
            return amount;
        }

        @GetMapping("/sample/broken")
        int broken() {
            throw new IllegalStateException("secret detail");
        }
    }
}
