package com.iiitb.erp.entity;

import jakarta.persistence.*;

/**
 * Represents an academic specialization track (e.g., TS-CS, AI-DS, NC, VLSI).
 */
@Entity
@Table(name = "specialisation")
public class Specialisation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "specialisation_id")
    private Integer specialisationId;

    @Column(name = "code", nullable = false, unique = true, length = 30)
    private String code;

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "year", nullable = false)
    private Integer year;

    @Column(name = "credits_required", nullable = false)
    private Integer creditsRequired;

    public Specialisation() {
    }

    public Integer getSpecialisationId() {
        return specialisationId;
    }

    public void setSpecialisationId(Integer specialisationId) {
        this.specialisationId = specialisationId;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public Integer getCreditsRequired() {
        return creditsRequired;
    }

    public void setCreditsRequired(Integer creditsRequired) {
        this.creditsRequired = creditsRequired;
    }
}
