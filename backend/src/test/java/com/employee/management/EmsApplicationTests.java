package com.employee.management;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
    "ems.admin.username=testadmin",
    "ems.admin.password=TestAdmin123!"
})
@AutoConfigureMockMvc
class EmsApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void contextLoads() {
    }

    @Test
    void adminLoginSucceedsAndInvalidLoginIsRejected() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"username":"testadmin","password":"TestAdmin123!"}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.accessToken").isNotEmpty())
            .andExpect(jsonPath("$.username").value("testadmin"))
            .andExpect(jsonPath("$.role").value("ROLE_ADMIN"));

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"username":"testadmin","password":"wrong"}
                    """))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void adminCrudAndViewerSelfServiceAreEnforced() throws Exception {
        String adminLogin = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"username":"testadmin","password":"TestAdmin123!"}
                    """))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        JsonNode adminJson = objectMapper.readTree(adminLogin);
        String adminToken = adminJson.path("accessToken").asText();

        String email = "rahul." + UUID.randomUUID() + "@example.com";
        String created = mockMvc.perform(post("/api/admin/employees")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "firstName":"Rahul","lastName":"Sharma","email":"%s",
                      "phone":"9876543210","department":"IT","designation":"Developer",
                      "salary":35000,"joiningDate":"2026-01-01","status":"ACTIVE"
                    }
                    """.formatted(email)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.data.employeeCode").isNotEmpty())
            .andReturn().getResponse().getContentAsString();
        JsonNode createdJson = objectMapper.readTree(created).path("data");
        String username = createdJson.path("username").asText();
        String password = createdJson.path("initialPassword").asText();

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
            .andExpect(status().isOk());

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
            .andExpect(status().isOk())
            .andDo(result -> {
            });

        String viewerLogin = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        String viewerToken = objectMapper.readTree(viewerLogin).path("accessToken").asText();

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/viewer/profile")
                .header("Authorization", "Bearer " + viewerToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value(email));

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/admin/employees")
                .header("Authorization", "Bearer " + viewerToken))
            .andExpect(status().isForbidden());
    }
}
