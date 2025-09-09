package com.recruiters.whatsapp.WhatsappMessanger.service;


import com.recruiters.whatsapp.WhatsappMessanger.model.ContactMessage;
import org.springframework.stereotype.Service;

@Service
public class TemplateProcessorService {

    public String generateMessage(String template, ContactMessage contact) {
        String message = template;

        for (var entry : contact.getVariables().entrySet()) {
            String placeholder = "{" + entry.getKey() + "}";
//            System.out.println("Replacing " + placeholder + " with " + entry.getValue());
            message = message.replace(placeholder, entry.getValue()); // literal replace
        }

        System.out.println("Final message: " + message);
        return message;
    }
}
