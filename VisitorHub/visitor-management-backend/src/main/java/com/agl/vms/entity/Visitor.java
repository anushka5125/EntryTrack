package com.agl.vms.entity;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "visitor_details")
public class Visitor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "visitor_details_id")
    private Long id;
    @Column(name = "visitor_name")
    private String name;
    @Column(name = "contact_no")
    private String contact;
    @Column(name = "visitor_email")
    private String visitorEmail;
    @CreatedDate
    @Column(name = "visitor_time", updatable = false, nullable = false)
    private LocalDateTime timeOfVisit;
    @Column(name = "whom_to_meet")
    private Integer employeeId;
    @Transient
    private String employeeName;
    @Transient
    private String employeeEmail;
    @Transient
    private String employeeCode;
    @Transient
    private String employeeDesignation;
    @Column(name = "purpose_of_visit")
    private String purposeOfVisit;
    @Column(name = "visit_acceptance")
    private String acceptance;

    @Column(name = "image_path")
    private String imagePath;

    public Visitor() {
    }

    public Visitor(Long id, String name, String contact, String visitorEmail, LocalDateTime timeOfVisit, Integer employeeId, String employeeName, String employeeEmail, String employeeCode, String employeeDesignation, String purposeOfVisit, String acceptance, String imagePath) {
        this.id = id;
        this.name = name;
        this.contact = contact;
        this.visitorEmail = visitorEmail;
        this.timeOfVisit = timeOfVisit;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.employeeEmail = employeeEmail;
        this.employeeCode = employeeCode;
        this.employeeDesignation = employeeDesignation;
        this.purposeOfVisit = purposeOfVisit;
        this.acceptance = acceptance;
        this.imagePath = imagePath;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getVisitorEmail() {
        return visitorEmail;
    }

    public void setVisitorEmail(String visitorEmail) {
        this.visitorEmail = visitorEmail;
    }

    public LocalDateTime getTimeOfVisit() {
        return timeOfVisit;
    }

    public void setTimeOfVisit(LocalDateTime timeOfVisit) {
        this.timeOfVisit = timeOfVisit;
    }

    public Integer getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Integer employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public String getEmployeeEmail() {
        return employeeEmail;
    }

    public void setEmployeeEmail(String employeeEmail) {
        this.employeeEmail = employeeEmail;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }

    public String getEmployeeDesignation() {
        return employeeDesignation;
    }

    public void setEmployeeDesignation(String employeeDesignation) {
        this.employeeDesignation = employeeDesignation;
    }

    public String getPurposeOfVisit() {
        return purposeOfVisit;
    }

    public void setPurposeOfVisit(String purposeOfVisit) {
        this.purposeOfVisit = purposeOfVisit;
    }

    public String getAcceptance() {
        return acceptance;
    }

    public void setAcceptance(String acceptance) {
        this.acceptance = acceptance;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
}
