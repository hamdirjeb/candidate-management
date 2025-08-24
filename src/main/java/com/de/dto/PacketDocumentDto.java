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
public class PacketDocumentDto implements Serializable {

    private Integer id;

    private String name;

    private String packetFrom;

    private String packetTo;

    private Boolean isPacketReceived;

    private String packetSentDate;

    private String packetReceivedDate;

    private String responsibleSender;

    private String responsibleReceiver;

    private String reference;

    private String transferMethod;

    private String transferType;

    private List<TransferredDocumentDto> transferredDocuments;

}
