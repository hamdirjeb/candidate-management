package com.de.services;

import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.googleapis.json.GoogleJsonResponseException;
import com.google.api.client.googleapis.services.CommonGoogleClientRequestInitializer;
import com.google.api.client.googleapis.services.GoogleClientRequestInitializer;
import com.google.api.client.http.FileContent;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import com.google.api.services.drive.model.File;
import com.google.api.services.drive.model.FileList;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@RequiredArgsConstructor
@Slf4j
@Service
public class UploadDocumentToDriveService {

    private static final Logger LOGGER = LoggerFactory.getLogger(UploadDocumentToDriveService.class);

    private static final HttpTransport HTTP_TRANSPORT = new NetHttpTransport();
    private static final JsonFactory JSON_FACTORY = JacksonFactory.getDefaultInstance();

    private static final List<String> SCOPES = Arrays.asList(DriveScopes.DRIVE,
        "https://www.googleapis.com/auth/drive.install");

    @Value("${google.service_account_key}")
    private Resource serviceAccountKey;

    @Value("${google.application_name}")
    private String APPLICATION_NAME;

    @Value("${google.folder_id}")
    private String folderID;


    public File upLoadFileByMimeType(String fileName, String subFolderId, String pathName, String mimeType) {
        File file = new File();
        try {
            java.io.File fileUpload = new java.io.File(pathName);
            File fileMetadata = new File();
            fileMetadata.setMimeType(mimeType);
            fileMetadata.setName(fileName);
            fileMetadata.setParents(Collections.singletonList(subFolderId));
            FileContent fileContent = new FileContent(mimeType, fileUpload);
            file = getDrive().files().create(fileMetadata, fileContent)
                .setFields("id,webContentLink,webViewLink,parents,originalFilename").execute();
            FileUtils.cleanDirectory(new java.io.File("src/main/resources/pdfOutputDocs"));
        } catch (Exception e) {
            LOGGER.error(e.getMessage());
        }
        return file;
    }

    public List<File> getListFileByParents(String subFolderId) throws IOException {
        List<File> responseList = new ArrayList<>();
        FileList fileList = getDrive().files().list()
            .setQ("'" + subFolderId + "' in parents")
            .setFields("files(id,name,parents,thumbnailLink,modifiedTime,description,webContentLink,webViewLink,originalFilename,mimeType)").execute();
        for (File file : fileList.getFiles()) {
            File item = new File();
            item.setId(file.getId());
            item.setName(file.getName());
            item.setParents(file.getParents());
            item.setThumbnailLink(file.getThumbnailLink());
            item.setModifiedTime(file.getModifiedTime());
            item.setDescription(file.getDescription());
            item.setWebContentLink(file.getWebContentLink());
            item.setWebViewLink(file.getWebViewLink());
            item.setOriginalFilename(file.getOriginalFilename());
            item.setMimeType(file.getMimeType());
            responseList.add(item);
        }
        return responseList;
    }

    public ByteArrayOutputStream getFileByFullName(String subFolderId, String name) throws IOException {
        List<File> files = getListFileByParents(subFolderId);
        for (File file : files) {
            if (file.getName().equals(name)) {
                try {
                    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                    getDrive().files().get(file.getId())
                        .executeMediaAndDownloadTo(outputStream);
                    return outputStream;
                } catch (GoogleJsonResponseException e) {
                    System.err.println("Unable to move file: " + e.getDetails());
                    throw e;
                }
            }
        }
        return null;
    }

    public String deleteFile(String fileId, String fileName, String connectedUser) throws IOException {
        getDrive().files().delete(fileId).execute();
        return "File has been deleted.";
    }

    public String createFolder(String folderName) throws IOException {
        File file = new File();
        file.setName(folderName);
        file.setMimeType("application/vnd.google-apps.folder");
        file.setFolderColorRgb("#ff0000");
        file.setParents(Collections.singletonList(folderID));
        try {
            File newFile = getDrive().files().create(file).setFields("id,webContentLink,webViewLink,parents,originalFilename").execute();
            return newFile.getId();
        } catch (GoogleJsonResponseException e) {
            System.err.println("Unable to create folder: " + e.getDetails());
            throw e;
        }
    }

    public Drive getDrive() throws IOException {
        GoogleCredential cred = GoogleCredential.fromStream(serviceAccountKey.getInputStream());
        GoogleCredential crede = cred.createScoped(SCOPES);
        GoogleClientRequestInitializer keyInitializer = new CommonGoogleClientRequestInitializer();

        Drive drive = new Drive.Builder(HTTP_TRANSPORT, JSON_FACTORY, null).setHttpRequestInitializer(crede)
            .setGoogleClientRequestInitializer(keyInitializer)
            .setApplicationName(APPLICATION_NAME).build();
        return drive;
    }
}
