package com.recruiters.whatsapp.WhatsappMessanger.model;


import java.util.Map;

public class ContactMessage {
    private String phoneNumber;
    private Map<String, String> variables; // dynamic placeholders like name, company, etc.

    public ContactMessage() {}

    public ContactMessage(String phoneNumber, Map<String, String> variables) {
        this.phoneNumber = phoneNumber;
        this.variables = variables;
    }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public Map<String, String> getVariables() { return variables; }
    public void setVariables(Map<String, String> variables) { this.variables = variables; }
}
