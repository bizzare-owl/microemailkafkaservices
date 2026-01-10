package org.bizzareowl.microemailkafkaservices.security;

import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import java.util.Collection;

public class JwtAuthToken extends AbstractAuthenticationToken {

    private final String email;

    public JwtAuthToken(String email, @Nullable Collection<? extends GrantedAuthority> authorities) {
        super(authorities);
        this.email = email;
    }

    @Override
    public @Nullable Object getCredentials() {
        return null;
    }

    @Override
    public @Nullable Object getPrincipal() {
        return null;
    }
}
