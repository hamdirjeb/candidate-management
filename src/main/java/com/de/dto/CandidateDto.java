package com.de.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateDto implements Serializable {

    private Integer id;

    private String firstName;

    private String lastName;

    private String cin;

    @JsonFormat(pattern = "yyyy-MM-dd", shape = JsonFormat.Shape.STRING)
    private LocalDate cinDeliverAt;

    private String passport;

    @JsonFormat(pattern = "yyyy-MM-dd", shape = JsonFormat.Shape.STRING)
    private LocalDate passportDeliverAt;

    @JsonFormat(pattern = "yyyy-MM-dd", shape = JsonFormat.Shape.STRING)
    private LocalDate passportExpireAt;

    private String maritalStatus;

    private Integer nbEnfant;

    private String diplomeBac;

    private Integer moyBac;

    private String typeDiplomeInfirmier;

    private Integer moyInfirmier;

    private Boolean isExistOtherDiplome1;

    private String autreDiplome1;

    private Integer dateObtentionAutreDiplome1;

    private Integer moyAutreDiplome1;

    private Boolean isExistOtherDiplome2;

    private String autreDiplome2;

    private Integer dateObtentionAutreDiplome2;

    private Integer moyAutreDiplome2;

    private Integer completionPercentage;

    private Integer collectedPercentage;

    private Integer authenticatedPercentage;

    private List<DocumentDto> documents;

    private List<SpecialityDto> specialities;

    private List<LanguageDto> languages;

    private List<CandidateStateDto> candidateStates;

    private String folderId;

    private String email;

    private String telephone;

    @JsonFormat(pattern = "yyyy-MM-dd", shape = JsonFormat.Shape.STRING)
    private LocalDate birthDate;

    private Integer age;

    private String profileImage;

    private String regionDiplomeInfirmier;

    private String ecoleDiplomeInfirmier;

    private Boolean isEmailValid;

    private String gender;

    private String placeOfBirth;

    private String mentionBac;

    private String govermentOfBirth;

    private String cinDeliverPlace;

    private String moisObtentionBac;

    private Integer anneeObtentionBac;

    private String moisObtentionInf;

    private Integer anneeObtentionInf;

    private String mentionInf;

    private String levelLanguage;

    private String languageNiveau;

    private String placeOfStudy;

    private String actualJob;

    private String actualInstitution;

    private String actualRegion;

    private double nbYearExperience;

    private String recruitmentState;

    private Integer recruitmentNote;

    private Boolean isEmailReceived;

    private String street;

    private String postCode;

    private String houseNumber;

    private String city;

    private String country;

    private String birthName;

    private Boolean isPassportChecked;

    private Boolean isBirthActChecked;

    private Boolean isProfileCompleted;

    private Integer progressPercentage;

    private Boolean hasB1Certif;

    private Boolean hasB2Certif;

    private String diplomeName;

    private String diplomePeriode;

    private String diplomeOrt;

    private String diplomeLand;

    private String candidateNationality;

    private Integer arbeitgeberId;

    private String firstChoice;

    private String profileState;

    private String relatedConsultant;

    private Integer lyceeTo;

    private Integer lyceeFrom;

    private String regionLycee;

    private Integer ecoleFrom;

    private Integer ecoleTo;

    private String regionEcole;

    private Integer collegeFrom;

    private Integer collegeTo;

    private String regionCollege;

    private String lycee;

    private String ecole;

    private String college;

    private String deadlineStatus;

    private String hobbies;

    private String other1Institution;

    private String other2Institution;

    private String other1Region;

    private String other2Region;

    private Integer other1From;

    private Integer other2From;

    private Integer other1To;

    private Integer other2To;

    private String jobTitle;

    private String userName;

    private Boolean wantPflegedienst;

    private Boolean wantAltenheim;

    private Boolean wantKlinik;

    private String bundesLands;

    private String serviceSpecialities;

    private String groupName;

    private List<EmailDto> emails;

    private Integer matchingSessionId;

    private List<MatchingHistoricDto> historics;

    private List<CandidateMessagingDto> messagings;

    private Boolean isReceivingReminderEnabled;

    private Integer nbReminderReceived;

    @JsonFormat(pattern = "yyyy-MM-dd", shape = JsonFormat.Shape.STRING)
    private LocalDate lastReminderSentDate;

    private String promotionNb;

    @JsonFormat(pattern = "yyyy-MM-dd", shape = JsonFormat.Shape.STRING)
    private LocalDate dateSigContract;

    @JsonFormat(pattern = "yyyy-MM-dd", shape = JsonFormat.Shape.STRING)
    private LocalDate delayReminder;

}
