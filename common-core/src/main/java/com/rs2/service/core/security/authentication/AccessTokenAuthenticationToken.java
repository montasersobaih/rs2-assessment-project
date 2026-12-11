package com.rs2.service.core.security.authentication;

import com.rs2.service.core.security.jwt.dto.JwtVerificationResponse;
import java.util.Collection;
import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 10-12-2026
 * @since 1.0.0
 */

public final class AccessTokenAuthenticationToken<T extends JwtVerificationResponse> extends AbstractAuthenticationToken {

    private final T principal;

    public AccessTokenAuthenticationToken(
            T principal, @Nullable Collection<? extends GrantedAuthority> authorities) {
        super(authorities);
        this.principal = principal;
        this.setAuthenticated(true);
    }

    @Override
    public @Nullable Object getCredentials() {
        return null;
    }

    @Override
    public @Nullable T getPrincipal() {
        return principal;
    }

    public static <T extends JwtVerificationResponse> AccessTokenAuthenticationToken<T> authenticated(T data) {
        return new AccessTokenAuthenticationToken<>(
                data,
                data.getAuthorities().stream().map(SimpleGrantedAuthority::new).toList()
        );
    }
}
