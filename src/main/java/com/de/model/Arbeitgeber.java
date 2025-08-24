package com.de.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;


@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@SuperBuilder
@Entity
@Table(name = "arbeitgeber")
public class Arbeitgeber extends AbstractEntity {

    @Column(name = "name")
    private String name;

    @Column(name = "location")
    private String location;

    @Column(name = "type")
    private String type;

    @Column(name = "web_site")
    private String webSite;

    @Column(name = "contact_person")
    private String contactPerson;

    @Column(name = "contact_person_vorname")
    private String contactPersonVorname;

    @Column(name = "email")
    private String email;

    @Column(name = "telephone")
    private String telephone;

    @Column(name = "role")
    private String role;

    @OneToMany(mappedBy = "arbeitgeber", cascade = CascadeType.ALL)
    private List<CandidateArbeitgeber> candidates = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "Q11")
    private String Q11;

    @Column(name = "Q12")
    private String Q12;

    @Column(name = "Q13")
    private String Q13;

    @Column(name = "Q14")
    private String Q14;

    @Column(name = "Q15")
    private String Q15;

    @Column(name = "Q16")
    private String Q16;

    @Column(name = "Q21")
    private String Q21;

    @Column(name = "Q22")
    private String Q22;

    @Column(name = "Q31")
    private String Q31;

    @Column(name = "Q32")
    private String Q32;

    @Column(name = "Q33")
    private String Q33;

    @Column(name = "Q34")
    private String Q34;

    @Column(name = "Q35")
    private String Q35;

    @Column(name = "Q41")
    private String Q41;

    @Column(name = "Q42")
    private String Q42;

    @Column(name = "Q51")
    private String Q51;

    @Column(name = "Q52")
    private String Q52;

    @Column(name = "Q53")
    private String Q53;

    @Column(name = "Q54")
    private String Q54;

    @Column(name = "Q55")
    private String Q55;

    @Column(name = "Q56")
    private String Q56;

    @Column(name = "Q61")
    private String Q61;

    @Column(name = "Q62")
    private String Q62;

    @Column(name = "Q63")
    private String Q63;

    @Column(name = "Q64")
    private String Q64;

    @Column(name = "Q65")
    private String Q65;

    @Column(name = "Q66")
    private String Q66;

    @Column(name = "Q71")
    private String Q71;

    @Column(name = "Q72")
    private String Q72;

    @Column(name = "Q73")
    private String Q73;

    @Column(name = "Q81")
    private String Q81;

    @Column(name = "Q91")
    private String Q91;

    @Column(name = "Q92")
    private String Q92;

    @Column(name = "Q93")
    private String Q93;

    @Column(name = "street")
    private String street;

    @Column(name = "post_code")
    private String postCode;

    @Column(name = "house_number")
    private String houseNumber;

    @Column(name = "city")
    private String city;

    @Column(name = "adresse")
    private String adresse;

    @Column(name = "bundesland")
    private String bundesland;

    @Column(name = "antragsteller_name")
    private String antragstellerName;

    @Column(name = "antragsteller_strasse")
    private String antragstellerStrasse;

    @Column(name = "antragsteller_email")
    private String antragstellerEmail;

    @Column(name = "antragsteller_vorname")
    private String antragstellerVorname;

    @Column(name = "antragsteller_house_number")
    private String antragstellerHouseNumber;

    @Column(name = "antragsteller_telefon")
    private String antragstellerTelefon;

    @Column(name = "antragsteller_firma")
    private String antragstellerFirma;

    @Column(name = "antragsteller_post")
    private String antragstellerPost;

    @Column(name = "antragsteller_ort")
    private String antragstellerOrt;

    @Column(name = "Q43")
    private String Q43;

    @Column(name = "Q44")
    private String Q44;

    @Column(name = "Q57")
    private String Q57;

    @Column(name = "Q58")
    private String Q58;

    @Column(name = "Q67")
    private String Q67;

    @Column(name = "Q68")
    private String Q68;

    @Column(name = "Q69")
    private String Q69;

    @Column(name = "Q60")
    private String Q60;

    @Column(name = "Q74")
    private String Q74;

    @Column(name = "Q82")
    private String Q82;

    @Column(name = "Q83")
    private String Q83;

    @Column(name = "Q84")
    private String Q84;

    @Column(name = "icon")
    private String icon;


}
