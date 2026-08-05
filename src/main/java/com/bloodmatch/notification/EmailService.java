package com.bloodmatch.notification;

import com.bloodmatch.dto.request.EmergencyEvent;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendEmergencyEmail(EmergencyEvent event) {
        if (event.getDonorEmail() == null || event.getDonorEmail().isEmpty()) {
            log.warn("Donor email is missing. Cannot send email for emergency {}", event.getEmergencyId());
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom("emergencies@bloodmatch.com");
            helper.setTo(event.getDonorEmail());
            helper.setSubject("🚨 URGENT: Blood Donation Needed Immediately!");

            String acceptUrl = "http://localhost:8082/api/public/responses/accept?emergencyId=" + event.getEmergencyId() + "&donorId=" + event.getDonorId();
            String rejectUrl = "http://localhost:8082/api/public/responses/reject?emergencyId=" + event.getEmergencyId() + "&donorId=" + event.getDonorId();

            String htmlContent = String.format(
                    "<html>" +
                    "<body style='font-family: Arial, sans-serif; background-color: #f4f4f9; padding: 20px;'>" +
                    "<div style='background-color: #ffffff; padding: 30px; border-radius: 10px; max-width: 500px; margin: 0 auto; box-shadow: 0 4px 8px rgba(0,0,0,0.1);'>" +
                    "<h2 style='color: #d32f2f; text-align: center;'>URGENT: Blood Match Found!</h2>" +
                    "<p style='font-size: 16px; color: #333;'>Hello <b>%s</b>,</p>" +
                    "<p style='font-size: 16px; color: #333;'><b>%s</b> needs <b>%s</b> blood immediately.</p>" +
                    "<p style='font-size: 16px; color: #333;'>You are only <b>%.2f km</b> away.</p>" +
                    "<br>" +
                    "<p style='font-size: 16px; color: #333; text-align: center;'>Please click a button below to respond:</p>" +
                    "<div style='text-align: center; margin-top: 20px;'>" +
                    "<a href='%s' style='background-color: #4CAF50; color: white; padding: 12px 24px; text-decoration: none; border-radius: 5px; font-weight: bold; margin-right: 15px; display: inline-block;'>ACCEPT REQUEST</a>" +
                    "<a href='%s' style='background-color: #f44336; color: white; padding: 12px 24px; text-decoration: none; border-radius: 5px; font-weight: bold; display: inline-block;'>REJECT</a>" +
                    "</div>" +
                    "<p style='font-size: 14px; color: #888; text-align: center; margin-top: 30px;'>Thank you for saving lives!</p>" +
                    "</div>" +
                    "</body>" +
                    "</html>",
                    event.getDonorName(),
                    event.getHospitalName(),
                    event.getRequiredBloodGroup(),
                    event.getDistanceKm(),
                    acceptUrl,
                    rejectUrl
            );

            helper.setText(htmlContent, true);

            log.info("Sending emergency email to {}", event.getDonorEmail());
            mailSender.send(message);
            log.info("Email sent successfully!");

        } catch (MessagingException e) {
            log.error("Failed to send email to {}", event.getDonorEmail(), e);
        }
    }
}
