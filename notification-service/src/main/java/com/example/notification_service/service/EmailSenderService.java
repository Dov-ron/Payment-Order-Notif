package com.example.notification_service.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EmailSenderService {
    public void send(String to, String subject, String body) {
        log.info("====== EMAIL NOTIFICATION ======");
        log.info("To      : {}", to);
        log.info("Subject : {}", subject);
        log.info("Body    :\n{}", body);
        log.info("================================");
    }
}
