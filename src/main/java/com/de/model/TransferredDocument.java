package com.de.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import javax.persistence.*;


@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@SuperBuilder
@Entity
@Table(name = "transferred_document")
public class TransferredDocument extends AbstractEntity {

    @Column(name = "document_name")
    private String name;

    @Column(name = "complete_name")
    private String completeName;

    @Column(name = "candidate_name")
    private String candidateName;

    @Column(name = "document_type")
    private String documentType;

    @Column(name = "is_copy")
    private Boolean isCopy;

    @Column(name = "nb_copie")
    private Integer nbCopie;

    @Column(name = "document_id")
    private Integer documentId;

    @Column(name = "is_document_received")
    private Boolean isDocumentReceived;

    @Column(name = "start_date_transfer")
    private String startDateTransfer;

    @Column(name = "end_date_transfer")
    private String endDateTransfer;

    @ManyToOne
    @JoinColumn(name = "packet_document_id")
    private PacketDocument packetDocument;

    @Column(name = "responsible_receiver")
    private String responsibleReceiver;

    @Column(name = "document_to")
    private String documentTo;

    @Column(name = "document_from")
    private String documentFrom;

    @Column(name = "with_translation")
    private Boolean withTranslation;

    @Column(name = "reference")
    private String nbPage;
}
