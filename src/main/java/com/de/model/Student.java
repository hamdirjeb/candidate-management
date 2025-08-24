package com.de.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;


@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@SuperBuilder
@Entity
@Table(name = "student")
public class Student extends AbstractEntity {

    @Column(name = "student_name")
    private String studentName;

    @Column(name = "email")
    private String email;

    @Column(name = "telephone")
    private String telephone;

    @Column(name = "student_type")
    private String studentType;

    @Column(name = "candidate_id")
    private Integer candidateId;

//    @Lob
//    @Column(name = "profile_image", columnDefinition = "BLOB")
//    private byte[] profileImage;

    @Column(name = "actual_level")
    private String actualLevel;

    @Column(name = "cin")
    private String cin;

    @Column(name = "code")
    private String code;

    @OneToMany(targetEntity = Score.class,
        mappedBy = "student",
        cascade = {CascadeType.ALL})
    private List<Score> scores;

    @OneToMany(targetEntity = Attendance.class,
        mappedBy = "student",
        cascade = {CascadeType.ALL})
    private List<Attendance> attendances;

    @ManyToMany
    @JoinTable(name = "sessioncode_student",
        joinColumns = @JoinColumn(name = "student_id"),
        inverseJoinColumns = @JoinColumn(name = "sessioncode_id"))
    List<SessionCode> sessionCodes = new ArrayList<>();
}

