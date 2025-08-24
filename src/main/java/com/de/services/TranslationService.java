package com.de.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

@RequiredArgsConstructor
@Service
@Slf4j
public class TranslationService {

    private final CandidateService service;
    private final UploadDocumentToDriveService uploadDocumentToDriveService;

    public String generateResume(String folderId) throws IOException {
        //logic impl
        return "link_of_resume";
    }

    public String generatePacketDecharge(Integer packetId, String decharge_folder_id) throws Exception {
        XWPFDocument document = new XWPFDocument(new FileInputStream(new File("src/main/resources/decharge.docx")));
        //logic impl
        return "link_of_decharge";
    }
}
