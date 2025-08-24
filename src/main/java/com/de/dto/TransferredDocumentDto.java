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
public class TransferredDocumentDto implements Serializable {

    private Integer id;

    private String name;

    private String completeName;

    private String candidateName;

    private String documentType;

    private Boolean isCopy;

    private Integer nbCopie;

    private Integer documentId;

    private Boolean isDocumentReceived;

    private String startDateTransfer;

    private String endDateTransfer;

    private Integer packetDocumentId;

    private String responsibleReceiver;

    private String documentTo;

    private String documentFrom;

    private Boolean withTranslation;

    private String nbPage;

}
