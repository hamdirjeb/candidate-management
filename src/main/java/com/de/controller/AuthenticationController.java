package com.de.controller;


import com.de.dto.UserDto;
import com.de.services.UserService;
import com.de.services.auth.MyUserDetailsService;
import com.de.services.auth.ApplicationUser;
import com.de.utils.JwtUtils;
import com.de.utils.ApplicationConstants;
import io.swagger.annotations.Api;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping(ApplicationConstants.APP_ROOT + "auth")
@Api("authentication")
public class AuthenticationController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final MyUserDetailsService userDetailsService;
    private final JwtUtils jwtUtils;
    private final Mapper mapper;

    @PostMapping("/register")
    public ResponseEntity<AuthenticationResponse> register(@RequestBody final UserDto userDto) {
        AuthenticationRequest request = AuthenticationRequest.builder()
            .email(userDto.getEmail() != null ? userDto.getEmail() : userDto.getLogin().toLowerCase())
            .password(userDto.getPassword())
            .build();
        mapper.toUser(userService.save(userDto));
        return authenticate(request);
    }



    @PostMapping("/authenticate")
    public ResponseEntity<AuthenticationResponse> authenticate(@RequestBody AuthenticationRequest request) {
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                request.getEmail(),
                request.getPassword()
            )
        );
        final UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());

        final String jwt = jwtUtils.generateToken(userDetails);

        return ResponseEntity.ok(
            AuthenticationResponse.builder()
                .token(jwt)
                .user(
                    UserDto.builder()
                        .id(((ApplicationUser) userDetails).getId())
                        .login(userDetails.getUsername())
                        .firstName(((ApplicationUser) userDetails).getUserName())
                        .displayName(((ApplicationUser) userDetails).getDisplayName())
                        .avatar(((ApplicationUser) userDetails).getAvatar())
                        .enabled(userDetails.isEnabled())
                        .role(((ApplicationUser) userDetails).getRole())
                        .build()
                ).build()
        );
    }
}
