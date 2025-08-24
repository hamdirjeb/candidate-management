package com.de.services;

import com.de.dto.CandidateDto;
import com.de.handlers.dto.ErrorCodes;
import com.de.handlers.exception.BusinessException;
import com.de.model.Candidate;
import com.de.utils.CommonsUtils;
import com.google.api.client.http.GenericUrl;
import com.google.api.client.http.HttpResponse;
import com.spire.pdf.PdfDocument;
import com.spire.pdf.fields.PdfField;
import com.spire.pdf.widget.PdfCheckBoxWidgetFieldWidget;
import com.spire.pdf.widget.PdfFormWidget;
import com.spire.pdf.widget.PdfTextBoxFieldWidget;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.util.Units;
import org.apache.poi.xwpf.usermodel.*;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.*;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RequiredArgsConstructor
@Service
@Slf4j
public class PdfGeneratorService {

    private final CandidateService candidateService;
    private final BevollmachtigteService bevollmachtigteService;
    private final DocumentService documentService;
    private final SpecialityService specialityService;
    private final LanguageService languageService;
    private final ArbeitgeberService arbeitgeberService;
    private final UploadDocumentToDriveService uploadDocumentToDriveService;
    private final CommonsUtils commonsUtils;
    private final CustomDocumentService customDocumentService;
    private final Mapper mapper;
    private List<String> errorList = new ArrayList<>();

    public String createCv(Integer candidateId, String folderId) throws Exception {
        errorList.clear();
        XWPFDocument document = new XWPFDocument(new FileInputStream(new File("src/main/resources/cv.docx")));
        if () //validation data
        {
            // logic impl
        }
        return "CV_link";
    }

    public List<String> generateDocumentDocx(Integer candidateId, String sourceFolderId, String sourceDocumentName, String destinationFolderId, String extraInfo, Integer bevollmachtigteId) throws Exception {
        errorList.clear();
        List<String> output = new ArrayList<>();
        // logic impl
        return output;
    }

    @Async
    public void generateMultiplePdf(List<GenerateDocParamDto> docParams) {
        docParams.forEach(param -> {
            List<String> result = new ArrayList<>();
            CustomDocumentDto customDocument = new CustomDocumentDto();
            if (param.getDocumentType().equals("Basic")) {
                String idFile = null;
                com.google.api.services.drive.model.File newfile = new com.google.api.services.drive.model.File();
                try {
                    Optional<com.google.api.services.drive.model.File> file = uploadDocumentToDriveService.getListFileByParents(param.getSourceFolderId()).stream().filter(f -> f.getName().contains("TRADUCTION")).findFirst();
                    if (file.isPresent()) {
                        idFile = file.get().getId();
                        String extension = commonsUtils.getExtensionFromMime(file.get().getMimeType());
                        newfile.setOriginalFilename(param.getSourceDocumentName() + extension);
                        uploadDocumentToDriveService.getDrive().files().copy(idFile, newfile).setFields("id,webContentLink,webViewLink,parents,name,originalFilename,description").execute();
                    }
                } catch (IOException e) {
                    idFile = null;
                }
                assert result != null;
                if (!result.isEmpty() && result.size() > 1) {
                    customDocument.setErrorLog(result.get(1));
                }
                customDocumentService.save(customDocument);

            } else if (param.getDocumentType().equals("From Template")) {
                try {
                    if (param.getSourceFileName().endsWith(".docx")) {
                        result = generateDocumentDocx(param.getCandidateId(), param.getSourceFolderId(), param.getSourceFileName(), param.getDestinationFolderId(), null, param.getBevollmachtigteId());
                    } else if (param.getSourceFileName().endsWith(".pdf")) {
                        result = generateDocumentPdf(param.getCandidateId(), param.getSourceFolderId(), param.getSourceFileName(), param.getDestinationFolderId(), param.getBevollmachtigteId());
                    }
                    assert result != null;
                    if (!result.isEmpty() && result.size() > 1) {
                        customDocument.setErrorLog(result.get(1));
                    }
                    customDocument.setIsReady(false);
                    customDocumentService.save(customDocument);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            } else if (param.getDocumentType().equals("To Be Provided")) {

                customDocumentService.save(customDocument);
            }
        });
    }

    public List<String> generateDocumentPdf(Integer candidateId, String sourceFolderId, String sourceDocumentName, String destinationFolderId, Integer bevollmachtigteId) throws Exception {
        errorList.clear();
        List<String> output = new ArrayList<>();
        Candidate candidate = mapper.toCandidateLight(candidateService.findById(candidateId));
        ByteArrayOutputStream doc = uploadDocumentToDriveService.getFileByFullName(sourceFolderId, sourceDocumentName);
        PdfDocument pdf = new PdfDocument();
        pdf.loadFromBytes(doc.toByteArray());
        PdfFormWidget formWidget = (PdfFormWidget) pdf.getForm();
        for (int i = 0; i < formWidget.getFieldsWidget().getCount(); i++) {
            PdfField field = (PdfField) formWidget.getFieldsWidget().getList().get(i);
            if (field instanceof PdfTextBoxFieldWidget) {
                PdfTextBoxFieldWidget textBoxField = (PdfTextBoxFieldWidget) field;
                // logic impl
            }
            if (field instanceof PdfCheckBoxWidgetFieldWidget) {
                PdfCheckBoxWidgetFieldWidget checkBoxField = (PdfCheckBoxWidgetFieldWidget) field;
                // logic impl
            }
        }
        String path_name = "";
        Set<String> set = new HashSet<>(errorList);
        errorList.clear();
        errorList.addAll(set);
        FileOutputStream out = new FileOutputStream(path_name);
        pdf.saveToStream(out);
        out.close();
        pdf.close();
        com.google.api.services.drive.model.File uploadedFile = uploadDocumentToDriveService.upLoadFileByMimeType(candidate.getFirstName() + "_" + candidate.getLastName() + "_" + sourceDocumentName, destinationFolderId, path_name, "application/pdf");
        output.add(uploadedFile.getWebContentLink());
        if (errorList.size() > 0) output.add(errorList.toString());
        return output;
    }


    private void applyImageToDoc(XWPFParagraph paragraph, String image) {
        XWPFRun run = paragraph.createRun();
        try {
            HttpResponse resp =
                uploadDocumentToDriveService.getDrive().getRequestFactory().buildGetRequest(new GenericUrl(image.split("&")[0]))//"https://drive.google.com/uc?id=1ax88Lih-xJyKhVMqaBsDUcGEPstUsTdY&export=download"))
                    .execute();
            run.addPicture(resp.getContent(), XWPFDocument.PICTURE_TYPE_JPEG, "", Units.toEMU(210), Units.toEMU(230));
        } catch (IOException e) {
            e.printStackTrace();
        } catch (InvalidFormatException e) {
            throw new RuntimeException(e);
        }
    }

    private void applyUnknownImageToDoc(XWPFParagraph paragraph, String pathName, Integer width, Integer heigth) {
        XWPFRun run = paragraph.createRun();
        try {
            run.addPicture(new FileInputStream(new File(pathName)), XWPFDocument.PICTURE_TYPE_JPEG, "", Units.toEMU(width), Units.toEMU(heigth));
        } catch (IOException e) {
            e.printStackTrace();
        } catch (InvalidFormatException e) {
            throw new RuntimeException(e);
        }
    }

    public void iterateOverDoc(XWPFDocument doc, JSONObject jsonObject) throws JSONException, ParseException {
        for (XWPFParagraph paragraph : doc.getParagraphs()) { //go through all paragraphs
            while (paragraph.getText().contains("${")) { // paragraph contains text to find
                doTreatment(paragraph, jsonObject);
            }
        }
        for (XWPFTable tbl : doc.getTables()) {// go through all tables
            for (XWPFTableRow row : tbl.getRows()) {
                for (XWPFTableCell cell : row.getTableCells()) {
                    for (XWPFParagraph p : cell.getParagraphs()) {
                        while (p.getText().contains("${")) {
                            doTreatment(p, jsonObject);
                        }
                    }
                }
            }
        }
    }

    public void doTreatment(XWPFParagraph paragraph, JSONObject jsonObject) throws JSONException, ParseException {
        String replacement;
        if (paragraph.getText().contains("${")) {
            String variableProperty = paragraph.getText().substring(paragraph.getText().indexOf("${") + 2, paragraph.getText().indexOf("}"));
            if (jsonObject.has(variableProperty) && !jsonObject.get(variableProperty).equals("")) {
                replacement = jsonObject.get(variableProperty).toString();
                String textToFind = "${" + variableProperty + "}";
                replaceTextSegment(paragraph, textToFind, replacement);
            } else {
                replaceTextSegment(paragraph, "${" + variableProperty + "}", "");
                errorList.add("This property: " + variableProperty + " is not found!!");
            }
        }
    }

    public void replaceTextSegment(XWPFParagraph paragraph, String textToFind, String replacement) {
        TextSegment foundTextSegment = null;
        PositionInParagraph startPos = new PositionInParagraph(0, 0, 0);
        while ((foundTextSegment = paragraph.searchText(textToFind, startPos)) != null) { // search all text segments having text to find

            // maybe there is text before textToFind in begin run
            XWPFRun beginRun = paragraph.getRuns().get(foundTextSegment.getBeginRun());
            String textInBeginRun = beginRun.getText(foundTextSegment.getBeginText());
            String textBefore = textInBeginRun.substring(0, foundTextSegment.getBeginChar()); // we only need the text before

            // maybe there is text after textToFind in end run
            XWPFRun endRun = paragraph.getRuns().get(foundTextSegment.getEndRun());
            String textInEndRun = endRun.getText(foundTextSegment.getEndText());
            String textAfter = textInEndRun.substring(foundTextSegment.getEndChar() + 1); // we only need the text after

            if (foundTextSegment.getEndRun() == foundTextSegment.getBeginRun()) {
                textInBeginRun = textBefore + replacement + textAfter; // if we have only one run, we need the text before, then the replacement, then the text after in that run
            } else {
                textInBeginRun = textBefore + replacement; // else we need the text before followed by the replacement in begin run
                endRun.setText(textAfter, foundTextSegment.getEndText()); // and the text after in end run
            }

            beginRun.setText(textInBeginRun, foundTextSegment.getBeginText());

            // runs between begin run and end run needs to be removed
            for (int runBetween = foundTextSegment.getEndRun() - 1; runBetween > foundTextSegment.getBeginRun(); runBetween--) {
                paragraph.removeRun(runBetween); // remove not needed runs
            }
        }
    }

    public JSONObject createJsonObject(Integer candidateId, String extraInfo, Integer bevollmachtigteId) throws JSONException {
        JSONObject item = new JSONObject();
        // logic impl
        return item;
    }

    public String getYearFromPeriode(String periode) {
        String[] date = periode.split("-");
        return date[1];
    }

    public String getMonthFromPeriode(String periode) {
        String[] date = periode.split("-");
        return date[0];
    }


    private void removeEmptyRows(XWPFTable table) {
        for (int i = table.getRows().size() - 1; i >= 0; i--) {
            XWPFTableRow row = table.getRow(i);
            boolean isRowEmpty = true;
            for (XWPFTableCell cell : row.getTableCells()) {
                if (!cell.getText().trim().isEmpty()) {
                    isRowEmpty = false;
                    break;
                }
            }
            if (isRowEmpty) {
                table.removeRow(i);
            }
        }
    }

    public Map<String, String> getCvMissedPeriod(Integer candidateId) {
        Map<String, String> mergedPeriods;
        Map<String, String> finalMergedPeriods = new LinkedHashMap<>();
        CandidateDto candidate = candidateService.findById(candidateId);
        List<SpecialityDto> specialities = specialityService.findByCandidateId(candidateId);
        Map<String, String> periodMap = new HashMap<>();
        for (SpecialityDto spec : specialities) {
            periodMap.put(spec.getStartedAt(), spec.getEndedAt());
        }
        if (candidate.getAnneeObtentionInf() != null) {
            List<String> missedPeriods = detectMissedPeriods(candidate.getAnneeObtentionInf() + "-07", getActualDateMonthYear(), periodMap);
            mergedPeriods = mergeConsecutiveDates(missedPeriods);
            for (Map.Entry<String, String> entry : mergedPeriods.entrySet()) {
                if (!entry.getKey().equals(entry.getValue())) {
                    finalMergedPeriods.put(entry.getKey(), entry.getValue());
                }
            }
        } else {
            throw BusinessException.builder()
                .errorCode(ErrorCodes.MISSED_YEAR_OF_DIPLOME)
                .httpCode(HttpStatus.BAD_REQUEST.value())
                .customMessage("MISSED_YEAR_OF_DIPLOME")
                .build();
        }
        return finalMergedPeriods.size() > 0 ? finalMergedPeriods : null;
    }

    public String getActualDateMonthYear() {
        LocalDate currentDate = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
        return currentDate.format(formatter);
    }

    public String getActualDate() {
        LocalDate currentDate = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        return currentDate.format(formatter);
    }

    public List<String> detectMissedPeriods(String startPeriod, String endPeriod, Map<String, String> periodMap) {
        List<String> missedPeriods = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");

        YearMonth startDate = YearMonth.parse(startPeriod, formatter);
        YearMonth endDate = YearMonth.parse(endPeriod, formatter);

        List<YearMonth> periodIntervals = new ArrayList<>();

        for (Map.Entry<String, String> entry : periodMap.entrySet()) {
            YearMonth periodStart = YearMonth.parse(entry.getKey(), formatter);
            YearMonth periodEnd = YearMonth.parse(entry.getValue(), formatter);

            if (!periodStart.isAfter(endDate) && !periodEnd.isBefore(startDate)) {
                if (periodStart.isBefore(startDate))
                    periodStart = startDate;
                if (periodEnd.isAfter(endDate))
                    periodEnd = endDate;
                periodIntervals.add(periodStart);
                periodIntervals.add(periodEnd);
            }
        }
        // Add start and end dates to the intervals
        periodIntervals.add(startDate);
        periodIntervals.add(endDate);
        periodIntervals.sort(YearMonth::compareTo);

        // Generate missed periods based on intervals
        for (int i = 0; i < periodIntervals.size() - 1; i += 2) {
            YearMonth startInterval = periodIntervals.get(i);
            YearMonth endInterval = periodIntervals.get(i + 1);

            while (startInterval.isBefore(endInterval)) {
                if (!periodMap.containsKey(startInterval.format(formatter))) {
                    missedPeriods.add(startInterval.format(formatter));
                }
                startInterval = startInterval.plusMonths(1);
            }
        }

        return missedPeriods;
    }

    public Map<String, String> mergeConsecutiveDates(List<String> dates) {
        if (dates == null || dates.isEmpty()) {
            return new HashMap<>();
        }

        // Triez la liste de dates par ordre croissant
        Collections.sort(dates);

        Map<String, String> mergedPeriods = new LinkedHashMap<>();
        String currentStartDate = dates.get(0);
        String currentEndDate = dates.get(0);

        for (int i = 1; i < dates.size(); i++) {
            String currentDate = dates.get(i);

            // Vérifiez si la date suivante est consécutive à la date de fin actuelle
            if (isConsecutive(currentEndDate, currentDate)) {
                // Si c'est le cas, mettez à jour la date de fin actuelle
                currentEndDate = currentDate;
            } else {
                // Sinon, ajoutez la période actuelle à la map résultante
                mergedPeriods.put(currentStartDate, currentEndDate);
                // Définissez la nouvelle période de début et de fin sur la date courante
                currentStartDate = currentDate;
                currentEndDate = currentDate;
            }
        }

        // Ajoutez la dernière période restante à la map résultante
        mergedPeriods.put(currentStartDate, currentEndDate);

        return mergedPeriods;
    }

    private boolean isConsecutive(String date1, String date2) {
        // Vérifiez si la date2 est exactement un mois après la date1
        int year1 = Integer.parseInt(date1.substring(0, 4));
        int month1 = Integer.parseInt(date1.substring(5));
        int year2 = Integer.parseInt(date2.substring(0, 4));
        int month2 = Integer.parseInt(date2.substring(5));

        return (year2 - year1 == 0 && month2 - month1 == 1) || (year2 - year1 == 1 && month2 == 1 && month1 == 12);
    }


}
