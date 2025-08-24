package com.de.config.auditing;

import com.de.services.auth.ApplicationUser;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

public class JpaAuditorAwareConfig implements AuditorAware<Integer> {

    @NotNull
    @Override
    public Optional<Integer> getCurrentAuditor() {
        var principal = Optional.ofNullable(SecurityContextHolder.getContext())
                .map(SecurityContext::getAuthentication)
                .filter(Authentication::isAuthenticated)
                .map(Authentication::getPrincipal);
        if (principal.isPresent() && principal.get() instanceof ApplicationUser) {
            return principal.map(ApplicationUser.class::cast)
                    .map(ApplicationUser::getId);
        }
        return Optional.empty();
    }
}
