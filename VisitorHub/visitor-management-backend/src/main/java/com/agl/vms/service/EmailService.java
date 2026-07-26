package com.agl.vms.service;

import com.agl.vms.entity.Otp;
import com.agl.vms.enums.EmailTemplate;
import com.agl.vms.exceptions.GenericException;
import com.agl.vms.payload.VisitorConfirmation;
import com.agl.vms.repository.NotificationRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Service
public class EmailService {
    @Autowired
    private JavaMailSender mailSender;
    @Autowired
    private SpringTemplateEngine templateEngine;
    @Autowired
    private NotificationRepository notificationRepository;

    @Value("${email.acceptUrl}")
    private String visitorAcceptUrl;

    private static final Logger LOGGER = LoggerFactory.getLogger(EmailService.class);

    @Async
    @Transactional
    public void consumeVisitorArrivalNotification(VisitorConfirmation visitorConfirmation) throws MessagingException {
        LOGGER.info("Consuming the message from visitor-topic Topic:: <{}>", visitorConfirmation);
        sendVisitorArrivalEmailToEmployee(visitorConfirmation.getVisitorDetailsId(), visitorConfirmation.getEmployeeEmail(),
                visitorConfirmation.getEmployeeName(), visitorConfirmation.getVisitorName(),
                visitorConfirmation.getVisitorContact(), visitorConfirmation.getPurposeOfVisit()
//                visitorConfirmation.getImageData()
        );
    }

    // @Async
    public void sendVisitorArrivalEmailToEmployee(Long visitorId, String recipient, String employeeName,
                                                  String visitorName, String visitorContact, String purposeOfVisit
//            byte[] imageData
    ) throws MessagingException {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage,
                MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED, StandardCharsets.UTF_8.name());
        messageHelper.setFrom("agl_lms@aglonline.co.in");
        final String templateName = EmailTemplate.VISITOR_ARRIVAL_NOTIFICATION.getTemplate();
        final String subject = String.format(EmailTemplate.VISITOR_ARRIVAL_NOTIFICATION.getSubject(), visitorName);
        Map<String, Object> variables = new HashMap<>();
        variables.put("employeeName", employeeName);
        variables.put("visitorName", visitorName);
        variables.put("visitorContact", visitorContact);
        variables.put("purposeOfVisit", purposeOfVisit);
        variables.put("visitorId", visitorId);
        variables.put("actionTaken", false);
        final String visitAcceptUrl = visitorAcceptUrl + visitorId;
        variables.put("visitorAcceptUrl", visitAcceptUrl);
//        variables.put("imageData", imageData);
        LOGGER.info("INFO - Email Successfully Sent to %s with accept-url <{}> <{}>", recipient, visitAcceptUrl);
        Context context = new Context();
        context.setVariables(variables);
        messageHelper.setSubject(subject);
        try {
            String htmlTemplate = templateEngine.process(templateName, context);
            messageHelper.setText(htmlTemplate, true);
            messageHelper.setTo(recipient);
            mailSender.send(mimeMessage);
            LOGGER.info("INFO - Email Successfully Sent to %s with template <{}> <{}>", recipient, templateName);
        } catch (MessagingException ex) {
            LOGGER.warn("WARNING! Cannot send email to {}", recipient);
            throw new GenericException("Cannot send email to " + employeeName);
        }
    }

    @Async
    @Transactional
    public void consumeVisitConfirmationNotification(VisitorConfirmation visitorConfirmation) {
        LOGGER.info("Consuming the message from visitor-topic Topic:: <{}>", visitorConfirmation);

        try {
            // Send the email notification
            sendVisitConfirmationEmailToVisitor(visitorConfirmation.getVisitorEmail(), visitorConfirmation.getEmployeeName(),
                    visitorConfirmation.getVisitorName(), visitorConfirmation.getPurposeOfVisit());
            LOGGER.info("Email notification sent successfully to: {}", visitorConfirmation.getVisitorEmail());
        } catch (Exception e) {
            LOGGER.error("Error occurred while processing visit confirmation notification: {}", e.getMessage(), e);
        }
    }

    @Async
    @Transactional
    public void consumeVisitRejectionNotification(VisitorConfirmation visitorConfirmation) {
        LOGGER.info("Consuming the message from visitor-topic Topic:: <{}>", visitorConfirmation);

        try {
            // Send the email notification
            sendVisitRejectionEmailToVisitor(visitorConfirmation.getVisitorEmail(), visitorConfirmation.getEmployeeName(),
                    visitorConfirmation.getVisitorName(), visitorConfirmation.getPurposeOfVisit());
            LOGGER.info("Email notification sent successfully to: {}", visitorConfirmation.getVisitorEmail());
        } catch (Exception e) {
            LOGGER.error("Error occurred while processing visit confirmation notification: {} <{}>", e.getMessage(), e);
        }
    }

    public void sendVisitConfirmationEmailToVisitor(String recipient, String employeeName, String visitorName,
                                                    String purposeOfVisit) throws MessagingException {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage,
                MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED, StandardCharsets.UTF_8.name());

        try {
            // Set sender and recipient details
            messageHelper.setFrom("agl_lms@aglonline.co.in");
            messageHelper.setTo(recipient);

            // Subject and template rendering
            final String subject = String.format(EmailTemplate.EMPLOYEE_CONFIRMATION.getSubject(), visitorName);
            messageHelper.setSubject(subject);

            Map<String, Object> variables = Map.of("employeeName", employeeName, "visitorName", visitorName,
                    "purposeOfVisit", purposeOfVisit);

            Context context = new Context();
            context.setVariables(variables);
            String htmlTemplate = templateEngine.process(EmailTemplate.EMPLOYEE_CONFIRMATION.getTemplate(), context);
            messageHelper.setText(htmlTemplate, true);

            // Send the email
            mailSender.send(mimeMessage);
            LOGGER.info("INFO - Email Successfully Sent to {} with template {}", recipient,
                    EmailTemplate.EMPLOYEE_CONFIRMATION.getTemplate());
        } catch (MessagingException ex) {
            LOGGER.warn("WARNING! Cannot send email to {}", recipient, ex);
            throw new GenericException("Cannot send email to " + employeeName);
        }
    }

    public void sendVisitRejectionEmailToVisitor(String recipient, String employeeName, String visitorName,
                                                 String purposeOfVisit) throws MessagingException {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage,
                MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED, StandardCharsets.UTF_8.name());

        try {
            // Set sender and recipient details
            messageHelper.setFrom("contact@dev-nitin.com");
            messageHelper.setTo(recipient);

            // Subject and template rendering
            final String subject = String.format(EmailTemplate.EMPLOYEE_REJECTION.getSubject(), visitorName);
            messageHelper.setSubject(subject);

            Map<String, Object> variables = Map.of("employeeName", employeeName, "visitorName", visitorName,
                    "purposeOfVisit", purposeOfVisit);

            Context context = new Context();
            context.setVariables(variables);
            String htmlTemplate = templateEngine.process(EmailTemplate.EMPLOYEE_REJECTION.getTemplate(), context);
            messageHelper.setText(htmlTemplate, true);

            // Send the email
            mailSender.send(mimeMessage);
            LOGGER.info("INFO - Email Successfully Sent to {} with template {}", recipient,
                    EmailTemplate.EMPLOYEE_REJECTION.getTemplate());
        } catch (MessagingException ex) {
            LOGGER.warn("WARNING! Cannot send email to {}", recipient, ex);
            throw new GenericException("Cannot send email to " + employeeName);
        }
    }

    public void sendOtpEmailNotification(Otp otp) throws MessagingException {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage,
                MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED, StandardCharsets.UTF_8.name());

        try {
            // Set sender and recipient details
            messageHelper.setFrom("contact@dev-nitin.com");
            messageHelper.setTo(otp.getEmail());

            // Subject and template rendering
            final String subject = String.format(EmailTemplate.OTP.getSubject());
            messageHelper.setSubject(subject);

            Map<String, Object> variables = Map.of("otp", otp.getOtp());

            Context context = new Context();
            context.setVariables(variables);
            String htmlTemplate = templateEngine.process(EmailTemplate.OTP.getTemplate(), context);
            messageHelper.setText(htmlTemplate, true);

            // Send the email
            mailSender.send(mimeMessage);
            LOGGER.info("INFO - Email Successfully Sent to {} with template {}", otp.getEmail(),
                    EmailTemplate.EMPLOYEE_CONFIRMATION.getTemplate());
        } catch (MessagingException ex) {
            LOGGER.warn("WARNING! Cannot send email to {}", otp.getEmail(), ex);
            throw new GenericException("Cannot send email to " + otp.getEmail());
        }
    }

}
