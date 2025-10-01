# Recruiter WhatsApp Automation

A backend system built with **Java**, **Spring Boot**, and **Selenium WebDriver** to automate sending personalized WhatsApp messages to recruiters. Designed to save time, prevent spam detection, and handle bulk outreach efficiently.

---

## Features

- **Automated Messaging:** Send personalized WhatsApp messages to recruiters automatically.
- **Excel Integration:** Upload an Excel sheet containing recruiter contacts and message templates for bulk messaging.
- **Anti-Spam Measures:** Randomized pauses between messages to mimic human behavior and prevent spam detection.
- **Concurrency Handling:** Uses multithreading to send messages efficiently while maintaining order and reliability.
- **Logging & Tracking:** Tracks message delivery status and logs all sent messages for auditing.

---

## Tech Stack

- **Backend:** Java, Spring Boot
- **Automation:** Selenium WebDriver
- **Data Input:** Excel files (.xlsx)
- **Concurrency:** Java Threads
- **Database (optional):** Can use MySQL or any DB to store logs

---

## How It Works

1. **Upload Excel Sheet**  
   The sheet should contain columns for recruiter contacts (phone numbers) and message templates.

2. **Send Messages**  
   The backend reads each row and sends the message via WhatsApp Web using Selenium.  

3. **Randomized Delay**  
   Introduces a random pause between messages to prevent spam detection by WhatsApp.

4. **Logging**  
   Logs the message, recipient, timestamp, and status (sent/failure) for tracking.

---

## Installation

1. Clone the repository:
git clone https://github.com/ansh1119/Whatsapp-Bulk-Message.git
cd Whatsapp-Bulk-Message

2. Build the project with Maven:
mvn clean install


3. Run the Spring Boot application:
mvn spring-boot:run


git clone https://github.com/yourusername/WhatsappAutomation.git
cd WhatsappAutomation
