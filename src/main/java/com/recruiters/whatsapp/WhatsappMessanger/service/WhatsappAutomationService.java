package com.recruiters.whatsapp.WhatsappMessanger.service;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class WhatsappAutomationService {

    private WebDriver driver;
    private static final String CHROME_PROFILE_DIR = "C:\\Users\\anshs\\selenium-profile";

    /**
     * Start WhatsApp Web with persistent Chrome profile
     */
    public void startWhatsApp() {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("user-data-dir=" + CHROME_PROFILE_DIR);
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");

        driver = new ChromeDriver(options);
        driver.get("https://web.whatsapp.com/");
        System.out.println("WhatsApp Web opened. Scan QR code if needed.");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));
        try {
            wait.until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[@role='textbox']")),
                    ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[@contenteditable='true']"))
            ));
        } catch (Exception e) {
            System.out.println("Waiting for WhatsApp Web login. Scan QR code manually if needed.");
        }
        System.out.println("WhatsApp Web ready!");
    }

    /**
     * Normalize message (preserve emojis + line breaks)
     */
    private String cleanMessage(String message) {
        if (message == null) return "";
        return message.replace("\r\n", "\n"); // normalize line breaks
    }

    /**
     * Send message using JavaScript (fallback)
     */
    private boolean sendMessageViaJS(String message) {
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            String script =
                    "var box = document.querySelector('footer div[contenteditable=\"true\"][data-tab=\"10\"]');" +
                            "if(box){ box.innerHTML = arguments[0].replace(/\\n/g,'<br>'); " +
                            "var evt = new InputEvent('input', {bubbles:true}); box.dispatchEvent(evt); return true; } else return false;";
            Boolean ok = (Boolean) js.executeScript(script, message);
            if (ok) {
                driver.switchTo().activeElement().sendKeys(Keys.ENTER);
                return true;
            }
            return false;
        } catch (Exception e) {
            System.out.println("JS send failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Send a list of messages in the format: "phoneNumber → message"
     */
    public void sendMessages(List<String> messages) {
        if (driver == null) startWhatsApp();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

        for (String msgWithPhone : messages) {
            try {
                String[] parts = msgWithPhone.split("→");
                if (parts.length < 2) {
                    System.out.println("Invalid format for message: " + msgWithPhone + ", skipping.");
                    continue;
                }

                String phone = parts[0].trim();
                String originalMessage = parts[1].trim();

                driver.get("https://web.whatsapp.com/send?phone=" + phone);

                // Wait for chat box to appear
                WebElement messageBox = wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//footer//div[@contenteditable='true' and @data-tab='10']")));

                // Check for invalid number
                List<WebElement> invalidNumberElements = driver.findElements(
                        By.xpath("//*[contains(text(),'Phone number shared via URL is invalid')]"));
                if (!invalidNumberElements.isEmpty()) {
                    System.out.println("Invalid number: " + phone + ", skipping.");
                    continue;
                }

                String cleanedMessage = cleanMessage(originalMessage);
                boolean sent = false;

                // === 1. Try normal typing ===
                try {
                    messageBox.click();
                    sendTextSafely(messageBox, cleanedMessage);
                    messageBox.sendKeys(Keys.ENTER);
                    System.out.println("Message sent to: " + phone + " (normal typing)");
                    sent = true;
                } catch (Exception e1) {
                    System.out.println("Normal typing failed for " + phone + ": " + e1.getMessage());
                }

                // === 2. Try JavaScript if normal typing failed ===
                if (!sent) {
                    if (sendMessageViaJS(cleanedMessage)) {
                        System.out.println("Message sent to: " + phone + " (JavaScript)");
                        sent = true;
                    }
                }

                // === 3. Try Clipboard paste if still not sent ===
                if (!sent) {
                    sendMessageViaClipboard(phone, cleanedMessage);
                    sent = true;
                }

                if (!sent) {
                    System.out.println("❌ Failed to send message to: " + phone);
                }

                int delay = ThreadLocalRandom.current().nextInt(10, 41);
                System.out.println("Waiting " + delay + " seconds before next message...");
                Thread.sleep(delay * 1000L); // delay to avoid rate limiting

            } catch (Exception e) {
                System.out.println("Failed to process: " + msgWithPhone + " | Error: " + e.getMessage());
            }
        }
    }

    /**
     * Send text safely (multi-line + emoji support)
     */
    private void sendTextSafely(WebElement element, String text) {
        try {
            String[] lines = text.split("\n");
            for (int i = 0; i < lines.length; i++) {
                element.sendKeys(lines[i]);
                if (i < lines.length - 1) {
                    element.sendKeys(Keys.SHIFT, Keys.ENTER); // newline
                }
            }
        } catch (Exception e) {
            System.out.println("Direct send failed, sending char by char...");
            for (int i = 0; i < text.length(); i++) {
                try {
                    element.sendKeys(String.valueOf(text.charAt(i)));
                    Thread.sleep(5);
                } catch (Exception ignored) {}
            }
        }
    }

    /**
     * Alternative method using system clipboard
     */
    public void sendMessageViaClipboard(String phone, String message) {
        try {
            StringSelection selection = new StringSelection(message);
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);

            WebElement box = new WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(ExpectedConditions.visibilityOfElementLocated(
                            By.xpath("//footer//div[@contenteditable='true' and @data-tab='10']")));
            box.click();
            box.sendKeys(Keys.CONTROL, "v"); // paste
            Thread.sleep(500);
            box.sendKeys(Keys.ENTER);

            System.out.println("Message sent via clipboard to " + phone);
        } catch (Exception e) {
            System.out.println("Clipboard send failed: " + e.getMessage());
        }
    }

    /**
     * Send an attachment (image/document)
     */
    public void sendAttachment(String phone, String filePath) {
        try {
            driver.get("https://web.whatsapp.com/send?phone=" + phone);
            Thread.sleep(5000);

            // Click the attachment button
            WebElement attachBtn = new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.elementToBeClickable(By.cssSelector("span[data-icon='clip']")));
            attachBtn.click();
            Thread.sleep(1000);

            // Upload file
            WebElement fileInput = driver.findElement(By.cssSelector("input[type='file']"));
            fileInput.sendKeys(filePath); // absolute path

            // Wait for preview and click send
            WebElement sendBtn = new WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(ExpectedConditions.elementToBeClickable(By.cssSelector("span[data-icon='send']")));
            sendBtn.click();

            System.out.println("File sent to: " + phone);
        } catch (Exception e) {
            System.out.println("Failed to send file: " + e.getMessage());
        }
    }

    /**
     * Close browser session
     */
    public void close() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}
