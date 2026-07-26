package com.agl.vms.payload;

import jakarta.persistence.*;

@Entity
@Table(name = "visitor_confirmation")
public class VisitorConfirmation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long visitorId;
    private String visitorName;
    private String visitorContact;
    private String visitorEmail;
    private String timeOfVisit;
    private String purposeOfVisit;
    private String employeeName;
    private String employeeEmail;
    private Long visitorDetailsId;
    private String imagePath;

    public VisitorConfirmation() {
    }

    public VisitorConfirmation(Long visitorId, String visitorName, String visitorContact, String visitorEmail, String timeOfVisit, String purposeOfVisit, String employeeName, String employeeEmail, Long visitorDetailsId, String imagePath) {
        this.visitorId = visitorId;
        this.visitorName = visitorName;
        this.visitorContact = visitorContact;
        this.visitorEmail = visitorEmail;
        this.timeOfVisit = timeOfVisit;
        this.purposeOfVisit = purposeOfVisit;
        this.employeeName = employeeName;
        this.employeeEmail = employeeEmail;
        this.visitorDetailsId = visitorDetailsId;
        this.imagePath = imagePath;
    }

    public Long getVisitorId() {
        return visitorId;
    }

    public void setVisitorId(Long visitorId) {
        this.visitorId = visitorId;
    }

    public String getVisitorName() {
        return visitorName;
    }

    public void setVisitorName(String visitorName) {
        this.visitorName = visitorName;
    }

    public String getVisitorContact() {
        return visitorContact;
    }

    public void setVisitorContact(String visitorContact) {
        this.visitorContact = visitorContact;
    }

    public String getVisitorEmail() {
        return visitorEmail;
    }

    public void setVisitorEmail(String visitorEmail) {
        this.visitorEmail = visitorEmail;
    }

    public String getTimeOfVisit() {
        return timeOfVisit;
    }

    public void setTimeOfVisit(String timeOfVisit) {
        this.timeOfVisit = timeOfVisit;
    }

    public String getPurposeOfVisit() {
        return purposeOfVisit;
    }

    public void setPurposeOfVisit(String purposeOfVisit) {
        this.purposeOfVisit = purposeOfVisit;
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

    public Long getVisitorDetailsId() {
        return visitorDetailsId;
    }

    public void setVisitorDetailsId(Long visitorDetailsId) {
        this.visitorDetailsId = visitorDetailsId;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    @Override
    public String toString() {
        return "VisitorConfirmation{" +
                "visitorId=" + visitorId +
                ", visitorName='" + visitorName + '\'' +
                ", visitorContact='" + visitorContact + '\'' +
                ", visitorEmail='" + visitorEmail + '\'' +
                ", timeOfVisit='" + timeOfVisit + '\'' +
                ", purposeOfVisit='" + purposeOfVisit + '\'' +
                ", employeeName='" + employeeName + '\'' +
                ", employeeEmail='" + employeeEmail + '\'' +
                ", visitorDetailsId=" + visitorDetailsId +
                ", image='" + imagePath + '\'' +
                '}';
    }
}
