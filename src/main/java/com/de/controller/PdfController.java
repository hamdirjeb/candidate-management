package com.de.controller;

import com.de.services.PdfGeneratorService;
import com.de.utils.ApplicationConstants;
import groovy.util.logging.Slf4j;
import io.swagger.annotations.Api;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping(ApplicationConstants.APP_ROOT + "pdf")
@Api("pdf")
public class PdfController {

    private final PdfGeneratorService pdfGeneratorService;

    public PdfController(PdfGeneratorService pdfGeneratorService) {
        this.pdfGeneratorService = pdfGeneratorService;
    }

    @PostMapping("/cv/{candidateId}/{folderId}")
    public ResponseEntity<String> createCv(@PathVariable Integer candidateId, @PathVariable String folderId) throws Exception {
        return ResponseEntity.ok(pdfGeneratorService.createCv(candidateId, folderId));
    }

    @PostMapping("/exportProfiles/{folderId}")
    public ResponseEntity<String> exportProfiles(@RequestParam List<Integer> candidateIds, @PathVariable String folderId) throws Exception {
        return ResponseEntity.ok(pdfGeneratorService.exportProfiles(candidateIds, folderId));
    }

    @PostMapping("/documentDocx/{candidateId}/{sourceFolderId}/{sourceFolderName}/{destinationFolderId}")
    public ResponseEntity<List<String>> generateDocumentDocx(@PathVariable Integer candidateId, @PathVariable String sourceFolderId, @PathVariable String sourceFolderName, @PathVariable String destinationFolderId, @RequestBody(required = false) String extraInfo, @RequestParam(required = false) Integer bevollmachtigteId) throws Exception {
        return ResponseEntity.ok(pdfGeneratorService.generateDocumentDocx(candidateId, sourceFolderId, sourceFolderName, destinationFolderId, extraInfo, bevollmachtigteId));
    }

    @PostMapping("/documentPdf/{candidateId}/{sourceFolderId}/{sourceFolderName}/{destinationFolderId}")
    public ResponseEntity<List<String>> generateDocumentPdf(@PathVariable Integer candidateId, @PathVariable String sourceFolderId, @PathVariable String sourceFolderName, @PathVariable String destinationFolderId, @RequestParam(required = false) Integer bevollmachtigteId) throws Exception {
        return ResponseEntity.ok(pdfGeneratorService.generateDocumentPdf(candidateId, sourceFolderId, sourceFolderName, destinationFolderId, bevollmachtigteId));
    }

    @PostMapping("/multipledocument")
    public ResponseEntity<String> generateMultipleDocuments(@RequestBody List<GenerateDocParamDto> docParams) {
        pdfGeneratorService.generateMultiplePdf(docParams);
        return ResponseEntity.ok("Generation completed");
    }

    @PostMapping("/update/{customDocumentId}/{sourceFolderId}")
    public ResponseEntity<String> updateCustomDocumentStatus(@PathVariable Integer customDocumentId, @PathVariable String sourceFolderId) throws Exception {
        pdfGeneratorService.updateCustomDocumentStatusForBasicFile(customDocumentId, sourceFolderId);
        return ResponseEntity.ok("Update completed");
    }

    @GetMapping("/cvMissedPeriod/{candidateId}")
    public ResponseEntity<Map<String, String>> getCvMissedPeriod(@PathVariable Integer candidateId) {
        return ResponseEntity.ok(pdfGeneratorService.getCvMissedPeriod(candidateId));
    }

}
