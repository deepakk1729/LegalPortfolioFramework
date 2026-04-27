package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Function;

public abstract class BaseProfilePage {

    public final WebDriver driver;
    public final WebDriverWait wait;

    // Locators

    private final By requestIdField = By.xpath("//*[@id='navbar1']/div[1]/form/input");

    private final By unassignedTab = By.xpath("//nav//button[contains(normalize-space(),'Unassigned')]");
    private final By allocatedTab = By.xpath("//nav//button[contains(normalize-space(),'Allocated')]");
    private final By acceptedTab = By.xpath("//nav//button[normalize-space()='Accepted']");
    private final By closedTab = By.xpath("//nav//button[normalize-space()='Closed']");

    private final By priorityHeader = By.xpath("//table//th[normalize-space()='Priority']");
    private final By firstRequestRow = By.xpath("//table//tbody/tr[1]");
    private final By dateHeader = By.xpath("//table//th[normalize-space()='Date']");


    //    private final By requesterNameLink = By.xpath("//*[@id='root']//form//div[4]//a");
    private final By editButton = By.xpath("//div[contains(@class,'btn-group')]//button[normalize-space()='Edit']");
    private final By requesterName = By.id("requesterName");
    private final By requesterEmail = By.id("requesterEmail");
    private final By regionDropdown = By.id("location");
    private final By typeDropdown = By.id("type");
    private final By languageDropdown = By.id("language");
    private final By subjectField = By.id("subject");
    private final By priorityDropdown = By.id("priority");
    private final By assigneeDropdown = By.id("assignee");


    private final By saveButton = By.xpath("//*[@id='root']//div[2]/div/button[1]");
    private final By cancelButton = By.xpath("//*[@id='root']//div[2]/div/button[2]");
    private final By acceptButton = By.xpath("//button[normalize-space()='Accept']");
    private final By declineButton = By.xpath("//button[normalize-space()='Decline']");
    private final By closeRequestButton = By.xpath("//*[@id='root']//div[2]/div[2]/button[2]");


    public BaseProfilePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void searchRequestId(String requestId) {

        // fill the input with id and press enter
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(requestIdField)).clear();
            wait.until(ExpectedConditions.visibilityOfElementLocated(requestIdField)).sendKeys(requestId, Keys.ENTER);
        } catch (TimeoutException e) {
            throw new RuntimeException("Request ID field not visible", e);
        }
    }

    public String getLoggedInUserRole() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        WebElement roleElement = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//div[contains(@class,'nav-item') and contains(@class,'_hamburgerLinks')]")
                )
        );

        String roleText = roleElement.getText().trim();

        if (roleText.contains("(Admin)")) {
            return "Admin";
        } else if (roleText.contains("(Allocator)")) {
            return "Allocator";
        } else if (roleText.contains("(Legal Team Member)")) {
            return "Attorney";
        } else {
            return "Unknown";
        }
    }

    public boolean validateTopMostRequest(String subject, String type, String requester, LocalDate sendDate) {

        String firstRowSubject = driver.findElement(By.xpath(
                ".//td[count(//th[normalize-space()='Subject']/preceding-sibling::th) + 1]"
        )).getText().trim();

        String firstRowType = driver.findElement(By.xpath(
                ".//td[count(//th[normalize-space()='Type']/preceding-sibling::th) + 1]"
        )).getText().trim();

        String firstRowRequester = driver.findElement(By.xpath(
                ".//td[count(//th[normalize-space()='Requester']/preceding-sibling::th) + 1]"
        )).getText().trim();

        String firstRowDate = driver.findElement(By.xpath(
                ".//td[count(//th[normalize-space()='Date']/preceding-sibling::th) + 1]"
        )).getText().trim();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy");
        LocalDate parsedDate = LocalDate.parse(firstRowDate, formatter);

        boolean match = subject.equals(firstRowSubject)
                && type.equals(firstRowType)
                && requester.equalsIgnoreCase(firstRowRequester)
                && parsedDate.equals(sendDate);

        if (match) {
            String requestId = driver.findElement(By.xpath(
                    ".//td[count(//th[normalize-space()='Request ID']/preceding-sibling::th) + 1]"
            )).getText();

            System.out.println("Request ID: " + requestId);
        }

        return match;
    }

    public void handleNoRecordsModal() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(3));

            // Wait for modal text
            WebElement modalText = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.xpath("//div[contains(@class,'modal-content')]//*[text()='No records found']")
                    )
            );
            System.out.println(modalText.getText());

            // Click the Close button
            WebElement closeBtn = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.xpath("//div[contains(@class,'modal-content')]//button[text()='Close']")
                    )
            );
            closeBtn.click();


        } catch (TimeoutException e) {
            System.out.println("Record found for the given Request ID, proceeding further.");
        }
    }


    public void openUnassignedTab() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(unassignedTab)).click();
        } catch (TimeoutException e) {
            throw new RuntimeException("Unable to open Unassigned tab", e);
        }
    }

    public void openAllocatedTab() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(allocatedTab)).click();
        } catch (TimeoutException e) {
            throw new RuntimeException("Unable to open Allocated tab", e);
        }
    }

    public void openAcceptedTab() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(acceptedTab)).click();
        } catch (TimeoutException e) {
            throw new RuntimeException("Unable to open Accepted tab", e);
        }
    }

    public void openClosedTab() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(closedTab)).click();
        } catch (TimeoutException e) {
            throw new RuntimeException("Unable to open Closed tab", e);
        }
    }

    public void sortByPriorityAsc() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(priorityHeader)).click();
        } catch (TimeoutException e) {
            throw new RuntimeException("Unable to sort by Priority column", e);
        }
    }

    public void sortByDateDesc() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(dateHeader)).click();
        } catch (TimeoutException e) {
            throw new RuntimeException("Unable to sort by Date column", e);
        }
    }

    public void openFirstRequest() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(firstRequestRow)).click();
        } catch (TimeoutException e) {
            throw new RuntimeException("Unable to open first request row", e);
        }
    }

    public void clickEdit() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(editButton)).click();
        } catch (TimeoutException e) {
            throw new RuntimeException("Edit button not clickable", e);
        }
    }

    public void enterRequesterName(String name) {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(requesterName)).clear();
            wait.until(ExpectedConditions.visibilityOfElementLocated(requesterName)).sendKeys(name);
        } catch (TimeoutException e) {
            throw new RuntimeException("Requester Name field not visible", e);
        }
    }

    public void enterRequesterEmail(String email) {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(requesterEmail)).clear();
            wait.until(ExpectedConditions.visibilityOfElementLocated(requesterEmail)).sendKeys(email);
        } catch (TimeoutException e) {
            throw new RuntimeException("Requester Email field not visible", e);
        }
    }

    public void selectRequesterRegion(String region) {
        try {
            new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(regionDropdown)))
                    .selectByVisibleText(region);
        } catch (NoSuchElementException | TimeoutException e) {
            throw new RuntimeException("Region dropdown selection failed: " + region, e);
        }
    }

    public void selectRequesterType(String type) {
        try {
            new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(typeDropdown)))
                    .selectByVisibleText(type);
        } catch (NoSuchElementException | TimeoutException e) {
            throw new RuntimeException("Type dropdown selection failed: " + type, e);
        }
    }

    public void selectRequesterLanguage(String language) {
        try {
            new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(languageDropdown)))
                    .selectByVisibleText(language);
        } catch (NoSuchElementException | TimeoutException e) {
            throw new RuntimeException("Language dropdown selection failed: " + language, e);
        }
    }

    public void enterRequesterSubject(String subject) {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(subjectField)).clear();
            wait.until(ExpectedConditions.visibilityOfElementLocated(subjectField)).sendKeys(subject);
        } catch (TimeoutException e) {
            throw new RuntimeException("Subject field not visible", e);
        }
    }

    public void selectRequesterPriority(String priority) {
        try {
            new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(priorityDropdown)))
                    .selectByVisibleText(priority);
        } catch (NoSuchElementException | TimeoutException e) {
            throw new RuntimeException("Priority dropdown selection failed: " + priority, e);
        }
    }

    public boolean isAssigneeDisabled(){
        try {

            WebElement valueDiv = driver.findElement(By.xpath("//div[text()='Assignee']/following-sibling::div"));

            return valueDiv.getTagName().equals("div");

        } catch (NoSuchElementException e) {
            throw new RuntimeException("Assignee field not found");
        }
    }

    public void changeAssignee(String assignee) {

        try {
            By assigneeOption = By.xpath("//div[contains(@class,'option') and normalize-space()='" + assignee + "']");

            wait.until(ExpectedConditions.elementToBeClickable(assigneeDropdown)).click();
            wait.until(ExpectedConditions.elementToBeClickable(assigneeOption)).click();

            if(assignee.equals("Auto-Assign")){
                // Wait for modal text
                WebElement modalText = wait.until(
                        ExpectedConditions.visibilityOfElementLocated(
                                By.xpath("//div[contains(@class,'modal-content')]//*[text()='Auto-Assignment Confirmation']")
                        )
                );

                // Click the confirm button
                WebElement confirmBtn = wait.until(
                        ExpectedConditions.elementToBeClickable(
                                By.xpath("//div[contains(@class,'modal-content')]//button[text()='Confirm']")
                        )
                );
                confirmBtn.click();
            }
        } catch (TimeoutException e) {
            throw new RuntimeException("Failed to change assignee", e);
        }
    }

    public void saveChanges() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(saveButton)).click();
        } catch (TimeoutException e) {
            throw new RuntimeException("Save button not clickable", e);
        }
    }

    public void cancelChanges() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(cancelButton)).click();
        } catch (TimeoutException e) {
            throw new RuntimeException("Cancel button not clickable", e);
        }
    }

    public void acceptRequest() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(acceptButton)).click();
        } catch (TimeoutException e) {
            throw new RuntimeException("Accept button not clickable", e);
        }
    }

    public void declineRequest() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(declineButton)).click();

            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[contains(@class,'modal-content')]")
            ));

            By modalDeclineButton = By.xpath("//div[contains(@class,'modal-content')]//button[contains(@class,'btn-primary') and normalize-space()='Decline']");
            wait.until(ExpectedConditions.elementToBeClickable(modalDeclineButton)).click();

        } catch (TimeoutException e) {
            throw new RuntimeException("Decline button not clickable", e);
        }
    }

    public void closeRequest() {
        try {
//            By modalTitle = By.xpath("//div[contains(text(),'Close Confirmation')]");
//            By confirmCancelButton = By.xpath("//div[.//div[text()='Close Confirmation']]//button[normalize-space()='Cancel']");
//            By confirmCloseButton = By.xpath("//div[.//div[text()='Close Confirmation']]//button[normalize-space()='Close']");

            wait.until(ExpectedConditions.elementToBeClickable(closeRequestButton)).click();

        } catch (TimeoutException e) {
            throw new RuntimeException("Close Request button not clickable", e);
        }
    }

    public void replyBackToRequest(String message, List<String> ccList){
        try {

            // Click Reply button
            WebElement replyBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[@data-testid='reply-button']")
            ));
            replyBtn.click();

            // Add CC (if applicable)
            if (ccList != null && !ccList.isEmpty()) {
                WebElement ccInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//input[@data-testid='cc-recipients-input']")
                ));
                ccInput.click();

                // clear existing CC's (if present)
                ccInput.sendKeys(Keys.CONTROL + "a");
                ccInput.sendKeys(Keys.DELETE);

                // Join emails with comma
                String ccEmails = String.join(", ", ccList);
                ccInput.sendKeys(ccEmails);
            }

            // Wait for editor and enter message
            WebElement textArea = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[@contenteditable='true' and @role='textbox']")
            ));
            textArea.click();

            Actions actions = new Actions(driver);
            actions.sendKeys(textArea, message).perform();

            // Click Send button
            WebElement sendBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[contains(text(),'Send')]")
            ));
            sendBtn.click();

            // Wait for 3 seconds
            Thread.sleep(3000);


        } catch (TimeoutException | InterruptedException e) {
            throw new RuntimeException("Couldn't reply To The Request", e);
        }
    }

    public void refreshPage() {
        driver.navigate().refresh();
    }

    public void goBackToDashboard() {
        driver.navigate().back();
    }

    public void logOut() {
        try {
            WebElement logoutBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[normalize-space()='Logout']")
            ));
            logoutBtn.click();
            System.out.println("Successfully Logged Out from AdminPortal.");

        } catch (TimeoutException e) {
            throw new RuntimeException("Unable to LogOut", e);
        }
    }

    public void logIn() {
        try {
            WebElement loginBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[normalize-space()='Log in']")
            ));
            loginBtn.click();

        } catch (TimeoutException e) {
            throw new RuntimeException("Unable to LogIn", e);
        }
    }

    public void navigateToContactSupport(){
        try {
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[normalize-space()='Contact Support']"))).click();

        } catch (TimeoutException e) {
            throw new RuntimeException("Failed to navigate to contact support link", e);
        }
    }
}
