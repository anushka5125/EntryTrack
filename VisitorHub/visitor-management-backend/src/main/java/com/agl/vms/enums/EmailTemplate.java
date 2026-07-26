package com.agl.vms.enums;

public enum EmailTemplate {
    VISITOR_ARRIVAL_NOTIFICATION("visitor-arrival.html",
            "Visitor Arrival Notification: %s is Here to Meet You"),
    EMPLOYEE_CONFIRMATION("visit-accepted.html", "Visit Confirmation: Your Meeting with %s is Scheduled"),
    EMPLOYEE_REJECTION("visit-rejected.html", "Visit Rejection: Your Meeting with %s has been Rejected"),
    OTP("otp.html", "One-Time Password (OTP) for Account Verification");

    private final String template;
    private final String subject;

    EmailTemplate(String template, String subject) {
        this.template = template;
        this.subject = subject;
    }

    public String getTemplate() {
        return template;
    }

    public String getSubject() {
        return subject;
    }

}
