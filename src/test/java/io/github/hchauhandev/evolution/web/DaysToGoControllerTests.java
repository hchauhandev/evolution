package io.github.hchauhandev.evolution.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.hchauhandev.evolution.application.DaysToGoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Uses the real service: it is plain arithmetic, so a stand-in would only hide mistakes. */
@WebMvcTest(DaysToGoController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(DaysToGoService.class)
class DaysToGoControllerTests {

    private final MockMvc mockMvc;

    @Autowired
    DaysToGoControllerTests(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    @ParameterizedTest
    @CsvSource({"540, 45, 12", "541, 45, 13", "0, 45, 0"})
    void answersWithTheDaysToGo(String minutesLeft, String minutesPerDay, int expectedDays) throws Exception {
        mockMvc.perform(get("/api/days-to-go").param("minutesLeft", minutesLeft).param("minutesPerDay", minutesPerDay))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.daysToGo").value(expectedDays));
    }

    @ParameterizedTest
    @CsvSource({"-1, 45, minutesLeft", "540, 0, minutesPerDay", "540, -5, minutesPerDay"})
    void refusesValuesOutOfRange(String minutesLeft, String minutesPerDay, String wrongField) throws Exception {
        mockMvc.perform(get("/api/days-to-go").param("minutesLeft", minutesLeft).param("minutesPerDay", minutesPerDay))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors[0].field").value(wrongField));
    }

    @ParameterizedTest
    @ValueSource(strings = {"many", "4.5", "99999999999"})
    void refusesValuesThatAreNotWholeNumbers(String minutesLeft) throws Exception {
        mockMvc.perform(get("/api/days-to-go").param("minutesLeft", minutesLeft).param("minutesPerDay", "45"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void refusesAMissingValue() throws Exception {
        mockMvc.perform(get("/api/days-to-go").param("minutesLeft", "540"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }
}
