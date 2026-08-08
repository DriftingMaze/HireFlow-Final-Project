package com.hireflow.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.hireflow.dto.ContactDTO;
import com.hireflow.exceptions.ApiException;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ContactService {

    @Autowired
    private EmailService emailService;

    public String submit(ContactDTO.Request dto) {
        boolean sent = emailService.sendContactMessage(
                dto.getFullName().trim(), dto.getEmail().trim(), dto.getSubject().trim(), dto.getMessage().trim());

        if (!sent) {
            log.error("Contact form email failed to send for {}", dto.getEmail());
            throw new ApiException("Your message could not be sent right now. Please try again later.",
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }

        return "Thank you! Your message has been sent.";
    }
}
