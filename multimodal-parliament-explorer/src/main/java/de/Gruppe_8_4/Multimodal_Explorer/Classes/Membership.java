package de.Gruppe_8_4.Multimodal_Explorer.Classes;

import org.bson.Document;

import java.util.Date;

/**
 * IMPORTED AND REWRITTEN FROM Übung 4 - Nick Brandelski
 */
public class Membership {
    private String role;
    private String member;
    private Date begin;
    private Date end;
    private String label;

    /**
     * Constructor for Membership
     *
     * @param document Document
     * @lastModified 01.03.2025
     * @author Nick Brandelski
     */
    public Membership(Document document) {
        this.setRole(document.getString("role"));
        this.setMember(document.getString("member"));
        this.setBegin(document.getDate("begin"));
        this.setEnd(document.getDate("end"));
        this.setLabel(document.getString("label"));
    }

    /**
     * Date formatting
     *
     * @param date Date
     * @lastModified 01.03.2025
     * @author Nick Brandelski
     */
    private String formatDate(Date date) {
        if (date == null) {
            return "";
        }
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd.MM.yyyy");
        return sdf.format(date);
    }

    /**
     * Set Label
     *
     * @param label String
     * @lastModified 01.03.2025
     * @author Nick Brandelski
     */
    public void setLabel(String label) {
        this.label = label;
    }

    /**
     * Set Begin Date
     *
     * @param begin Date
     * @lastModified 01.03.2025
     * @author Nick Brandelski
     */
    public void setBegin(Date begin) {
        this.begin = begin;
    }

    /**
     * Set End Date
     *
     * @param end Date
     * @lastModified 01.03.2025
     * @author Nick Brandelski
     */
    public void setEnd(Date end) {
        this.end = end;
    }

    /**
     * Set Role
     *
     * @param role String
     * @lastModified 01.03.2025
     * @author Nick Brandelski
     */
    public void setRole(String role) {
        this.role = role;
    }

    /**
     * Set Member
     *
     * @param member String
     * @lastModified 01.03.2025
     * @author Nick Brandelski
     */
    public void setMember(String member) {
        this.member = member;
    }

    /**
     * Get Label
     *
     * @lastModified 01.03.2025
     * @author Nick Brandelski
     */
    public String getLabel() {
        return this.label;
    }

    /**
     * Get Begin Date
     *
     * @lastModified 01.03.2025
     * @author Nick Brandelski
     */
    public Date getBegin() {
        return this.begin;
    }

    /**
     * Get End Date
     *
     * @lastModified 01.03.2025
     * @author Nick Brandelski
     */
    public Date getEnd() {
        return this.end;
    }

    /**
     * Get Role
     *
     * @lastModified 01.03.2025
     * @author Nick Brandelski
     */
    public String getRole() {
        return this.role;
    }

    /**
     * Get Member
     *
     * @lastModified 01.03.2025
     * @author Nick Brandelski
     */
    public String getMember() {
        return this.member;
    }
}
