package com.de.services;

import com.de.dto.EmailDto;
import com.google.api.services.drive.Drive;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.activation.FileDataSource;
import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Properties;

@RequiredArgsConstructor
@Slf4j
@Service
public class EmailManagementService {

    private final EmailService emailService;
    private final EmailConfService emailConfService;
    private final CandidateService candidateService;
    private final UploadDocumentToDriveService uploadDocumentToDriveService;

    @Value("${spring.mail.email_folder}")
    private String emailAttachmentFolder;

    public void sendEmail(List<MultipartFile> multipartFiles, String to, String subject, String textContent, String candidateId) {
        MimeMessage message = new MimeMessage(getEmailSession());
        List<String> receiverList = Arrays.asList(to.split(","));
        receiverList.forEach(r -> {
            try {
                sendSingleEmail(message, r.trim().toLowerCase(), subject, textContent, multipartFiles, candidateId);
            } catch (MessagingException e) {
                if (e instanceof SendFailedException) {
                    SendFailedException sfex = (SendFailedException) e;
                    Address[] invalidAddresses = sfex.getInvalidAddresses();
                    for (Address address : invalidAddresses) {
                        System.out.println("Invalid email address: " + address);
                    }
                } else {
                    System.out.println("Failed to send email: " + e.getMessage());
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Scheduled(cron = "*/59 * * * * *")   //every 1 second
    public void jobToSyncEmail() {
        try {
            Properties properties = new Properties();
            properties.put("mail.imap.host", getCredentials("RECEIVER").getHost());
            properties.put("mail.imap.port", getCredentials("RECEIVER").getPort());
            properties.put("mail.imap.starttls.enable", "true");
            Session emailSession = Session.getDefaultInstance(properties);
            Store store = emailSession.getStore("imaps");
            store.connect(getCredentials("RECEIVER").getHost(), getCredentials("RECEIVER").getEmail(), getCredentials("RECEIVER").getPassword());
            Folder emailFolder = store.getFolder("INBOX");
            emailFolder.open(Folder.READ_ONLY);
            Message[] messages = emailFolder.getMessages();
            for (Message message : messages) {
                if (!Objects.isNull(emailService.findRecentReceived())) {
                    if (message.getSentDate().getTime() - emailService.findRecentReceived().getDate().getTime() > 0) {
                        if (!message.getFrom()[0].toString().equals(emailService.findRecentReceived().getFrom()) ||
                            !message.getSubject().equals(emailService.findRecentReceived().getSubject()) ||
                            !message.getContent().equals(emailService.findRecentReceived().getContent())) {
                            EmailDto email = new EmailDto();
                            email.setFrom(message.getFrom()[0].toString());
                            email.setSubject(message.getSubject());
                            email.setMsgNumber(message.getMessageNumber());
                            email.setType("RECEIVED");
                            email.setDate(message.getSentDate());
                            EmailDto savedEmail = emailService.save(email);
                            if (message.getContent() instanceof MimeMultipart) {
                                // content may contain attachments
                            }
                            savedEmail.setIsAssigned(false);
                            savedEmail.setIsRead(false);
                            emailService.save(savedEmail);
                            assignEmailDynamically(savedEmail.getId());
                        }
                    }
                }
            }
            emailFolder.close(false);
        } catch (
            MessagingException | IOException e) {
            e.printStackTrace();
        }
    }


    public void sendSingleEmail(MimeMessage message, String receiver, String subject, String
        textContent, List<MultipartFile> multipartFiles, String candidateId) throws MessagingException, IOException {
        message.setFrom(new InternetAddress(getCredentials("SENDER").getEmail()));
        message.setRecipient(javax.mail.Message.RecipientType.TO, new InternetAddress(receiver));
        message.setSubject(replacePlaceholders(subject, receiver, candidateId));
        Multipart multipart = new MimeMultipart();
        BodyPart messageBodyPart = new MimeBodyPart();
        messageBodyPart.setText(replacePlaceholders(textContent, receiver, candidateId));
        multipart.addBodyPart(messageBodyPart);
        messageBodyPart = new MimeBodyPart();
        if (multipartFiles != null) {
            for (MultipartFile multipartFile : multipartFiles) {
                messageBodyPart = new MimeBodyPart();
                DataSource source = new FileDataSource("src/main/resources/attachments/" + multipartFile.getOriginalFilename());
                MimeBodyPart attachmentPart = new MimeBodyPart();
                attachmentPart.attachFile(convertMultiPartToFile(multipartFile));
                saveAttachment(attachmentPart, "src/main/resources/attachments/" + multipartFile.getOriginalFilename());
                messageBodyPart.setDataHandler(new DataHandler(source));
                messageBodyPart.setFileName(multipartFile.getOriginalFilename());
                multipart.addBodyPart(messageBodyPart);
            }
        }
        message.setContent(multipart);
        Transport.send(message, getCredentials("SENDER").getEmail(), getCredentials("SENDER").getPassword());//send(message);
        System.out.println("Sent message successfully....");
    }

    public EmailConfDto getCredentials(String type) {
        if (type.equals("RECEIVER")) {
            return emailConfService.findAll().stream().filter(e -> e.getEmailConfType().equals("RECEIVER")).findFirst().get();
        } else {
            return emailConfService.findAll().stream().filter(e -> e.getEmailConfType().equals("SENDER")).findFirst().get();
        }
    }

    private void saveAttachment(BodyPart bodyPart, String filePath) throws IOException, MessagingException {
        InputStream inputStream = bodyPart.getInputStream();
        FileOutputStream outputStream = new FileOutputStream(filePath);
        byte[] buffer = new byte[4096];
        int bytesRead;
        while ((bytesRead = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, bytesRead);
        }
        outputStream.close();
        inputStream.close();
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

    public void convertDriveFileToJavaFile(Drive driveService, com.google.api.services.drive.model.File driveFile) throws IOException {
        OutputStream outputStream = new FileOutputStream("src/main/resources/pdfGeneratorDocs/" + driveFile.getName());
        driveService.files().get(driveFile.getId()).executeMediaAndDownloadTo(outputStream);
        outputStream.close();
    }

    public java.io.File convertMultiPartToFile(MultipartFile file) throws IOException {
        java.io.File convFile = new java.io.File("src/main/resources/pdfGeneratorDocs/" + file.getOriginalFilename());
        FileOutputStream fos = new FileOutputStream(convFile);
        fos.write(file.getBytes());
        fos.close();
        return convFile;
    }

}
