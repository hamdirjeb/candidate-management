package com.de.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDto implements Serializable {

    private Integer id;

    private String firstName;

    private String lastName;

    private String displayName;

    @JsonFormat(pattern = "dd.MM.yyyy", shape = JsonFormat.Shape.STRING)
    private LocalDate birthDate;

    private String email;

    private String login;

    private String password;

    private String profilImage;

    private boolean enabled;

    private String stripeId;

    private String avatar;

    private String role;

}
