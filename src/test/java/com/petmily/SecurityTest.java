package com.petmily;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:petmily;MODE=MySQL",
    "spring.datasource.password=",
    "JWT_SECRET=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA="
})
@org.springframework.test.context.ActiveProfiles("test")
@AutoConfigureMockMvc
class SecurityTest {
    @Autowired MockMvc mvc;

    @Test
    void publicEndpoints() throws Exception {
        mvc.perform(get("/api/v1/health-checks"))
            .andExpect(content().json("""
                {"isSuccess":true,"code":"COMMON200","message":"성공입니다.","result":{"status":"UP"}}
                """));
        mvc.perform(get("/api/v1/auth-checks").with(jwt()))
            .andExpect(jsonPath("$.code").value("COMMON200"));
        mvc.perform(get("/health")).andExpect(status().isOk())
            .andExpect(jsonPath("$.isSuccess").value(true))
            .andExpect(jsonPath("$.result.status").value("UP"));
        mvc.perform(get("/api/health")).andExpect(jsonPath("$.result.status").value("UP"));
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
            .andExpect(jsonPath("$.components.securitySchemes.bearer.scheme").value("bearer"))
            .andExpect(jsonPath("$.paths['/health'].get").exists());
    }

    @Test
    void missingResource() throws Exception {
        mvc.perform(get("/missing").with(jwt())).andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("COMMON404_1"));
    }

    @Test
    void requiresBearer() throws Exception {
        mvc.perform(get("/api/auth/check").header("X-Member-Id", "42"))
            .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/check")).andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("COMMON401_1"));
        mvc.perform(get("/api/auth/check").header("Authorization", "Bearer bad"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("COMMON401_1"));
        mvc.perform(get("/api/auth/check").with(jwt())).andExpect(status().isOk());
    }
}
