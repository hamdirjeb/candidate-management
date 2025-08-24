package com.de.services.auth;


import com.de.dto.UserDto;
import com.de.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import javax.persistence.EntityNotFoundException;
import java.util.ArrayList;

@RequiredArgsConstructor
@Service
public class MyUserDetailsService implements UserDetailsService {

  private final UserRepository repository;

  private final Mapper mapper;

  @Override
  public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
    UserDto userDto = repository.findByEmailOrLogin(login, login)
        .map(mapper::toUserDto)
        .orElseThrow(EntityNotFoundException::new);

    return new ApplicationUser(
        userDto.getId(),
        userDto.getFirstName(),
        userDto.getDisplayName(),
        userDto.getAvatar(),
        userDto.getEmail(),
        userDto.getPassword(),
        userDto.getRole(),
        new ArrayList<>()
    );
  }
}
