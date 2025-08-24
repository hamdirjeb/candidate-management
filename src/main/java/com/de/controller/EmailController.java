package com.de.controller;

import com.de.dto.EmailDto;
import com.de.services.EmailManagementService;
import groovy.util.logging.Slf4j;
import io.swagger.annotations.Api;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.ws.rs.Consumes;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.util.List;

import static com.de.utils.ApplicationConstants.APP_ROOT;

@Slf4j
@RestController
@RequestMapping(APP_ROOT + "email")
@Api("email")
public class EmailController {

    private final EmailManagementService service;
    private final EmailConfService emailConfService;
    private final EmailService emailService;

    public EmailController(EmailManagementService service, EmailConfService emailConfService, EmailService emailService) {
        this.service = service;
        this.emailConfService = emailConfService;
        this.emailService = emailService;
    }

    @PostMapping("/")
    public ResponseEntity<EmailConfDto> saveConfig(@RequestBody EmailConfDto emailConfDto) {
        return ResponseEntity.ok(emailConfService.saveConfig(emailConfDto));
    }

    @GetMapping("/")
    public ResponseEntity<List<EmailConfDto>> getAll() {
        return ResponseEntity.ok(emailConfService.findAll());
    }

    @DeleteMapping("/sender")
    public ResponseEntity<String> deleteEmailConfSender() {
        emailConfService.deleteEmailConfSender();
        return ResponseEntity.ok("Email Conf Sender deleted");
    }

    @DeleteMapping("/receiver")
    public ResponseEntity<String> deleteEmailConfReceiver() {
        emailConfService.deleteEmailConfReceiver();
        return ResponseEntity.ok("Email Conf Receiver deleted");
    }

    @PostMapping("/email")
    public ResponseEntity<EmailDto> saveEmail(@RequestBody EmailDto emailDto) {
        return ResponseEntity.ok(emailService.save(emailDto));
    }

    @GetMapping("/findById/{emailId}")
    public ResponseEntity<EmailDto> findById(@PathVariable Integer emailId) {
        return ResponseEntity.ok(emailService.findById(emailId));
    }

    @GetMapping("/myReceived/{candidateId}")
    public ResponseEntity<List<EmailDto>> getMyReceivedEmails(@PathVariable Integer candidateId) {
        return ResponseEntity.ok(emailService.findAllMyReceived(candidateId));
    }

    @GetMapping("/mySent/{candidateId}")
    public ResponseEntity<List<EmailDto>> getMySentEmails(@PathVariable Integer candidateId) {
        return ResponseEntity.ok(emailService.findAllMySent(candidateId));
    }

    @GetMapping("/allReceived")
    public ResponseEntity<List<EmailDto>> getAllReceivedEmails() {
        return ResponseEntity.ok(emailService.findAllReceived());
    }

    @GetMapping("/allSent")
    public ResponseEntity<List<EmailDto>> getAllSentEmails() {
        return ResponseEntity.ok(emailService.findAllSent());
    }

    @DeleteMapping("/")
    public ResponseEntity<String> deleteAll() {
        emailService.deleteAllReceived();
        return ResponseEntity.ok("Emails deleted");
    }

    @PostMapping("/syncEmail")
    public ResponseEntity<String> syncEmail() {
        service.syncEmail();
        return ResponseEntity.ok("Email synchronized successfully");
    }

    @PostMapping("/send")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public ResponseEntity<String> send(@RequestParam(value = "files", required = false) List<MultipartFile> files, @RequestParam String to, @RequestParam String subject, @RequestParam String textContent, @RequestParam(value = "candidateId", required = false) String candidateId) {
        service.sendEmail(files, to, subject, textContent, candidateId);
        return ResponseEntity.ok("Email sent");
    }

    @PostMapping("/saveAndAssignEmail")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public ResponseEntity<Integer> saveAndAssignEmail(@RequestParam(value = "files", required = false) List<MultipartFile> files, @RequestParam String to, @RequestParam String subject, @RequestParam String textContent, @RequestParam(required = false) List<Integer> candidateIds) throws IOException {
        return ResponseEntity.ok(service.saveAndAssignEmail(files, to, subject, textContent, candidateIds));
    }

    @PostMapping("/assign/{emailId}")
    public ResponseEntity<Integer> assignEmail(@PathVariable Integer emailId, @RequestParam(required = false) List<Integer> candidateIds) {
        return ResponseEntity.ok(service.assignEmail(emailId, candidateIds));
    }

    @PostMapping("/replyReceived")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public ResponseEntity<Integer> replyReceivedEmail(@RequestParam(value = "files", required = false) List<MultipartFile> files, @RequestParam Integer emailId, @RequestParam String textContent, @RequestParam(value = "candidateId", required = false) String candidateId) throws IOException {
        return ResponseEntity.ok(service.replyReceivedEmail(files, emailId, textContent, candidateId));
    }

    @PostMapping("/replySent")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public ResponseEntity<Integer> replySentEmail(@RequestParam(value = "files", required = false) List<MultipartFile> files, @RequestParam Integer emailId, @RequestParam String textContent, @RequestParam(value = "candidateId", required = false) String candidateId) throws IOException {
        return ResponseEntity.ok(service.replySentEmail(files, emailId, textContent, candidateId));
    }

    @PostMapping("/forward")
    public ResponseEntity<Integer> forwardEmail(@RequestParam Integer emailId, @RequestParam String to, @RequestParam(value = "candidateId", required = false) String candidateId) throws IOException {
        return ResponseEntity.ok(service.forwardEmail(emailId, to, candidateId));
    }

    @PostMapping("/read/{emailId}")
    public ResponseEntity<String> readEmail(@PathVariable Integer emailId) {
        emailService.readEmail(emailId);
        return ResponseEntity.ok("Email read");

    }

    @GetMapping("/removeAssignment/{emailId}")
    public ResponseEntity<EmailDto> removeAssignment(@PathVariable Integer emailId) {
        return ResponseEntity.ok(emailService.removeAssignment(emailId));
    }


    @GetMapping("/sendWelcomeEmail")
    public ResponseEntity<String> sendWelcomeEmail() {
        service.sendWelcomeEmail();
        return ResponseEntity.ok("Welcome Email sent");
    }

//    @GetMapping("/sendCustomWelcomeEmail")
//    public ResponseEntity<String> sendCustomWelcomeEmail() {
//        service.sendCustomWelcomeEmail();
//        return ResponseEntity.ok("Welcome Email sent");
//    }
}
