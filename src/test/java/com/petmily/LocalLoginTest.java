package com.petmily;

import com.petmily.global.auth.LoginMember;
import com.petmily.global.exception.BusinessException;
import com.petmily.domain.family.service.FamilyService;
import com.petmily.domain.notification.event.NotificationEvent;
import com.petmily.domain.notification.event.NotificationType;
import com.petmily.domain.family.exception.FamilyErrorCode;
import com.petmily.global.response.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:localtest;MODE=MySQL",
    "spring.datasource.password=",
    "JWT_SECRET=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA="
})
@ActiveProfiles("local")
@AutoConfigureMockMvc
@RecordApplicationEvents
@Import(LocalLoginTest.Probe.class)
class LocalLoginTest {
    @RestController
    static class Probe {
        record ProbeRequest(@NotNull LocalDateTime scheduledAt) {}

        @PostMapping("/test/schedules")
        ApiResponse<LocalDateTime> schedule(@Valid @RequestBody ProbeRequest request) {
            return ApiResponse.onSuccess(request.scheduledAt());
        }

        @GetMapping("/test/family")
        void family() {
            throw new BusinessException(FamilyErrorCode.NOT_A_MEMBER);
        }

        @GetMapping("/test/member")
        Long member(@LoginMember Long id) { return id; }
    }

    @Autowired MockMvc mvc;

    @Test
    void domainFailure() throws Exception {
        mvc.perform(get("/test/family").with(jwt()))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.isSuccess").value(false))
            .andExpect(jsonPath("$.code").value("FAMILY403_1"))
            .andExpect(jsonPath("$.result").hasJsonPath());
    }

    @Test
    void validationAndIsoDates() throws Exception {
        for (String invalid : new String[]{"{}", "{"}) {
            mvc.perform(post("/test/schedules").with(jwt())
                    .contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("COMMON400_1"));
        }
        mvc.perform(post("/test/schedules").with(jwt()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"scheduledAt\":\"2027-01-04T18:00:00\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result").value("2027-01-04T18:00:00"));
    }

    @Test
    void localMember() throws Exception {
        mvc.perform(get("/test/member").header("X-Member-Id", "42"))
            .andExpect(status().isOk()).andExpect(content().string("42"));
        mvc.perform(get("/v3/api-docs"))
            .andExpect(jsonPath("$.paths['/test/member'].get.parameters[0].name").value("X-Member-Id"));
    }

    @Test
    void invalidHeaders() throws Exception {
        for (String id : new String[]{"0", "-1", "abc", "9223372036854775808"}) {
            mvc.perform(get("/test/member").header("X-Member-Id", id))
                .andExpect(status().isUnauthorized());
        }
        mvc.perform(get("/test/member").header("X-Member-Id", "1", "2"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void jwtWins() throws Exception {
        mvc.perform(get("/test/member").header("X-Member-Id", "42")
                .with(jwt().jwt(token -> token.subject("7"))))
            .andExpect(content().string("7"));
        mvc.perform(get("/test/member").header("X-Member-Id", "42")
                .header("Authorization", "Bearer bad"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void notification(@Autowired ApplicationEventPublisher publisher, ApplicationEvents events) {
        var event = new NotificationEvent(42L, NotificationType.CARE_ASSIGNED, "Care", "Assigned");
        publisher.publishEvent(event);
        assertThat(events.stream(NotificationEvent.class)).containsExactly(event);
    }

    @Test
    void membershipPending(@Autowired FamilyService service) {
        assertThatThrownBy(() -> service.validateFamilyMember(1L, 42L))
            .isInstanceOf(BusinessException.class);
    }
}
