package io.github.hchauhandev.evolution.web.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.hchauhandev.evolution.TestDatabase;
import io.github.hchauhandev.evolution.application.PlanService;
import io.github.hchauhandev.evolution.application.SignInService;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/** Who may reach what. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestDatabase.class)
class AccessTests {

    private static final String NEW_PLAN = "{\"title\": \"  Learn the piano \"}";

    private final MockMvc mockMvc;
    private final SignInService signIn;
    private final PlanService plans;

    @Autowired
    AccessTests(MockMvc mockMvc, SignInService signIn, PlanService plans) {
        this.mockMvc = mockMvc;
        this.signIn = signIn;
        this.plans = plans;
    }

    @ParameterizedTest
    @ValueSource(strings = {"/", "/app.js", "/app.css", "/actuator/health", "/actuator/health/liveness"})
    void openAddressesAnswerAnybody(String address) throws Exception {
        mockMvc.perform(get(address)).andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "/api/days-to-go?minutesLeft=540&minutesPerDay=45",
                "/api/me",
                "/api/plans",
                "/actuator",
                "/actuator/env",
                "/error",
                "/no-such-address"
            })
    void everythingElseRefusesSomebodyWhoIsNotSignedIn(String address) throws Exception {
        mockMvc.perform(get(address))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Please sign in first."));
    }

    @Test
    void signInThatDidNotStartHereEndsAtTheLandingPage() throws Exception {
        mockMvc.perform(get("/login/oauth2/code/google").param("code", "any").param("state", "invented"))
                .andExpect(redirectedUrl("/?sign-in=failed"));
    }

    @Test
    void changeWithoutTheTokenOfThisPageIsRefused() throws Exception {
        UUID ada = signIn.personFor("access-csrf");

        mockMvc.perform(post("/api/plans")
                        .with(signedInAs(ada))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NEW_PLAN))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        assertThat(plans.plansOf(ada)).isEmpty();
    }

    /** Every question uses up part of the day, so a stranger must not be able to ask one. */
    @Test
    void somebodyWhoIsNotSignedInCannotAskTheModel() throws Exception {
        mockMvc.perform(post("/api/stage-outlines")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"goal\": \"Learn the piano\"}"))
                .andExpect(status().isUnauthorized());
    }

    /** The page hides what needs AI when it is off, as it is here. */
    @Test
    void pageIsToldWhoIsSignedInAndWhetherAiIsOn() throws Exception {
        mockMvc.perform(get("/api/me").with(signedInAs(signIn.personFor("access-me"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ada@example.com"))
                .andExpect(jsonPath("$.aiEnabled").value(false));
    }

    @Test
    void personAddsAPlanAndReadsItBack() throws Exception {
        UUID ada = signIn.personFor("access-add");

        String address = mockMvc.perform(post("/api/plans")
                        .with(signedInAs(ada))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NEW_PLAN))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn()
                .getResponse()
                .getHeader("Location");

        mockMvc.perform(get(address).with(signedInAs(ada)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Learn the piano"));
    }

    @Test
    void somebodyElsesPlanLooksLikeAMissingOne() throws Exception {
        UUID grace = signIn.personFor("access-grace");
        UUID planOfAda =
                plans.addPlan(signIn.personFor("access-ada"), "Plan of Ada").id();

        String forAdasPlan = replyToMissingPlan(grace, planOfAda);
        String forNoPlan = replyToMissingPlan(grace, UUID.randomUUID());

        assertThat(forAdasPlan.replace(planOfAda.toString(), ""))
                .doesNotContain("Plan of Ada")
                .contains("You have no plan with this id.");
        assertThat(forNoPlan).contains("You have no plan with this id.");
        mockMvc.perform(get("/api/plans").with(signedInAs(grace)))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{\"title\": \"  \"}", "{}"})
    void planWithoutATitleIsRefusedAndTheTitleIsNamed(String body) throws Exception {
        mockMvc.perform(post("/api/plans")
                        .with(signedInAs(signIn.personFor("access-blank")))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("title"));
    }

    private String replyToMissingPlan(UUID person, UUID planId) throws Exception {
        return mockMvc.perform(get("/api/plans/{id}", planId).with(signedInAs(person)))
                .andExpect(status().isNotFound())
                .andReturn()
                .getResponse()
                .getContentAsString();
    }

    private static RequestPostProcessor signedInAs(UUID userId) {
        OidcIdToken token = OidcIdToken.withTokenValue("token")
                .subject("google-id")
                .claim("email", "ada@example.com")
                .build();
        return oidcLogin().oidcUser(new SignedInUser(userId, token));
    }
}
