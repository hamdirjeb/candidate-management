package com.de.utils;

import com.google.api.client.googleapis.json.GoogleJsonResponseException;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.model.File;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
public class CommonsUtils {

    private static final Map<String, String> mimeToExtensionMap = new HashMap<>();

    static {
        mimeToExtensionMap.put("image/jpeg", ".jpg");
        mimeToExtensionMap.put("image/png", ".png");
        mimeToExtensionMap.put("application/pdf", ".pdf");
        mimeToExtensionMap.put("application/vnd.openxmlformats-officedocument.wordprocessingml.document", ".docx");
        // Add more mappings as needed
    }

    public String changeDateFormat(String dateToBeModified) {
        String[] date = dateToBeModified.split("-");
        String year = date[0];
        String month = date[1];
        String day = date[2];
        return day + "." + month + "." + year;
    }

    public String transformMonthYear(String monthYearDate) {
        String[] date = monthYearDate.split("-");
        String year = date[0];
        String month = date[1];
        return month + "." + year;
    }

    public String transformMothFromLetterToNb(String month) throws ParseException {
        SimpleDateFormat inputFormat = new SimpleDateFormat("MMM", Locale.GERMANY);
        SimpleDateFormat outputFormat = new SimpleDateFormat("MM");
        Date date = inputFormat.parse(month);
        return outputFormat.format(date);
    }

    public java.io.File convertMultiPartToFile(MultipartFile file) throws IOException {
        java.io.File convFile = new java.io.File("src/main/resources/pdfOutputDocs/" + file.getOriginalFilename());
        FileOutputStream fos = new FileOutputStream(convFile);
        fos.write(file.getBytes());
        fos.close();
        return convFile;
    }

    public void convertByteArrayOutputStreamJavaFile(ByteArrayOutputStream byteOutStream, String name) throws IOException {
        java.io.File file = new java.io.File("src/main/resources/pdfOutputDocs/" + name);
        try (FileOutputStream fos = new FileOutputStream(file)) {
            if(byteOutStream != null){
                fos.write(byteOutStream.toByteArray());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void addFileToZip(java.io.File file, ZipOutputStream zipOut) throws IOException {
        FileInputStream fis = new FileInputStream(file);
        ZipEntry zipEntry = new ZipEntry(file.getName());
        zipOut.putNextEntry(zipEntry);
        byte[] bytes = new byte[1024];
        int length;
        while ((length = fis.read(bytes)) >= 0) {
            zipOut.write(bytes, 0, length);
        }
        fis.close();
        zipOut.closeEntry();
    }

    public ByteArrayOutputStream toByteArrayOutputStream(Drive driveService, File driveFile) throws IOException {
        try {
            OutputStream outputStream = new ByteArrayOutputStream();
            driveService.files().get(driveFile.getId())
                .executeMediaAndDownloadTo(outputStream);
            return (ByteArrayOutputStream) outputStream;
        } catch (GoogleJsonResponseException e) {
            System.err.println("Unable to move file: " + e.getDetails());
            throw e;
        }
    }

    public String getExtensionFromMime(String mimeType) {
        return mimeToExtensionMap.getOrDefault(mimeType, "");
    }

    public String makeCustomName(String name, String extension) {
        String[] names = name.split(":");
        return names[0] + extension;
    }
}
