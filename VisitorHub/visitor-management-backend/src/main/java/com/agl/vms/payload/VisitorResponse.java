package com.agl.vms.payload;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ByteArraySerializer;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Objects;

public record VisitorResponse(Long id, String visitorName, String visitorContact, String visitorEmail,
                              LocalDateTime timeOfVisit, Integer employeeId, String employeeName, String employeeCode,
                              String employeeDesignation, String purposeOfVisit, String acceptance,
                              String imagePath) {

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        VisitorResponse that = (VisitorResponse) o;
        return Objects.equals(id, that.id) && Objects.equals(visitorName, that.visitorName) && Objects.equals(visitorContact, that.visitorContact) && Objects.equals(visitorEmail, that.visitorEmail) && Objects.equals(timeOfVisit, that.timeOfVisit) && Objects.equals(employeeId, that.employeeId) && Objects.equals(employeeName, that.employeeName) && Objects.equals(employeeCode, that.employeeCode) && Objects.equals(employeeDesignation, that.employeeDesignation) && Objects.equals(purposeOfVisit, that.purposeOfVisit) && Objects.equals(acceptance, that.acceptance) && Objects.equals(imagePath, that.imagePath);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, visitorName, visitorContact, visitorEmail, timeOfVisit, employeeId, employeeName, employeeCode, employeeDesignation, purposeOfVisit, acceptance, imagePath);
    }

    @Override
    public String toString() {
        return "VisitorResponse{" +
                "id=" + id +
                ", visitorName='" + visitorName + '\'' +
                ", visitorContact='" + visitorContact + '\'' +
                ", visitorEmail='" + visitorEmail + '\'' +
                ", timeOfVisit=" + timeOfVisit +
                ", employeeId=" + employeeId +
                ", employeeName='" + employeeName + '\'' +
                ", employeeCode='" + employeeCode + '\'' +
                ", employeeDesignation='" + employeeDesignation + '\'' +
                ", purposeOfVisit='" + purposeOfVisit + '\'' +
                ", acceptance='" + acceptance + '\'' +
                ", imagePath='" + imagePath + '\'' +
                '}';
    }
}
