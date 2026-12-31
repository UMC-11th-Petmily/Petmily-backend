package com.petmily.global.auth;

import java.util.List;
import org.springframework.security.authentication.AbstractAuthenticationToken;

final class LocalMemberAuthentication extends AbstractAuthenticationToken {
    private final Long id;

    LocalMemberAuthentication(Long id) {
        super(List.of());
        this.id = id;
        setAuthenticated(true);
    }

    Long memberId() { return id; }
    @Override public Long getPrincipal() { return id; }
    @Override public Object getCredentials() { return null; }
}
