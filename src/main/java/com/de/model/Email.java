package com.de.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@SuperBuilder
@Entity
@Table(name = "email")
public class Email extends AbstractEntity {

    @Column(name = "email_from")
    private String from;

    @Column(name = "email_to")
    private String to;

    @Column(name = "email_type")
    private String type;

    @Column(name = "subject")
    private String subject;

    @Column(name = "email_date")
    private Date date;

    @Column(name = "content")
    private String content;

    @Column(name = "is_read")
    private Boolean isRead;

    @Column(name = "is_assigned")
    private Boolean isAssigned;

    @Column(name = "msg_number")
    private Integer msgNumber;

    @ManyToMany
    @JoinTable(name = "candidate_email",
        joinColumns = @JoinColumn(name = "email_id"),
        inverseJoinColumns = @JoinColumn(name = "candidate_id"))
    List<Candidate> candidates = new ArrayList<>();

}

