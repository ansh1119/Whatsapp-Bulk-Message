package com.recruiters.whatsapp.WhatsappMessanger.service;

import com.opencsv.CSVReader;
import com.recruiters.whatsapp.WhatsappMessanger.model.ContactMessage;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

@Service
public class ExcelReaderService {

    // For CSV
    public List<ContactMessage> readFromCsv(File file) throws Exception {
        List<ContactMessage> contacts = new ArrayList<>();
        try (CSVReader reader = new CSVReader(new FileReader(file))) {
            String[] headers = reader.readNext(); // first row = headers
            String[] line;

            while ((line = reader.readNext()) != null) {
                String phone = line[0].trim();
                Map<String, String> vars = new HashMap<>();

                for (int i = 1; i < headers.length; i++) {
                    if (i < line.length) {
                        vars.put(headers[i].trim(), line[i].trim());
                    } else {
                        vars.put(headers[i].trim(), "");
                    }
                }
                contacts.add(new ContactMessage(phone, vars));
            }
        }
        return contacts;
    }

    // For Excel
    public List<ContactMessage> readFromExcel(File file) throws IOException {
        List<ContactMessage> contacts = new ArrayList<>();
        Workbook workbook = WorkbookFactory.create(file);
        Sheet sheet = workbook.getSheetAt(0);

        Iterator<Row> rowIterator = sheet.iterator();
        Row headerRow = rowIterator.next();

        List<String> headers = new ArrayList<>();
        for (Cell cell : headerRow) {
            headers.add(cell.toString().trim());
        }

        while (rowIterator.hasNext()) {
            Row row = rowIterator.next();
            String phone = row.getCell(0).toString().trim();
            Map<String, String> vars = new HashMap<>();

            for (int i = 1; i < headers.size(); i++) {
                Cell cell = row.getCell(i);
                vars.put(headers.get(i), cell != null ? cell.toString().trim() : "");
            }
            contacts.add(new ContactMessage(phone, vars));
        }
        workbook.close();
        return contacts;
    }
}

