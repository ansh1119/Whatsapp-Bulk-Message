package com.recruiters.whatsapp.WhatsappMessanger.controller;

import com.recruiters.whatsapp.WhatsappMessanger.model.ContactMessage;
import com.recruiters.whatsapp.WhatsappMessanger.service.ExcelReaderService;
import com.recruiters.whatsapp.WhatsappMessanger.service.TemplateProcessorService;
import com.recruiters.whatsapp.WhatsappMessanger.service.WhatsappAutomationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/upload")
public class UploadController {

    @Autowired
    private ExcelReaderService excelReaderService;

    @Autowired
    private TemplateProcessorService templateProcessorService;

    @Autowired
    private WhatsappAutomationService whatsappService;

    @PostMapping("/sheet")
    public ResponseEntity<List<String>> uploadSheet(
            @RequestParam("file") MultipartFile file,
            @RequestParam("template") String template) {

        try {
            // Save uploaded file temporarily
            File convFile = new File(System.getProperty("java.io.tmpdir"), file.getOriginalFilename());
            try (FileOutputStream fos = new FileOutputStream(convFile)) {
                fos.write(file.getBytes());
            }

            // Read contacts
            List<ContactMessage> contacts;
            if (file.getOriginalFilename().toLowerCase().endsWith(".csv")) {
                contacts = excelReaderService.readFromCsv(convFile);
            } else {
                contacts = excelReaderService.readFromExcel(convFile);
            }

            // Generate personalized messages
            List<String> messages = new ArrayList<>();
            for (ContactMessage contact : contacts) {
                String msg = templateProcessorService.generateMessage(template, contact);
                messages.add(contact.getPhoneNumber() + " → " + msg);
            }

            return ResponseEntity.ok(messages);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(List.of("Error: " + e.getMessage()));
        }
    }



    @PostMapping("/send")
    public ResponseEntity<String> sendMessages(@RequestBody List<String> messages) {
        try {
            whatsappService.sendMessages(messages);
            return ResponseEntity.ok("Messages sent!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

}
