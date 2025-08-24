package com.de.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;


@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@SuperBuilder
@Entity
@Table(name = "appointment")
public class Appointment extends AbstractEntity {

    @Column(name = "name")
    private String name;

    @Column(name = "type")
    private String type;

    @Column(name = "email")
    private String email;

    @Column(name = "color")
    private String color;

    @Column(name = "start_date")
    private String startDate;

    @Column(name = "end_date")
    private String endDate;

    @Column(name = "telephone")
    private String telephone;

    @Column(name = "responsible")
    private String responsible;

    @Column(name = "status")
    private String status;

    @Column(name = "box")
    private String box;

    @Column(name = "creator")
    private String creator;

}

