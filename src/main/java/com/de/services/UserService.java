package com.de.services;

import com.de.dto.UserDto;
import com.de.handlers.dto.ErrorCodes;
import com.de.handlers.exception.BusinessException;
import com.de.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.PostConstruct;
import javax.persistence.EntityNotFoundException;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final Mapper mapper;

    @SneakyThrows
    @PostConstruct
    public void initTestUser() {
        UserDto userDto = UserDto.builder()
            .email("test-user-1@test.net")
            .login("test-user-1")
            .password("password")
            .birthDate(LocalDate.now())
            .enabled(true)
            .firstName("test1")
            .lastName("test1")
            .build();

        userDto = save(userDto);
        log.info("generated test-user-1 with id {}", userDto.getId());
    }

    public UserDto save(UserDto userDto) {

        if (userDto.getEmail() == null || userDto.getLogin() == null || userDto.getPassword() == null) {
            throw BusinessException.builder()
                .customMessage("Please check all the inputs")
                .httpCode(HttpStatus.BAD_REQUEST.value())
                .build();
        } else if (userRepository.findByEmailOrLogin(userDto.getEmail(), userDto.getLogin()).isPresent() && userDto.getId() == null) {
            throw BusinessException.builder()
                .customMessage("User already exists " + userDto.getEmail())
                .httpCode(HttpStatus.BAD_REQUEST.value())
                .build();
        }
        if (userDto.getId() == null) {
            userDto.setPassword(passwordEncoder.encode(userDto.getPassword()));
            userDto.setEnabled(false);
            if (userDto.getRole() == null) {
                userDto.setRole("candidate");
            }
        }
        return mapper.toUserDto(userRepository.saveAndFlush(mapper.toUser(userDto)));
    }

    public UserDto findById(Integer id) {
        return userRepository.findById(id)
            .map(mapper::toUserDto)
            .orElseThrow(EntityNotFoundException::new);
    }

    public List<UserDto> findAll() {
        return userRepository.findAll()
            .stream()
            .map(mapper::toUserDto)
            .collect(Collectors.toList());
    }

    public UserDto findByEmailOrLogin(String email, String login) {
        return userRepository.findByEmailOrLogin(email, login)
            .map(mapper::toUserDto)
            .orElseThrow(EntityNotFoundException::new);
    }

    public UserDto update(UserDto userDto) {
        if (Objects.isNull(userDto)) {
            throw BusinessException.builder()
                .errorCode(ErrorCodes.NULL_OBJECT_TO_SAVE)
                .httpCode(HttpStatus.BAD_REQUEST.value())
                .customMessage("User to update is NULL")
                .build();
        }
        UserDto userDtoToUpdate = findById(userDto.getId());
        if (Objects.isNull(userDtoToUpdate)) {
            throw BusinessException.builder()
                .errorCode(ErrorCodes.NULL_OBJECT_TO_SAVE)
                .httpCode(HttpStatus.BAD_REQUEST.value())
                .customMessage("user object is NULL")
                .build();
        }
        userDtoToUpdate = UserDto.builder()
            .id(userDto.getId())
            .firstName(userDto.getFirstName())
            .lastName(userDto.getLastName())
            .enabled(userDto.isEnabled())
            .login(userDto.getFirstName())
            .build();

        return mapper.toUserDto(
            userRepository.save(
                mapper.toUser(userDtoToUpdate)
            )
        );

    }

    public UserDto changePassword(ChangeUserPasswordDto changeUserPasswordDto) {
        if (changeUserPasswordDto == null) {
            throw BusinessException.builder()
                .errorCode(ErrorCodes.NULL_OBJECT_TO_SAVE)
                .httpCode(HttpStatus.BAD_REQUEST.value())
                .customMessage("Change password object is NULL")
                .build();
        }
        UserDto user = userRepository.findById(changeUserPasswordDto.getIdUser())
            .map(mapper::toUserDto)
            .orElseThrow(EntityNotFoundException::new);
        if (
            !StringUtils.hasLength(changeUserPasswordDto.getOldPassword()) ||
                !StringUtils.hasLength(changeUserPasswordDto.getNewPassword()) ||
                !StringUtils.hasLength(changeUserPasswordDto.getConfirmPassword())
        ) {
            throw BusinessException.builder()
                .errorCode(ErrorCodes.PASSWORD_IS_NULL)
                .httpCode(HttpStatus.BAD_REQUEST.value())
                .customMessage("Password is NULL")
                .build();
        }
        if (!passwordEncoder.matches(changeUserPasswordDto.getOldPassword(), user.getPassword())) {
            throw BusinessException.builder()
                .errorCode(ErrorCodes.PASSWORD_IS_NULL)
                .httpCode(HttpStatus.BAD_REQUEST.value())
                .customMessage("Passwords Not Equals")
                .build();
        }
        user.setPassword(passwordEncoder.encode(changeUserPasswordDto.getNewPassword()));

        return mapper.toUserDto(
            userRepository.save(mapper.toUser(user))
        );
    }

    public void delete(Integer id, String connectedUser) {
        userRepository.deleteById(id);
    }

    public List<UserDto> getConsultants() {
        return findAll().stream().filter(u -> u.getRole().equals("consultant") || u.getRole().equals("admin")).filter(userDto -> !userDto.getLogin().equals("admin")).collect(Collectors.toList());
    }
}
