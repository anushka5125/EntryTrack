package com.agl.vms.mapper;

import com.agl.vms.entity.Visitor;
import com.agl.vms.payload.VisitorConfirmation;
import com.agl.vms.payload.VisitorRequest;
import com.agl.vms.payload.VisitorResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Base64;
import java.util.Map;

@Component
public class VisitorMapper {
    public Visitor toVisitor(VisitorRequest visitorRequest) {
        Visitor visitor = new Visitor();
        visitor.setName(visitorRequest.visitorName());
        visitor.setContact(visitorRequest.visitorContact());
        visitor.setEmployeeId(visitorRequest.visitedEmployeeId());
        visitor.setPurposeOfVisit(visitorRequest.purposeOfVisit());
        visitor.setImagePath(visitorRequest.imagePath());
        return visitor;
    }

    public VisitorConfirmation toVisitorConfirmation(VisitorRequest request, Long visitorDetailsId) {
        return new VisitorConfirmation(request.id(), request.visitorName(), request.visitorContact(),
                request.visitorEmail(), request.timeOfVisit(), request.purposeOfVisit(), request.visitedEmployeeName(),
                request.visitedEmployeeEmail(), visitorDetailsId, // Pass the ID
                request.imagePath() // Pass the image data
        );
    }

    public VisitorConfirmation visitorToVisitorConfirmation(Visitor visitor, Long visitorDetailsId) {
        return new VisitorConfirmation(visitor.getId(), visitor.getName(), visitor.getContact(),
                visitor.getVisitorEmail(), visitor.getTimeOfVisit().toString(), visitor.getPurposeOfVisit(),
                visitor.getEmployeeName(), visitor.getEmployeeEmail(), visitorDetailsId, // Pass the ID
                visitor.getImagePath() // Pass the image data
        );
    }

    public VisitorConfirmation visitorResponseToVisitorConfirmation(VisitorResponse visitorResponse) {
        return new VisitorConfirmation(visitorResponse.id(), visitorResponse.visitorName(),
                visitorResponse.visitorContact(), visitorResponse.visitorEmail(),
                visitorResponse.timeOfVisit().toString(), visitorResponse.purposeOfVisit(),
                visitorResponse.employeeName(), null, visitorResponse.id(), visitorResponse.imagePath());
    }

    public VisitorResponse objectArraytoVisitorResponse(Object[] visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("Invalid visitor data");
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S");

        try {
            return new VisitorResponse(
                    visitor[0] != null ? Long.parseLong(visitor[0].toString()) : null,  // Visitor ID
                    visitor[1] != null ? visitor[1].toString() : "",  // Visitor Name
                    visitor[2] != null ? visitor[2].toString() : "",  // Visitor Contact
                    visitor[3] != null ? visitor[3].toString() : "",  // Visitor Email
                    visitor[4] != null ? LocalDateTime.parse(visitor[4].toString(), formatter) : null,  // Time of Visit
                    visitor[8] != null ? Integer.parseInt(visitor[8].toString()) : null,  // Employee ID
                    visitor[9] != null ? visitor[9].toString() : "",  // Employee Name
                    visitor[10] != null ? visitor[10].toString() : "", // Employee Code
                    visitor[11] != null ? visitor[11].toString() : "", // Employee Designation
                    visitor[6] != null ? visitor[6].toString() : "",  // Purpose of Visit
                    visitor[7] != null ? visitor[7].toString() : "",  // Acceptance
                    visitor[12] != null ? visitor[12].toString() : ""// Send raw byte[] (no Base64 encoding here)
            );
        } catch (NumberFormatException | DateTimeParseException e) {
            throw new IllegalArgumentException("Failed to parse visitor data", e);
        }
    }

    public VisitorConfirmation objectArraytoVisitorConfirmation(Object[] visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("Invalid visitor data");
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S");

        try {
            return new VisitorConfirmation(visitor[0] != null ? Long.parseLong(visitor[0].toString()) : null, // visitorId
                    visitor[1] != null ? visitor[1].toString() : "", // visitorName
                    visitor[2] != null ? visitor[2].toString() : "", // visitorContact
                    visitor[3] != null ? visitor[3].toString() : "", // visitorEmail
                    visitor[4] != null ? LocalDateTime.parse(visitor[4].toString(), formatter).toString() : "", // timeOfVisit
                    // (as
                    // String)
                    visitor[5] != null ? visitor[5].toString() : "", // purposeOfVisit
                    visitor[6] != null ? visitor[6].toString() : "", // employeeName
                    visitor[7] != null ? visitor[7].toString() : "", // employeeEmail
                    visitor[8] != null ? Long.parseLong(visitor[8].toString()) : null, // visitorDetailsId
                    visitor[9] != null ? visitor[9].toString() : "" // image (byte array)
            );
        } catch (NumberFormatException | DateTimeParseException e) {
            throw new IllegalArgumentException("Failed to parse visitor data", e);
        }
    }

    public VisitorResponse visitorToVisitorResponse(Visitor visitor) {
        return new VisitorResponse(visitor.getId(), visitor.getName(), visitor.getContact(), visitor.getVisitorEmail(),
                visitor.getTimeOfVisit(), visitor.getEmployeeId(), null, null, null, visitor.getPurposeOfVisit(),
                visitor.getAcceptance(), visitor.getImagePath());
    }

    public Visitor formFieldsMapToVisitor(Map<String, String> formFields) throws JsonProcessingException {
        String visitorDataJson = formFields.get("visitorData");
        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, Object> visitorDataMap = objectMapper.readValue(visitorDataJson, Map.class);
        String visitorName = (String) visitorDataMap.get("visitorName");
        String visitorContact = (String) visitorDataMap.get("visitorContact");
        String visitorEmail = (String) visitorDataMap.get("visitorEmail");
        String timeOfVisit = (String) visitorDataMap.get("timeOfVisit");
        Integer visitedEmployeeId = (Integer) visitorDataMap.get("visitedEmployeeId");
        String visitedEmployeeCode = (String) visitorDataMap.get("visitedEmployeeCode");
        String visitedEmployeeName = (String) visitorDataMap.get("visitedEmployeeName");
        String visitedEmployeeEmail = (String) visitorDataMap.get("visitedEmployeeEmail");
        String purposeOfVisit = (String) visitorDataMap.get("purposeOfVisit");
        String acceptance = (String) visitorDataMap.get("acceptance");
        Visitor visitor = new Visitor();
        visitor.setName(visitorName);
        visitor.setContact(visitorContact);
        visitor.setVisitorEmail(visitorEmail);
        visitor.setTimeOfVisit(LocalDateTime.parse(timeOfVisit));
        visitor.setEmployeeId(visitedEmployeeId);
        visitor.setEmployeeCode(visitedEmployeeCode);
        visitor.setEmployeeName(visitedEmployeeName);
        visitor.setEmployeeEmail(visitedEmployeeEmail);
        visitor.setPurposeOfVisit(purposeOfVisit);
        visitor.setAcceptance(acceptance);
        return visitor;
    }
}
