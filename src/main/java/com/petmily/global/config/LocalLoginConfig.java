package com.petmily.global.config;

import com.petmily.global.auth.LocalMemberFilter;
import io.swagger.v3.oas.models.parameters.HeaderParameter;
import io.swagger.v3.oas.models.media.IntegerSchema;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;

@Configuration
@Profile("local & !dev & !prod")
class LocalLoginConfig {
    void configure(HttpSecurity http) {
        http.addFilterAfter(new LocalMemberFilter(), BearerTokenAuthenticationFilter.class);
    }

    @Bean
    OperationCustomizer localMemberHeader() {
        return (operation, handler) -> operation.addParametersItem(new HeaderParameter()
            .name(LocalMemberFilter.HEADER).required(false)
            .description("Local only. Bearer authentication takes precedence.")
            .schema(new IntegerSchema().format("int64").minimum(java.math.BigDecimal.ONE)));
    }
}
