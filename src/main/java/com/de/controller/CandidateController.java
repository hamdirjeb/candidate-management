package com.de.controller;

import com.de.services.CandidateService;
import com.de.dto.CandidateDto;
import com.de.utils.ApplicationConstants;
import groovy.util.logging.Slf4j;
import io.swagger.annotations.Api;
import org.apache.commons.io.FileUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.io.IOException;
import java.util.List;

@Slf4j
@RestController
@RequestMapping(ApplicationConstants.APP_ROOT + "candidates")
@Api("candidate")
public class CandidateController {

    private final CandidateService service;

    public CandidateController(CandidateService service) {
        this.service = service;
    }

    @PostMapping("/")
    public ResponseEntity<CandidateDto> save(@RequestBody CandidateDto candidate) {
        return ResponseEntity.ok(service.save(candidate));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CandidateDto> get(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<CandidateDto> getByCin(@PathVariable("email") String email) {
        return ResponseEntity.ok(service.findByEmail(email));
    }

    @GetMapping("/")
    public ResponseEntity<List<CandidateDto>> getAll() {
        return ResponseEntity.ok(service.findAll(null));
    }

    @GetMapping("/emails")
    public ResponseEntity<List<CandidateDto>> findAllEmails() {
        return ResponseEntity.ok(service.findAllEmails());
    }

    @GetMapping("/cinemails")
    public ResponseEntity<List<CandidateDto>> findAllWithCinEmails() {
        return ResponseEntity.ok(service.findAllWithCinEmails());
    }

    @GetMapping("/violatedCandidate")
    public ResponseEntity<List<CandidateDto>> getViolatedCandidates() {
        return ResponseEntity.ok(service.findAllNotTerminated());
    }

    @GetMapping("/resumeCandidates")
    public ResponseEntity<List<ResumeCandidateDto>> getResumeCandidates() {
        return ResponseEntity.ok(service.getResumeCandidates());
    }

    @GetMapping("/myCandidates/{idArbeitgeber}")
    public ResponseEntity<List<CandidateDto>> getMyCandidates(@PathVariable("idArbeitgeber") Integer idArbeitgeber) {
        return ResponseEntity.ok(service.getMyCandidates(idArbeitgeber));
    }

    @GetMapping("/updateStatus/{idCandidate}/{status}")
    public ResponseEntity<String> updateCandidateState(@PathVariable("idCandidate") Integer idCandidate, @PathVariable("status") String status) {
        service.updateCandidateState(idCandidate, status);
        return ResponseEntity.ok("Object assigned");
    }

    @PostMapping("/updateLevelLanguage/{idCandidate}/{level}")
    public ResponseEntity<CandidateDto> updateCandidateLevelLanguage(@PathVariable("idCandidate") Integer idCandidate, @PathVariable("level") String level) {
        return ResponseEntity.ok(service.updateCandidateLevelLanguage(idCandidate, level));
    }

    @DeleteMapping("/{id}/{connectedUser}")
    public ResponseEntity<String> delete(@PathVariable("id") Integer id, @PathVariable("connectedUser") String connectedUser) throws IOException {
        service.delete(id, connectedUser);
        return ResponseEntity.ok("Object deleted");
    }

    @GetMapping("/violationStatus/{idCandidate}")
    public ResponseEntity<String> updateCandidateViolationStatus(@PathVariable("idCandidate") Integer idCandidate) {
        service.updateCandidateViolationStatus(idCandidate);
        return ResponseEntity.ok("Candidate updated");
    }

    @GetMapping("/migration/{idCandidate}")
    public ResponseEntity<String> updateCandidatePercentage(@PathVariable("idCandidate") Integer idCandidate) {
        service.updateCandidatePercentage(idCandidate);
        return ResponseEntity.ok("Candidate updated");
    }

    @GetMapping("/syncData")
    public ResponseEntity<String> syncDataFromDrive() throws IOException {
        service.syncDataFromDrive();
        return ResponseEntity.ok("Files Sync");
    }

    @GetMapping("/nbOfCandidateToSync")
    public ResponseEntity<Integer> nbOfCandidateToSync() throws IOException {
        return ResponseEntity.ok(service.nbOfCandidateToSync());
    }

    @GetMapping("/createOtherFileForCandidates")
    public ResponseEntity<String> createOtherFileForCandidates() {
        service.createOtherFileForCandidates();
        return ResponseEntity.ok("Files Sync");
    }

//    @GetMapping("/downloadBasicFilesZipped")
//    public ResponseEntity<Resource> downloadBasicFilesZipped(@RequestParam Integer candidateId, @RequestParam String candidateName, @RequestParam String type) throws IOException {
//        FileUtils.cleanDirectory(new java.io.File("src/main/resources/pdfOutputDocs"));
//        service.prepareBasicFileToZipFolder(candidateId, candidateName, type);
//        Resource resource = new FileSystemResource("src/main/resources/pdfOutputDocs/" + candidateName + ".zip");
//        return ResponseEntity.ok()
//            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + candidateName + ".zip\"")
//            .contentType(MediaType.APPLICATION_OCTET_STREAM)
//            .body(resource);
//    }

    @GetMapping("/downloadBasicFilesZipped")
    public ResponseEntity<String> downloadBasicFilesZipped(@RequestParam Integer candidateId, @RequestParam String candidateName, @RequestParam String type) throws IOException {
        FileUtils.cleanDirectory(new java.io.File("src/main/resources/pdfOutputDocs"));
        service.prepareBasicFileToZipFolder(candidateId, candidateName, type);
        return ResponseEntity.ok("folder zipped");
    }

    @PostMapping("/assignToMatchingSession/{sessionId}")
    public ResponseEntity<String> assignToMatchingSession(@PathVariable Integer sessionId, @RequestParam List<Integer> candidateIds) {
        service.assignToMatchingSession(sessionId, candidateIds);
        return ResponseEntity.ok("Candidates Assigned");
    }

    @PostMapping("/apply/{candidateId}/{arbeitgeberSessionId}")
    public ResponseEntity<CandidateDto> applyToArbeitgeber(@PathVariable("candidateId") Integer candidateId, @PathVariable("arbeitgeberSessionId") Integer arbeitgeberSessionId) {
        return ResponseEntity.ok(service.applyToArbeitgeber(candidateId, arbeitgeberSessionId));
    }

    @PostMapping("/cancel/{candidateId}/{arbeitgeberSessionId}")
    public ResponseEntity<CandidateDto> cancelChoice(@PathVariable("candidateId") Integer candidateId, @PathVariable("arbeitgeberSessionId") Integer arbeitgeberSessionId) {
        return ResponseEntity.ok(service.cancelChoiceArbeitgeber(candidateId, arbeitgeberSessionId));
    }

    @PostMapping("/noChoice/{candidateId}")
    public ResponseEntity<CandidateDto> applyNoChoice(@PathVariable("candidateId") Integer candidateId) {
        return ResponseEntity.ok(service.applyNoArbeitgeber(candidateId));
    }

    @PostMapping("/readyToChoose/{candidateId}")
    public ResponseEntity<CandidateDto> makeReadyToChooseMyChoice(@PathVariable("candidateId") Integer candidateId) {
        return ResponseEntity.ok(service.makeReadyToChooseMyChoice(candidateId));
    }

    @GetMapping("/{id}/{emailCandidate}")
    public ResponseEntity<ArbeitgeberSessionDto> findByMatchingSessionIdAndName(@PathVariable Integer id, @PathVariable String emailCandidate) {
        return ResponseEntity.ok(service.findByMatchingSessionIdAndName(id, emailCandidate));
    }

    @PostMapping("/removeArbeitgeber/{id}/{connectedUser}")
    public ResponseEntity<String> removeSelectedArbeitgeber(@PathVariable Integer id, @PathVariable String connectedUser) {
        service.removeSelectedArbeitgeber(id, connectedUser);
        return ResponseEntity.ok("arbeitgeber removed successfully");
    }

    @PostMapping("/choosedArbeitgeber/{id}/{connectedUser}")
    public ResponseEntity<String> removeChoosedArbeitgeber(@PathVariable Integer id, @PathVariable String connectedUser) {
        service.removeChoosedArbeitgeber(id, connectedUser);
        return ResponseEntity.ok("arbeitgeber removed successfully");
    }

    @GetMapping("/matching-session/{id}")
    public ResponseEntity<List<CandidateDto>> findByMatchingSession(@PathVariable Integer id) {
        return ResponseEntity.ok(service.findByMatchingSession(id));
    }

    @PostMapping("/removeFromSession/{id}/{connectedUser}")
    public ResponseEntity<String> removeCandidateFromSession(@PathVariable Integer id, @PathVariable String connectedUser) {
        service.removeCandidateFromSession(id, connectedUser);
        return ResponseEntity.ok("Candidate successfully removed from Session");
    }

    @PostMapping("/initMatchingSession/{id}")
    public ResponseEntity<String> initializeMatchingSession(@PathVariable Integer id) {
        service.initMatchingSession(id);
        return ResponseEntity.ok("Matching Session is initialized");
    }

    @GetMapping("/createMessagingFileForCandidates")
    public ResponseEntity<String> createMessagingFileForCandidates() {
        service.createMessagingFileForCandidates();
        return ResponseEntity.ok("Files Sync");
    }

    @GetMapping("/initProfileState")
    public ResponseEntity<String> initProfileState() {
        service.initProfileState();
        return ResponseEntity.ok("Files Sync");
    }

    @GetMapping("/createEngagementFileForCandidates")
    public ResponseEntity<String> createEngagementFileForCandidates() {
        service.createEngagementFileForCandidates();
        return ResponseEntity.ok("File created");
    }

    @GetMapping("/confirm/{id}")
    public ModelAndView confirmEmail(@PathVariable("id") Integer id) {
        ModelAndView modelAndView = new ModelAndView();
        service.confirmEmail(id);
//        return ResponseEntity.ok("candidate email confirmed");
        modelAndView.setViewName("confirm-email");
        return modelAndView;
    }

//    @GetMapping("/confirm/{id}")
//    public ModelAndView confirmEmail(@PathVariable("id") Integer id) {
//        ModelAndView modelAndView = new ModelAndView();
//        service.confirmEmail(id);
//        modelAndView.setViewName("confirm-email");
//        return modelAndView;
//    }

//    @GetMapping("/updateProcessLevel")
//    public ResponseEntity<String> updateProcessLevel() {
//        service.updateProcessLevel();
//        return ResponseEntity.ok("process updated");
//    }

    //cron job
//    @GetMapping("/sendReminder")
//    public ResponseEntity<Map<String, List<String>>> sendReminder() {
//        return ResponseEntity.ok(service.sendReminder());
//    }


}
