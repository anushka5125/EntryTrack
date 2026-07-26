package com.agl.vms.payload;

import java.time.LocalDateTime;

public record NotificationPayload(String visitorName, String visitorContact, LocalDateTime timeOfVisit,
                                  Integer visitedEmployeeId, String visitedEmployeeCode, String visitedEmployeeName, String visitedEmployeeEmail,
                                  String purposeOfVisit, String acceptance) {
}
