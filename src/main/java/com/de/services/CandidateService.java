package com.de.services;

import com.de.dto.*;
import com.de.handlers.dto.ErrorCodes;
import com.de.handlers.exception.BusinessException;
import com.de.model.Arbeitgeber;
import com.de.repository.ArbeitgeberRepository;
import com.de.repository.CandidateRepository;
import com.de.utils.CommonsUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import javax.persistence.EntityNotFoundException;
import javax.transaction.Transactional;
import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.zip.ZipOutputStream;

import static java.time.temporal.ChronoUnit.DAYS;

@RequiredArgsConstructor
@Slf4j
@Service
@Transactional(rollbackOn = Exception.class)
public class CandidateService {

    private final CandidateRepository candidateRepository;
    private final DocumentService documentService;
    private final MatchingSessionRepository matchingSessionRepository;
    private final ArbeitgeberRepository arbeitgeberRepository;
    private final UploadDocumentToDriveService uploadDocumentToDriveService;
    private final Mapper mapper;
    private final CommonsUtils commonsUtils;
    private final ArbeitgeberSessionService arbeitgeberSessionService;
    private final MatchingHistoricService matchingHistoricService;
    private final HistoryService historyService;
    private final ReminderService reminderService;
    private final EmailConfService emailConfService;
    private final EmailService emailService;
    Logger logger = LoggerFactory.getLogger(CandidateService.class);


    @Value("${google.folder_id}")
    private String folderID;

    static final String COLLECTING = "COLLECTING";
    static final String ZIPPED_DOC_FOLDER = "";
    static final String A1_A2_B11 = "";
    static final String B12 = "";
    static final String COACHING = "COACHING";
    static final String MATCHING = "MATCHING";
    static final String ACTIVE = "ACTIVE";
    static final String RESILIE = "RÉSILIÉ";

    public CandidateDto save(CandidateDto candidate) {
        if (candidate == null) {
            throw BusinessException.builder()
                .errorCode(ErrorCodes.NULL_OBJECT_TO_SAVE)
                .httpCode(HttpStatus.BAD_REQUEST.value())
                .customMessage("Candidate is NULL")
                .build();
        }
        if (candidate.getId() == null) {
            if (candidateRepository.findByEmail(candidate.getEmail()).isPresent() || candidateRepository.findByCin(candidate.getCin()).isPresent()) {
                throw BusinessException.builder()
                    .errorCode(ErrorCodes.CANDIDATE_ALREADY_EXIST)
                    .httpCode(HttpStatus.BAD_REQUEST.value())
                    .customMessage("Candidate already exist")
                    .build();
            }
        }
        Arbeitgeber ar = null;
        MatchingSession match = null;
        return mapper.toCandidateDto(
            candidateRepository.saveAndFlush(
                mapper.toCandidate(candidate, ar, match)
            )
        );
    }

    public List<CandidateDto> findAll(String filter) {
        if (filter == null) {
            return candidateRepository.findAll()
                .stream()
                .map(mapper::toCandidateDto)
                .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    public List<CandidateDto> findAllEmails() {
        return candidateRepository.findAll()
            .stream()
            .map(mapper::toCandidateEmailsDto)
            .collect(Collectors.toList());
    }

    public List<CandidateDto> findAllWithCinEmails() {
        return candidateRepository.findAll()
            .stream()
            .map(mapper::toCandidateWithCinDto)
            .collect(Collectors.toList());
    }


    public List<CandidateDto> findAllWithMinimumAttr(String filter) {
        if (filter == null) {
            return candidateRepository.findAll()
                .stream()
                .map(mapper::toCandidateDtoMinimizedAttr)
                .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    public List<CandidateDto> findAllNotTerminated() {
        return candidateRepository.findAll()
            .stream().filter(c -> !c.getProfileState().equals(RESILIE))
            .map(mapper::toCandidateDtoMinimizedAttr)
            .collect(Collectors.toList());
    }

    public CandidateDto findById(Integer id) {
        return mapper.toCandidateDto(candidateRepository.findById(id)
            .orElseThrow(EntityNotFoundException::new));
    }

    public CandidateDto findByEmail(String email) {
        return mapper.toCandidateDto(candidateRepository.findByEmail(email)
            .orElseThrow(EntityNotFoundException::new));
    }

    public void delete(Integer id, String connectedUser) throws IOException {
        candidateRepository.deleteById(id);
    }

    public List<CandidateDto> getMyCandidates(Integer idArbeitgeber) {
        List<CandidateDto> myCandidates = new ArrayList<>();
        findAllWithMinimumAttr(null).forEach(candidate -> {
            if (candidate.getArbeitgeberId() != null) {
                if (candidate.getArbeitgeberId().equals(idArbeitgeber)) {
                    myCandidates.add(candidate);
                }
            }
        });
        Set<CandidateDto> set = new HashSet<>(myCandidates);
        myCandidates.clear();
        myCandidates.addAll(set);
        return myCandidates;
    }

    public void updateCandidateState(Integer idCandidate, String status) {
        CandidateDto selectedCandidate = findById(idCandidate);
        selectedCandidate.setRecruitmentState(status);
        save(selectedCandidate);
    }

    public CandidateDto updateCandidateLevelLanguage(Integer idCandidate, String level) {
        CandidateDto selectedCandidate = findById(idCandidate);
        selectedCandidate.setLevelLanguage(level);
        return save(selectedCandidate);
    }

    @Async
    public void prepareBasicFileToZipFolder(Integer candidateId, String candidateName, String type) {
        List<java.io.File> fileList = new ArrayList<>();
        CandidateDto candidateDto = findById(candidateId);
        candidateDto.getDocuments().forEach(documentDto -> {
            OutputStream outputStream = new ByteArrayOutputStream();
            try {
                //logic impl
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
        List<java.io.File> listWithoutDuplicates = new ArrayList<>(new HashSet<>(fileList));
        try (FileOutputStream fos = new FileOutputStream("src/main/resources/pdfOutputDocs/" + candidateName + ".zip");
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            for (java.io.File f : listWithoutDuplicates) {
                commonsUtils.addFileToZip(f, zos);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        uploadDocumentToDriveService.upLoadFileByMimeType(candidateName, ZIPPED_DOC_FOLDER, "src/main/resources/pdfOutputDocs/" + candidateName + ".zip", "application/zip");
    }

    public void assignToMatchingSession(Integer sessionId, List<Integer> candidateIds) {
        MatchingSession session = matchingSessionRepository.findById(sessionId).get();
        candidateIds.forEach(id -> {
            CandidateDto candidateDto = findById(id);
            candidateDto.setFirstChoice(null);
            candidateDto.setMatchingSessionId(sessionId);
            candidateDto.setLevelLanguage(MATCHING);
            save(candidateDto);
            addMatchingHistoric("Assigned to " + session.getSessionName(), id);
        });
    }

    public CandidateDto applyToArbeitgeber(Integer candidateId, Integer arbeitgeberSessionId) {
        CandidateDto candidate = findById(candidateId);
        if (candidate.getFirstChoice() == null) {
            // logic impl
        } else {
            throw BusinessException.builder()
                .customMessage("No Available site yet")
                .httpCode(HttpStatus.BAD_REQUEST.value())
                .build();
        }
    }

    public CandidateDto cancelChoiceArbeitgeber(Integer candidateId, Integer arbeitgeberSessionId) {
        CandidateDto candidate = findById(candidateId);
        ArbeitgeberSessionDto arbeitgeberSessionDto = arbeitgeberSessionService.findByArbeitgeberSessionId(arbeitgeberSessionId);
        candidate.setFirstChoice(null);
        if (arbeitgeberSessionDto.getOccupiedSiteNumber() != 0) {
            arbeitgeberSessionDto.setSiteNumber(arbeitgeberSessionDto.getSiteNumber() + 1);
            arbeitgeberSessionDto.setOccupiedSiteNumber(arbeitgeberSessionDto.getOccupiedSiteNumber() - 1);
        }
        arbeitgeberSessionService.save(arbeitgeberSessionDto);
        return save(candidate);
    }

    public CandidateDto makeReadyToChooseMyChoice(Integer candidateId) {
        CandidateDto candidate = findById(candidateId);
        candidate.setFirstChoice(null);
        return save(candidate);
    }

    public ArbeitgeberSessionDto findByMatchingSessionIdAndName(Integer id, String emailCandidate) {
        CandidateDto candidateDto = findByEmail(emailCandidate);
        return arbeitgeberSessionService.findByMatchingSessionIdAndName(id, candidateDto.getFirstChoice());
    }

    public List<CandidateDto> findByMatchingSession(Integer matchingId) {
        return candidateRepository.findByMatchingSessionId(matchingId)
            .stream()
            .map(mapper::toCandidateDto)
            .collect(Collectors.toList());
    }

    public void addMatchingHistoric(String name, Integer candidateId) {
        Date date = new Date();
        SimpleDateFormat DateFormat = new SimpleDateFormat("dd.MM.yyyy hh:mm");
        MatchingHistoricDto matchingHistoric = new MatchingHistoricDto();
        matchingHistoric.setCandidateId(candidateId);
        matchingHistoric.setName(name);
        matchingHistoric.setDate(DateFormat.format(date));
        matchingHistoricService.save(matchingHistoric);
    }

    public void initProfileState() {
        List<CandidateDto> candidates = findAll(null);
        candidates.forEach(c -> {
            c.setProfileState("ACTIVE");
            save(c);
        });
    }

    public void confirmEmail(Integer id) {
        CandidateDto candidate = findById(id);
        candidate.setIsEmailValid(true);
        save(candidate);
    }

    @Scheduled(cron = "0 30 20 * * *")   //every day at 20:30 hour
    public void sendReminder() {
        List<CandidateDto> candidates = findAll(null)
            .stream()
            .filter(c -> (c.getProfileState().equals(ACTIVE)
                && (!Objects.isNull(c.getIsEmailValid()) && Boolean.TRUE.equals(c.getIsEmailValid()))
                && c.getNbReminderReceived() < countEmail
                && (c.getLevelLanguage().equals(A1_A2_B11) || c.getLevelLanguage().equals(B12) || c.getLevelLanguage().equals(COACHING)))
                && c.getDocuments().stream().anyMatch(d -> d.getState().equals(COLLECTING))
                && (Objects.isNull(c.getPromotionNb()) || c.getPromotionNb().equals("INFIRMIER")))
            .collect(Collectors.toList());
        System.out.println("Nb candidates ok with first condition _________________ " + candidates.size());
        candidates.forEach(c -> {
            List<String> docByCandidate = new ArrayList<>();
            if (c.getDelayReminder() == null || periodCalculation(c.getDelayReminder()) > 0) {
                if (c.getLastReminderSentDate() != null) {
                    if (periodCalculation(c.getLastReminderSentDate()) > intervalEmail) {
                        c.getDocuments().forEach(d -> {
                            docByCandidate.add(d.getCompleteName());
                        });
                    }
                }
            }
            if (docByCandidate.size() > 0) {
                sendReminderEmail(c, docByCandidate);
            }
        });
    }

    public long periodCalculation(LocalDate lastReminderSentDate) {
        LocalDate today = LocalDate.now();
        return DAYS.between(lastReminderSentDate, today);
    }

    public void sendReminderEmail(CandidateDto candidate, List<String> docs) {
        AtomicReference<String> text = new AtomicReference<>("");
        docs.forEach(d -> text.set(text + "- " + d + "\n"));
        MimeMessage message = new MimeMessage(getEmailSession());
        String subject = "Rappel";
        try {
            message.setFrom(new InternetAddress(getCredentials("SENDER").getEmail()));
            message.setRecipient(javax.mail.Message.RecipientType.TO, new InternetAddress(candidate.getEmail()));
            message.setSubject(subject);
            Multipart multipart = new MimeMultipart();
            BodyPart messageBodyPart = new MimeBodyPart();
            messageBodyPart.setText(prepareContentEmail(text.toString(), consultant));
            multipart.addBodyPart(messageBodyPart);
            message.setContent(multipart);
            Transport.send(message, getCredentials("SENDER").getEmail(), getCredentials("SENDER").getPassword());
            System.out.println("Sent message successfully to ....................... " + candidate.getEmail());

            // save email
            EmailDto email = new EmailDto();
            email.setTo(candidate.getEmail());
            email.setSubject(subject);
            email.setDate(new Date());
            email.setType("SENT");
            email.setContent(prepareContentEmail(text.toString(), consultant));
            email.setIsAssigned(true);
            EmailDto sentEmail = emailService.save(email);
            System.out.println("Email successfully saved ................... ");

            //assign email & update Candidate
            List<EmailDto> emails = emailService.findByCandidateId(candidate.getId());
            emails.add(sentEmail);
            candidate.setEmails(emails);
            candidate.setLastReminderSentDate(LocalDate.now());
            candidate.setNbReminderReceived(candidate.getNbReminderReceived() + 1);
            save(candidate);
            System.out.println("candidate successfully updated ............................ " + candidate.getFirstName() + " " + candidate.getLastName());
        } catch (MessagingException e) {
            System.out.println("wrong email to ......................... " + candidate.getEmail());
            System.out.println(e.getMessage());
        }
    }

    public String prepareContentEmail(String docs, String consultant) {
        return "";
    }

    public EmailConfDto getCredentials(String type) {
        if (type.equals("RECEIVER")) {
            return emailConfService.findAll().stream().filter(e -> e.getEmailConfType().equals("RECEIVER")).findFirst().get();
        } else {
            return emailConfService.findAll().stream().filter(e -> e.getEmailConfType().equals("SENDER")).findFirst().get();
        }
    }

    public Session getEmailSession() {
        Properties properties = System.getProperties();
        properties.put("mail.smtp.host", getCredentials("SENDER").getHost());
        properties.put("mail.smtp.port", getCredentials("SENDER").getPort());
        properties.put("mail.smtp.starttls.enable", "true");
        properties.put("mail.smtp.auth", "true");

        Session session = Session.getInstance(properties, new javax.mail.Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(getCredentials("SENDER").getEmail(), getCredentials("SENDER").getPassword());
            }
        });
        session.setDebug(false);
        return session;
    }

}
