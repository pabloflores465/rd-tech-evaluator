package com.bytesw.tyu.techevaluator.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TechnologyControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsApplicationInfoFromYaml() throws Exception {
        mockMvc.perform(get("/api/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("R&D Tech Evaluator"))
                .andExpect(jsonPath("$.version").value("1.0.0"));
    }

    @Test
    void listsTheSeedTechnologiesAsDtos() throws Exception {
        mockMvc.perform(get("/api/technologies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(greaterThanOrEqualTo(6)))
                .andExpect(jsonPath("$[0].summary").isString());
    }

    @Test
    void returnsJsonWhenATechnologyDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/technologies/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Technology with id 999 was not found"));
    }

    @Test
    void selectsTheStatusFilterFromQueryParameters() throws Exception {
        mockMvc.perform(get("/api/technologies/filter")
                        .param("strategy", "status")
                        .param("value", "ADOPTED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].status").value("ADOPTED"));
    }

    @Test
    void rejectsAnUnknownFilterWithTheConfiguredMessage() throws Exception {
        mockMvc.perform(get("/api/technologies/filter")
                        .param("strategy", "owner")
                        .param("value", "Platform"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value(
                        "The technology request could not be completed: "
                                + "Unknown filter strategy. Use status, cost, or type"));
    }

    @Test
    void rejectsAMissingFilterValueAsBadRequest() throws Exception {
        mockMvc.perform(get("/api/technologies/filter")
                        .param("strategy", "status"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    void createsAnExternalTechnology() throws Exception {
        String request = """
                {
                  "id": 99,
                  "name": "JUnit",
                  "description": "Testing framework",
                  "type": "FRAMEWORK",
                  "status": "ADOPTED",
                  "evaluationCost": 12.5,
                  "vendor": "JUnit Team",
                  "licenseType": "EPL 2.0"
                }
                """;

        mockMvc.perform(post("/api/technologies/external")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(99))
                .andExpect(jsonPath("$.productionReady").value(true))
                .andExpect(jsonPath("$.summary").value(
                        "[EXTERNAL] JUnit | vendor: JUnit Team | license: EPL 2.0 | ADOPTED"));
    }

    @Test
    void reportsValidationErrorsAsJson() throws Exception {
        String request = """
                {
                  "id": 100,
                  "name": "",
                  "type": "TOOL",
                  "status": "EVALUATING",
                  "evaluationCost": 1,
                  "teamOwner": "R&D"
                }
                """;

        mockMvc.perform(post("/api/technologies/internal")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("name: name is required"));
    }
}
