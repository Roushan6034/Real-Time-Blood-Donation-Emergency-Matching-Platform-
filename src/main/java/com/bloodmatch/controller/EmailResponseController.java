package com.bloodmatch.controller;

import com.bloodmatch.entity.ResponseStatus;
import com.bloodmatch.service.DonorResponseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public/responses")
@RequiredArgsConstructor
@Slf4j
public class EmailResponseController {

    private final DonorResponseService donorResponseService;

    @GetMapping(value = "/accept", produces = MediaType.TEXT_HTML_VALUE)
    public String acceptEmergency(@RequestParam Long emergencyId, @RequestParam Long donorId) {
        log.info("Public accept hit for emergency {} by donor {}", emergencyId, donorId);
        
        // Return an HTML form asking how many units they can donate
        return "<html>" +
                "<head><style>" +
                "body { font-family: Arial, sans-serif; display: flex; justify-content: center; align-items: center; height: 100vh; background-color: #f4f4f9; margin: 0; }" +
                ".card { background: white; padding: 40px; border-radius: 10px; box-shadow: 0 4px 10px rgba(0,0,0,0.1); text-align: center; max-width: 500px; }" +
                "h1 { color: #d32f2f; font-size: 28px; }" +
                "p { color: #555; font-size: 18px; line-height: 1.5; }" +
                "input[type=number] { padding: 10px; font-size: 16px; width: 100%; box-sizing: border-box; margin-bottom: 20px; }" +
                "button { background-color: #4CAF50; color: white; padding: 12px 20px; border: none; border-radius: 4px; cursor: pointer; font-size: 16px; width: 100%; }" +
                "button:hover { background-color: #45a049; }" +
                "</style></head>" +
                "<body>" +
                "<div class='card'>" +
                "<h1>Thank You for Helping! 🙏</h1>" +
                "<p>How many units of blood can you donate today?</p>" +
                "<form action='/api/public/responses/confirm' method='POST'>" +
                "<input type='hidden' name='emergencyId' value='" + emergencyId + "' />" +
                "<input type='hidden' name='donorId' value='" + donorId + "' />" +
                "<input type='number' name='units' min='1' max='5' value='1' required />" +
                "<button type='submit'>Confirm Donation</button>" +
                "</form>" +
                "</div>" +
                "</body></html>";
    }

    @PostMapping(value = "/confirm", produces = MediaType.TEXT_HTML_VALUE)
    public String confirmEmergency(@RequestParam Long emergencyId, @RequestParam Long donorId, @RequestParam Integer units) {
        log.info("Confirm donation: emergency {}, donor {}, units {}", emergencyId, donorId, units);
        try {
            donorResponseService.respondToEmergency(donorId, emergencyId, ResponseStatus.ACCEPTED, units);
            return generateHtmlResponse("Thank You! 🙏", "You have successfully pledged " + units + " units for this emergency. The hospital has been notified immediately.");
        } catch (IllegalStateException e) {
            if ("FULFILLED".equals(e.getMessage())) {
                return generateHtmlResponse("Requirement Met 🌟", "This emergency has already received enough donors. Thank you so much for your willingness to help!");
            }
            if ("TOO_MANY_UNITS".equals(e.getMessage())) {
                return generateHtmlResponse("Too Many Units", "Thank you, but the hospital does not need that many units for this emergency. Please try donating fewer units.");
            }
            return generateHtmlResponse("Error ❌", "We could not process your response at this time: " + e.getMessage());
        } catch (Exception e) {
            log.error("Failed to process email confirm", e);
            return generateHtmlResponse("Error ❌", "We could not process your response at this time: " + e.getMessage());
        }
    }

    @GetMapping(value = "/reject", produces = MediaType.TEXT_HTML_VALUE)
    public String rejectEmergency(@RequestParam Long emergencyId, @RequestParam Long donorId) {
        log.info("Public reject hit for emergency {} by donor {}", emergencyId, donorId);
        try {
            donorResponseService.respondToEmergency(donorId, emergencyId, ResponseStatus.REJECTED, 0);
            return generateHtmlResponse("Response Recorded", "You have REJECTED this emergency. We will notify other nearby donors.");
        } catch (Exception e) {
            log.error("Failed to process email reject", e);
            return generateHtmlResponse("Error ❌", "We could not process your response at this time: " + e.getMessage());
        }
    }

    private String generateHtmlResponse(String title, String message) {
        return "<html>" +
                "<head><style>" +
                "body { font-family: Arial, sans-serif; display: flex; justify-content: center; align-items: center; height: 100vh; background-color: #f4f4f9; margin: 0; }" +
                ".card { background: white; padding: 40px; border-radius: 10px; box-shadow: 0 4px 10px rgba(0,0,0,0.1); text-align: center; max-width: 500px; }" +
                "h1 { color: #d32f2f; font-size: 28px; }" +
                "p { color: #555; font-size: 18px; line-height: 1.5; }" +
                "</style></head>" +
                "<body>" +
                "<div class='card'>" +
                "<h1>" + title + "</h1>" +
                "<p>" + message + "</p>" +
                "</div>" +
                "</body>" +
                "</html>";
    }
}
