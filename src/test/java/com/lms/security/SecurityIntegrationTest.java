package com.lms.security;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.*;
import com.lms.security.security.JwtService;
import java.time.*;
import java.util.UUID;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityIntegrationTest {
    static final String PASSWORD = "Str0ng!Pass";
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired JwtService jwt;
    String email;

    @BeforeEach
    void register() throws Exception {
        email = UUID.randomUUID() + "@test.com";
        post("/api/auth/register", "{\"name\":\"T\",\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, PASSWORD))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.role").value("STUDENT"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }
    ResultActions post(String url, String body) throws Exception {
        return mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .post(url).contentType(MediaType.APPLICATION_JSON).content(body));
    }
    ResultActions login(String password) throws Exception {
        return post("/api/auth/login", "{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, password));
    }
    JsonNode tokens() throws Exception {
        return json.readTree(login(PASSWORD).andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
    }

    @Test void successfulLogin() throws Exception {
        JsonNode t = tokens();
        assertFalse(t.get("refreshToken").asText().isBlank());
        mvc.perform(get("/api/me").header("Authorization", "Bearer " + t.get("accessToken").asText()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value(email));
    }
    @Test void wrongPassword() throws Exception {
        login("Wrong!Pass1").andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }
    @Test void noToken() throws Exception {
        mvc.perform(get("/api/courses")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }
    @Test void wrongRole() throws Exception {
        String auth = "Bearer " + tokens().get("accessToken").asText();
        mvc.perform(get("/api/admin/users").header("Authorization", auth))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.status").value(403));
        mvc.perform(delete("/api/courses/1").header("Authorization", auth)).andExpect(status().isForbidden());
    }
    @Test void expiredToken() throws Exception {
        String old = jwt.issue(email, Instant.now().minus(Duration.ofHours(1)));
        mvc.perform(get("/api/me").header("Authorization", "Bearer " + old)).andExpect(status().isUnauthorized());
    }
    @Test void locksAfterFiveFailures() throws Exception {
        for (int i = 0; i < 5; i++) login("Wrong!Pass1").andExpect(status().isUnauthorized());
        login(PASSWORD).andExpect(status().isLocked());
    }
    @Test void refreshRotatesAndLogoutRevokes() throws Exception {
        String first = "{\"refreshToken\":\"%s\"}".formatted(tokens().get("refreshToken").asText());
        String body = post("/api/auth/refresh", first).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        post("/api/auth/refresh", first).andExpect(status().isUnauthorized());
        String second = "{\"refreshToken\":\"%s\"}".formatted(json.readTree(body).get("refreshToken").asText());
        post("/api/auth/logout", second).andExpect(status().isNoContent());
        post("/api/auth/refresh", second).andExpect(status().isUnauthorized());
    }
    @Test void rejectsWeakInput() throws Exception {
        post("/api/auth/register", "{\"name\":\"T\",\"email\":\"bad\",\"password\":\"abc\"}")
                .andExpect(status().isBadRequest());
    }
}
