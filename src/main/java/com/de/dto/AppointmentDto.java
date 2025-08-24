package com.de.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointmentDto implements Serializable {

    private Integer id;

    private String name;

    private String type;

    private String email;

    private String start;

    private String end;

    private String telephone;

    private String responsible;

    private String color;

    private String status;

    private String box;

    private String creator;

}
