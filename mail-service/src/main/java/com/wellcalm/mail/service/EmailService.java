package com.wellcalm.mail.service;

import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.List;
import java.util.Locale;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${mail.from:noreply@wellcalm.com}")
    private String fromEmail;

    @Value("${mail.base-url:http://localhost:3000}")
    private String baseUrl;

    public EmailService(JavaMailSender mailSender, TemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    public void sendActivationEmail(String toEmail, String name, String token) {
        Context ctx = new Context(new Locale("tr"));
        ctx.setVariable("name", name);
        ctx.setVariable("activationLink", baseUrl + "/verify-email?token=" + token);
        send(toEmail, "WellCalm - Email Adresinizi Doğrulayın", "email/activation", ctx);
    }

    public void sendExpertApplicationReceived(String toEmail, String name) {
        Context ctx = new Context(new Locale("tr"));
        ctx.setVariable("name", name);
        send(toEmail, "WellCalm - Başvurunuz Alındı", "email/expert-application-received", ctx);
    }

    public void sendAdminExpertApplicationNotification(List<String> adminEmails, String applicantName, String role) {
        if (adminEmails == null || adminEmails.isEmpty()) return;
        Context ctx = new Context(new Locale("tr"));
        ctx.setVariable("applicantName", applicantName);
        ctx.setVariable("role", role);
        for (String adminEmail : adminEmails) {
            send(adminEmail, "WellCalm - Yeni Uzman Başvurusu: " + applicantName, "email/admin-notification", ctx);
        }
    }

    public void sendExpertApproved(String toEmail, String name, String temporaryPassword) {
        Context ctx = new Context(new Locale("tr"));
        ctx.setVariable("name", name);
        ctx.setVariable("temporaryPassword", temporaryPassword);
        ctx.setVariable("loginLink", baseUrl + "/auth/login");
        send(toEmail, "WellCalm - Başvurunuz Onaylandı!", "email/expert-approved", ctx);
    }

    public void sendAppointmentConfirmation(String toEmail, String patientName,
                                             String expertName, String appointmentTime, String roomId) {
        Context ctx = new Context(new Locale("tr"));
        ctx.setVariable("patientName", patientName);
        ctx.setVariable("expertName", expertName);
        ctx.setVariable("appointmentTime", appointmentTime);
        ctx.setVariable("roomId", roomId);
        send(toEmail, "WellCalm - Randevunuz Oluşturuldu", "email/appointment-confirmation", ctx);
    }

    public void sendAppointmentApproved(String toEmail, String patientName,
                                         String expertName, String appointmentTime, String roomId) {
        Context ctx = new Context(new Locale("tr"));
        ctx.setVariable("patientName", patientName);
        ctx.setVariable("expertName", expertName);
        ctx.setVariable("appointmentTime", appointmentTime);
        ctx.setVariable("roomId", roomId);
        send(toEmail, "WellCalm - Randevunuz Onaylandı", "email/appointment-approved", ctx);
    }

    public void sendAppointmentRejected(String toEmail, String patientName,
                                         String expertName, String reason) {
        Context ctx = new Context(new Locale("tr"));
        ctx.setVariable("patientName", patientName);
        ctx.setVariable("expertName", expertName);
        ctx.setVariable("reason", reason != null ? reason : "Belirtilmedi");
        send(toEmail, "WellCalm - Randevu Bildirimi", "email/appointment-rejected", ctx);
    }

    private void send(String to, String subject, String templateName, Context ctx) {
        try {
            String html = templateEngine.process(templateName, ctx);
            MimeMessage mime = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mime, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true);
            mailSender.send(mime);
            log.info("Email sent to={} subject={}", to, subject);
        } catch (Exception e) {
            log.error("Failed to send email to={} subject={}: {}", to, subject, e.getMessage());
        }
    }
}
