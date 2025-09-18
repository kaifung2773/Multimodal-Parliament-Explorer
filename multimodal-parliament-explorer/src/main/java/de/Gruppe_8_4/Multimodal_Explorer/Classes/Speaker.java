package de.Gruppe_8_4.Multimodal_Explorer.Classes;

import de.Gruppe_8_4.Multimodal_Explorer.Interfaces.Tex;
import org.bson.Document;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * IMPORTED AND REWRITTEN FROM Übung 4 - Nick Brandelski
 */
public class Speaker {
    private String ID;
    private String lastname;
    private String firstName;
    private String title;
    private Date birthdate;
    private String birthplace;
    private Date deathdate;
    private String gender;
    private String occupation;
    private String academicTitle;
    private String maritalStatus;
    private String religion;
    private String vita;
    private String party;
    private ArrayList<Membership> memberships;

    /**
     * Constructor for Speaker
     * 
     * @param data Document
     * @author Nick Brandelski
     * @lastModified 02.03.2025
     */
    public Speaker(org.bson.Document data) {
        assert data != null;
        this.ID = data.getString("_id");
        this.lastname = data.getString("name");
        this.firstName = data.getString("firstName");
        this.title = data.getString("title");
        this.birthdate = data.getDate("geburtsdatum");
        this.birthplace = data.getString("geburtsort");
        this.deathdate = data.getDate("sterbedatum");
        this.gender = data.getString("geschlecht");
        this.occupation = data.getString("beruf");
        this.academicTitle = data.getString("akademischertitel");
        this.maritalStatus = data.getString("familienstand");
        this.religion = data.getString("religion");
        this.vita = data.getString("vita");
        this.party = data.getString("party");

        if (data.containsKey("memberships")) {
            this.memberships = new ArrayList<>();
            List<Document> memberships = (List<Document>) data.get("memberships");
            for (org.bson.Document membership : memberships) {
                this.memberships.add(new Membership(membership));
            }
        }
    }

    /**
     * Get Speaker ID
     *
     * @author Nick Brandelski
     * @lastModified 02.03.2025
     */
    public String getID() {
        return this.ID;
    }
    
    /**
     * Get Speaker Lastname
     *
     * @author Nick Brandelski
     * @lastModified 02.03.2025
     */
    public String getLastname() {
        return this.lastname;
    }
    
    /**
     * Get Speaker Firstname
     *
     * @author Nick Brandelski
     * @lastModified 02.03.2025
     */
    public String getFirstName() {
        return this.firstName;
    }
    
    /**
     * Get Speaker Title
     *
     * @author Nick Brandelski
     * @lastModified 02.03.2025
     */
    public String getTitle() {
        return this.title;
    }
    
    /**
     * Get Speaker Birthdate
     *
     * @author Nick Brandelski
     * @lastModified 02.03.2025
     */
    public Date getBirthdate() {
        return this.birthdate;
    }
    
    /**
     * Get Speaker Birthplace
     *
     * @author Nick Brandelski
     * @lastModified 02.03.2025
     */
    public String getBirthplace() {
        return this.birthplace;
    }
    
    /**
     * Get Speaker Date of Death
     *
     * @author Nick Brandelski
     * @lastModified 02.03.2025
     */
    public Date getDeathdate() {
        return this.deathdate;
    }
    
    /**
     * Get Gender
     *
     * @author Nick Brandelski
     * @lastModified 02.03.2025
     */
    public String getGender() {
        return this.gender;
    }
    
    /**
     * Get Occupation
     *
     * @author Nick Brandelski
     * @lastModified 02.03.2025
     */
    public String getOccupation() {
        return this.occupation;
    }
    
    /**
     * Get Academic Title
     *
     * @author Nick Brandelski
     * @lastModified 02.03.2025
     */
    public String getAcademicTitle() {
        return this.academicTitle;
    }
    
    /**
     * Get Marital Status
     *
     * @author Nick Brandelski
     * @lastModified 02.03.2025
     */
    public String getMaritalStatus() {
        return this.maritalStatus;
    }
    
    /**
     * Get Religion
     *
     * @author Nick Brandelski
     * @lastModified 02.03.2025
     */
    public String getReligion() {
        return this.religion;
    }
    
    /**
     * Get Vita
     *
     * @author Nick Brandelski
     * @lastModified 02.03.2025
     */
    public String getVita() {
        return this.vita;
    }
    
    /**
     * Get Party
     *
     * @author Nick Brandelski
     * @lastModified 02.03.2025
     */
    public String getParty() {
        return this.party;
    }
    
    /**
     * Get Memberships
     *
     * @author Nick Brandelski
     * @lastModified 02.03.2025
     */
    public ArrayList<Membership> getMemberships() {
        return this.memberships;
    }

}
