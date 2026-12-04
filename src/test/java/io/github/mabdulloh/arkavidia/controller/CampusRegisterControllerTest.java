package io.github.mabdulloh.arkavidia.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.mabdulloh.arkavidia.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class CampusRegisterControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService.clear();
    }

    @Test
    @DisplayName("AC-01: Registers valid .ac.id email with 201 Created")
    void shouldRegisterCampusEmailSuccessfully() throws Exception {
        mockMvc.perform(
                        post("/api/v1/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"email\": \"budi@itb.ac.id\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("budi@itb.ac.id"))
                .andExpect(jsonPath("$.status").value("pending"));
    }

    @Test
    @DisplayName("AC-02: Rejects non-.ac.id email domain with 400 Bad Request")
    void shouldRejectNonCampusDomain() throws Exception {
        mockMvc.perform(
                        post("/api/v1/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"email\": \"budi@gmail.com\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_DOMAIN"));
    }

    @Test
    @DisplayName("AC-03: Rejects duplicate campus email with 409 Conflict")
    void shouldRejectDuplicateCampusEmail() throws Exception {
        String payload = "{\"email\": \"andi@ugm.ac.id\"}";

        mockMvc.perform(post("/api/v1/register").contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/register").contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMAIL_ALREADY_EXISTS"));
    }
}
