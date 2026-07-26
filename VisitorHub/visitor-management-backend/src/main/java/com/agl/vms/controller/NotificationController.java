package com.agl.vms.controller;

import com.agl.vms.entity.Otp;
import com.agl.vms.payload.VisitorConfirmation;
import com.agl.vms.service.EmailService;
import jakarta.mail.MessagingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    @Autowired
    private EmailService emailService;

    @PostMapping
    public void sendEmailNotification(@RequestBody VisitorConfirmation visitorConfirmation) throws MessagingException {
        emailService.consumeVisitorArrivalNotification(visitorConfirmation);
    }

    @PostMapping("/visit-accepted")
    public void sendEmailToVisitorForConfirmation(@RequestBody VisitorConfirmation visitorConfirmation) {
        emailService.consumeVisitConfirmationNotification(visitorConfirmation);
    }

    @PostMapping("/visit-rejected")
    public void sendEmailToVisitorForRejection(@RequestBody VisitorConfirmation visitorConfirmation) {
        emailService.consumeVisitRejectionNotification(visitorConfirmation);
    }

    @PostMapping("/send-otp")
    public void sendOtpEmailNotification(@RequestBody Otp otp) throws MessagingException {
        emailService.sendOtpEmailNotification(otp);
    }
}
