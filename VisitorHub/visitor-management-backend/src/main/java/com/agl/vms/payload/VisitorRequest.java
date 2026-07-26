package com.agl.vms.payload;

import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

import java.util.Arrays;
import java.util.Objects;

@Validated
public record VisitorRequest(Long id, @NotNull(message = "Visitor's name is mandatory") String visitorName,
                             @NotNull(message = "Visitor's contact is mandatory") String visitorContact,
                             @NotNull(message = "Visitor's email is mandatory") String visitorEmail,
                             @NotNull(message = "Time of visit is mandatory") String timeOfVisit,
                             Integer visitedEmployeeId,
                             String visitedEmployeeName, String visitedEmployeeCode, String visitedEmployeeEmail,
                             @NotNull(message = "Visitor's purpose is mandatory") String purposeOfVisit,
                             String acceptance, String imagePath) {
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        VisitorRequest that = (VisitorRequest) o;
        return Objects.equals(id, that.id) && Objects.equals(visitorName, that.visitorName) && Objects.equals(visitorContact, that.visitorContact) && Objects.equals(visitorEmail, that.visitorEmail) && Objects.equals(timeOfVisit, that.timeOfVisit) && Objects.equals(visitedEmployeeId, that.visitedEmployeeId) && Objects.equals(visitedEmployeeName, that.visitedEmployeeName) && Objects.equals(visitedEmployeeCode, that.visitedEmployeeCode) && Objects.equals(visitedEmployeeEmail, that.visitedEmployeeEmail) && Objects.equals(purposeOfVisit, that.purposeOfVisit) && Objects.equals(acceptance, that.acceptance) && Objects.equals(imagePath, that.imagePath);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, visitorName, visitorContact, visitorEmail, timeOfVisit, visitedEmployeeId, visitedEmployeeName, visitedEmployeeCode, visitedEmployeeEmail, purposeOfVisit, acceptance, imagePath);
    }

    @Override
    public String toString() {
        return "VisitorRequest{" +
                "id=" + id +
                ", visitorName='" + visitorName + '\'' +
                ", visitorContact='" + visitorContact + '\'' +
                ", visitorEmail='" + visitorEmail + '\'' +
                ", timeOfVisit='" + timeOfVisit + '\'' +
                ", visitedEmployeeId=" + visitedEmployeeId +
                ", visitedEmployeeName='" + visitedEmployeeName + '\'' +
                ", visitedEmployeeCode='" + visitedEmployeeCode + '\'' +
                ", visitedEmployeeEmail='" + visitedEmployeeEmail + '\'' +
                ", purposeOfVisit='" + purposeOfVisit + '\'' +
                ", acceptance='" + acceptance + '\'' +
                ", imagePath='" + imagePath + '\'' +
                '}';
    }
}
