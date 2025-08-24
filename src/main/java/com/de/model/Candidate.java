package com.de.model;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import javax.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@SuperBuilder
@Entity
@Table(name = "candidate")
public class Candidate extends AbstractEntity {

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    private String cin;

    @Column(name = "cin_deliver_at")
    private LocalDate cinDeliverAt;

    private String passport;

    @Column(name = "deliver_at")
    private LocalDate passportDeliverAt;

    @Column(name = "expire_at")
    private LocalDate passportExpireAt;

    @Column(name = "state")
    private String maritalStatus;

    @Column(name = "nb_enfant")
    private Integer nbEnfant;

    @Column(name = "diplome_bac")
    private String diplomeBac;

    @Column(name = "moy_bac")
    private Integer moyBac;

    @Column(name = "type_diplome_infirmier")
    private String typeDiplomeInfirmier;

    @Column(name = "moy_infirmier")
    private Integer moyInfirmier;

    @Column(name = "is_exist_other_diplome1")
    private Boolean isExistOtherDiplome1;

    @Column(name = "autre_diplome1")
    private String autreDiplome1;

    @Column(name = "date_obtention_autre_diplome1")
    private Integer dateObtentionAutreDiplome1;

    @Column(name = "moy_autre_diplome1")
    private Integer moyAutreDiplome1;

    @Column(name = "is_exist_other_diplome2")
    private Boolean isExistOtherDiplome2;

    @Column(name = "autre_diplome2")
    private String autreDiplome2;

    @Column(name = "date_obtention_autre_diplome2")
    private Integer dateObtentionAutreDiplome2;

    @Column(name = "moy_autre_diplome2")
    private Integer moyAutreDiplome2;

    @OneToMany(targetEntity = Document.class,
        mappedBy = "candidate",
        cascade = {CascadeType.ALL})
    private List<Document> documents;

    @OneToMany(targetEntity = Speciality.class,
        mappedBy = "candidate",
        cascade = {CascadeType.ALL})
    private List<Speciality> specialities;

    @OneToMany(targetEntity = Language.class,
        mappedBy = "candidate",
        cascade = {CascadeType.ALL})
    private List<Language> languages;

    @OneToMany(targetEntity = CandidateState.class,
        mappedBy = "candidate",
        cascade = {CascadeType.ALL})
    private List<CandidateState> candidateStates;

    @Column(name = "folder_id")
    private String folderId;

    @Column(name = "completion_perentage")
    private Integer completionPercentage;

    @Column(name = "collected_perentage")
    private Integer collectedPercentage;

    @Column(name = "authenticated_perentage")
    private Integer authenticatedPercentage;

    @Column(name = "email")
    private String email;

    @Column(name = "age")
    private Integer age;

    @JsonSerialize(using = LocalDateSerializer.class)
    @JsonDeserialize(using = LocalDateDeserializer.class)
    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "telephone")
    private String telephone;

    @Column(name = "profile_image")
    private String profileImage;

    @Column(name = "region_diplome_infirmier")
    private String regionDiplomeInfirmier;

    @Column(name = "ecole_diplome_infirmier")
    private String ecoleDiplomeInfirmier;

    @Column(name = "gender")
    private String gender;

    @Column(name = "place_of_birth")
    private String placeOfBirth;

    @Column(name = "mention_bac")
    private String mentionBac;

    @Column(name = "goverment_of_birth")
    private String govermentOfBirth;

    @Column(name = "cin_deliver_place")
    private String cinDeliverPlace;

    @Column(name = "mois_obtention_bac")
    private String moisObtentionBac;

    @Column(name = "annee_obtention_bac")
    private Integer anneeObtentionBac;

    @Column(name = "mois_obtention_inf")
    private String moisObtentionInf;

    @Column(name = "annee_obtention_inf")
    private Integer anneeObtentionInf;

    @Column(name = "mention_inf")
    private String mentionInf;

    @Column(name = "level_language")
    private String levelLanguage;

    @Column(name = "language_niveau")
    private String languageNiveau;

    @Column(name = "place_of_study")
    private String placeOfStudy;

    @Column(name = "actual_job")
    private String actualJob;

    @Column(name = "actual_institution")
    private String actualInstitution;

    @Column(name = "actual_region")
    private String actualRegion;

    @Column(name = "nb_year_experience")
    private double nbYearExperience;

    @Column(name = "recruitment_state")
    private String recruitmentState;

    @Column(name = "recruitment_note")
    private Integer recruitmentNote;

    @Column(name = "is_email_received")
    private Boolean isEmailReceived;

    @Column(name = "street")
    private String street;

    @Column(name = "post_code")
    private String postCode;

    @Column(name = "house_number")
    private String houseNumber;

    @Column(name = "city")
    private String city;

    @Column(name = "candidate_country")
    private String country;

    @Column(name = "birth_name")
    private String birthName;

    @Column(name = "is_passport_checked")
    private Boolean isPassportChecked;

    @Column(name = "is_birth_act_checked")
    private Boolean isBirthActChecked;

    @Column(name = "is_profile_completed")
    private Boolean isProfileCompleted;

    @Column(name = "is_email_valid")
    private Boolean isEmailValid;

    @Column(name = "progress_percentage")
    private Integer progressPercentage;

    @Column(name = "has_B1_certif")
    private Boolean hasB1Certif;

    @Column(name = "has_B2_certif")
    private Boolean hasB2Certif;

    @Column(name = "diplome_name")
    private String diplomeName;

    @Column(name = "diplome_periode")
    private String diplomePeriode;

    @Column(name = "diplome_ort")
    private String diplomeOrt;

    @Column(name = "diplome_land")
    private String diplomeLand;

    @Column(name = "candidate_nationality")
    private String candidateNationality;

    @ManyToOne
    @JoinColumn(name = "arbeitgeber_id")
    private Arbeitgeber arbeitgeber;

    @Column(name = "first_choice")
    private String firstChoice;

    @Column(name = "profile_state")
    private String profileState;

    @Column(name = "related_consultant")
    private String relatedConsultant;

    @Column(name = "lycee_to")
    private Integer lyceeTo;

    @Column(name = "lycee_from")
    private Integer lyceeFrom;

    @Column(name = "region_lycee")
    private String regionLycee;

    @Column(name = "college_from")
    private Integer collegeFrom;

    @Column(name = "college_to")
    private Integer collegeTo;

    @Column(name = "region_college")
    private String regionCollege;

    @Column(name = "ecole_from")
    private Integer ecoleFrom;

    @Column(name = "ecole_to")
    private Integer ecoleTo;

    @Column(name = "region_ecole")
    private String regionEcole;

    @Column(name = "lycee")
    private String lycee;

    @Column(name = "ecole")
    private String ecole;

    @Column(name = "college")
    private String college;

    @Column(name = "deadline_status")
    private String deadlineStatus;

    @Column(name = "hobbies")
    private String hobbies;

    @Column(name = "other1_institution")
    private String other1Institution;

    @Column(name = "other2_institution")
    private String other2Institution;

    @Column(name = "other1_region")
    private String other1Region;

    @Column(name = "other2_region")
    private String other2Region;

    @Column(name = "other1_from")
    private Integer other1From;
    @Column(name = "other2_from")
    private Integer other2From;

    @Column(name = "other1_to")
    private Integer other1To;

    @Column(name = "other2_to")
    private Integer other2To;

    @Column(name = "job_title")
    private String jobTitle;

    @Column(name = "user_name")
    private String userName;

    @Column(name = "want_pflegedienst")
    private Boolean wantPflegedienst;

    @Column(name = "want_altenheim")
    private Boolean wantAltenheim;

    @Column(name = "want_klinik")
    private Boolean wantKlinik;

    @Column(name = "bundes_lands")
    private String bundesLands;

    @Column(name = "specialities")
    private String serviceSpecialities;

    @Column(name = "group_name")
    private String groupName;

    @ManyToMany
    @JoinTable(
        name = "candidate_email",
        joinColumns = @JoinColumn(name = "candidate_id"),
        inverseJoinColumns = @JoinColumn(name = "email_id"))
    private List<Email> emails = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "matching_session_id")
    private MatchingSession matchingSession;


    @OneToMany(targetEntity = MatchingHistoric.class,
        mappedBy = "candidate",
        cascade = {CascadeType.ALL})
    private List<MatchingHistoric> historics;

    @OneToMany(targetEntity = CandidateMessaging.class,
        mappedBy = "candidate",
        cascade = {CascadeType.ALL})
    private List<CandidateMessaging> messagings;

    @Column(name = "is_receiving_reminder_enabled")
    private Boolean isReceivingReminderEnabled;

    @Column(name = "nb_reminder_received")
    private Integer nbReminderReceived;

    @JsonSerialize(using = LocalDateSerializer.class)
    @JsonDeserialize(using = LocalDateDeserializer.class)
    @Column(name = "last_reminder_sent_date")
    private LocalDate lastReminderSentDate;

    @Column(name = "promotion_nb")
    private String promotionNb;

    @JsonSerialize(using = LocalDateSerializer.class)
    @JsonDeserialize(using = LocalDateDeserializer.class)
    @Column(name = "date_sig_contract")
    private LocalDate dateSigContract;

    @JsonSerialize(using = LocalDateSerializer.class)
    @JsonDeserialize(using = LocalDateDeserializer.class)
    @Column(name = "delay_reminder")
    private LocalDate delayReminder;

}
