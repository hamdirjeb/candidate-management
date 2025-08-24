package com.de.config;

import com.de.services.auth.MyUserDetailsService;
import com.de.utils.ExtendedWebAuthenticationDetails;
import com.de.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;

@Slf4j
@Component
@RequiredArgsConstructor
@SuppressWarnings("unchecked")
public class ApplicationRequestFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final MyUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response,
                                    @NotNull FilterChain chain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        String userEmail = null;
        String jwt = null;
        String userId = null;
        Set<SimpleGrantedAuthority> authorities = new HashSet<>();

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwt = authHeader.substring(7);
            userEmail = jwtUtils.extractUsername(jwt);

            if (jwtUtils.hasClaim(jwt, "user-id")) {
                userId = (String) jwtUtils.extractClaim(jwt, c -> c.get("user-id"));
            }

            if (jwtUtils.hasClaim(jwt, "authorities")) {
                List<LinkedHashMap<String, String>> authoritiesClaim = ((ArrayList<LinkedHashMap<String, String>>)
                        jwtUtils.extractClaim(jwt, c -> c.get("authorities")));
                if (!authoritiesClaim.isEmpty()) {
                    authoritiesClaim
                            .get(0)
                            .values()
                            .stream()
                            .map(SimpleGrantedAuthority::new)
                            .forEach(authorities::add);
                }
            }
        }

        if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            log.info("building authentication for {} with id {} and authorities {}", userEmail, userId, authorities);
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);

            if (jwtUtils.validateToken(jwt, userDetails)) {
                UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken
                        = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities()
                );

                usernamePasswordAuthenticationToken.setDetails(new ExtendedWebAuthenticationDetails(request, userId));
                SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
            }
        }
        chain.doFilter(request, response);
    }
}
