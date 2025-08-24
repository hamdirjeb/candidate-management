package com.de.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmailDto implements Serializable {

    private Integer id;

    private String from;

    private String to;

    private String type;

    private String subject;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Date date;

    private String content;

    private Boolean isRead;

    private Boolean isAssigned;

    private Integer msgNumber;

    private List<CandidateDto> candidates;
}
