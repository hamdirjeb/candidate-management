package com.de.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentDto implements Serializable {

    private Integer id;

    private String studentName;

    private String email;

    private String telephone;

    private String studentType;

    private Integer candidateId;

//    private byte[] profileImage;

    private String actualLevel;

    private String cin;

    private String code;

    private List<ScoreDto> scores;

    private List<AttendanceDto> attendances;

    private List<SessionCodeDto> sessionCodes;

}
