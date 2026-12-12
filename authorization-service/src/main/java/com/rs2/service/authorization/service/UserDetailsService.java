package com.rs2.service.authorization.service;

import com.rs2.service.authorization.model.AccountSchema;
import com.rs2.service.authorization.repository.AccountRepository;
import java.util.Optional;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 04-12-2026
 * @since 1.0.0
 */

@Service
public final class UserDetailsService implements org.springframework.security.core.userdetails.UserDetailsService {

    private final AccountRepository repository;

    public UserDetailsService(AccountRepository repository) {
        this.repository = repository;
    }

    @Override
    @SuppressWarnings("OptionalGetWithoutIsPresent")
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return Optional
                .of(username)
                .map(uName -> repository.findBy("username", uName, false))
                .map(this::mapToUserDetails)
                .get();
    }

    private UserDetails mapToUserDetails(AccountSchema uSchema) {
        return User
                .builder()
                .username(uSchema.getUsername())
                .password(uSchema.getPassword())
                .authorities(new SimpleGrantedAuthority("ROLE_%s".formatted(uSchema.getRole())))
                .disabled(!AccountSchema.isActivated(uSchema))
                .build();
    }
}
