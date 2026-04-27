package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;



public class AdminPage extends BaseProfilePage{

    // navigate to admin portal
    private final By adminPortalLink = By.xpath("//a[normalize-space()='Admin Portal']");

    private final By allocationGroupLink = By.xpath("//a[normalize-space()='Allocation Groups']");
    private final By createNewAllocationGroupLink = By.xpath("//button[normalize-space()='Create a new distribution list group']");

    private final By legalTeamMembersLink = By.xpath("//a[normalize-space()='Legal Team Members']");
    private final By addNewLegalTeamMemberLink = By.xpath("//button[normalize-space()='Add a new legal team member']");
    private final By emailTemplatesLink = By.xpath("//a[normalize-space()='Email Templates']");
    private final By searchInput = By.xpath("//input[@placeholder='Search']");

    // new allocation group row fields
    private final By groupNameInput = By.xpath("(//input[@id='groupName'])[last()]");
    private final By groupManagerInput = By.xpath("(//div[@id='groupManager']//input)[last()]");
    private final By requestTypeInput = By.xpath("//div[@id='requestType']//input");
    private final By saveButton = By.xpath("(//button[@data-testid='submit-button'])[last()]");
    private final By cancelButton = By.xpath("(//button[.//path[contains(@d,'M14 3.61143')]])[last()]");

    // new legal members form fields
    private final By statusInput = By.xpath("//input[@id='active']");
    private final By hrIdInput = By.xpath("//input[@id='hrId']");
    private final By firstNameInput = By.xpath("//input[@id='firstname']");
    private final By lastNameInput = By.xpath("//input[@id='lastname']");
    private final By emailInput = By.xpath("//input[@id='email']");
    private final By lineManagerInput = By.xpath("//div[@id='linemanager']");
    private final By regionInput = By.xpath("//div[@id='region']");
    private final By bcgOfficeInput = By.xpath("//div[@id='bcgOffice']");
    private final By languagesInput = By.xpath("//div[@id='languages']");
    private final By allocationGroupsInput = By.xpath("//div[@id='allocationgroups']");


    // New Request Creation
    private final By newRequestLink = By.xpath("//a[normalize-space()='NEW REQUEST']");
    private final By descriptionField = By.id("description");
    private final By submitButton = By.xpath("//button[normalize-space()='Submit']");


    public AdminPage(WebDriver driver){
        super(driver);
    }

    public void openAdminPortal() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(adminPortalLink)).click();
        } catch (TimeoutException e) {
            throw new RuntimeException("AdminPortal link not clickable", e);
        }
    }

    public void openAllocationGroup(){
        try {
            wait.until(ExpectedConditions.elementToBeClickable(allocationGroupLink)).click();
        } catch (TimeoutException e) {
            throw new RuntimeException("Allocation Group link not clickable", e);
        }
    }

    public void openLegalTeamMember(){
        try {
            wait.until(ExpectedConditions.elementToBeClickable(legalTeamMembersLink)).click();
        } catch (TimeoutException e) {
            throw new RuntimeException("Legal Team Members link not clickable", e);
        }
    }

    public void openEmailTemplates(){
        try {
            wait.until(ExpectedConditions.elementToBeClickable(emailTemplatesLink)).click();
        } catch (TimeoutException e) {
            throw new RuntimeException("email templates link not clickable", e);
        }
    }

    public void listAllLegalTeamMembersWithStatus(){
        try {

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

            while (true) {

                // Wait for table rows to load
                List<WebElement> rows = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
                        By.xpath("//table//tbody//tr")
                ));

                // store first row name BEFORE clicking next
                String firstRowName = rows.get(0).findElement(By.xpath("./td[4]")).getText();

                System.out.println(firstRowName);

                // Loop through rows
                for (WebElement row : rows) {

                    // Name
                    String name = row.findElement(By.xpath("./td[4]")).getText().trim();

                    // Status
                    WebElement toggle = wait.until(driver ->
                            row.findElement(By.xpath(".//input[@type='checkbox']"))
                    );

                    if (toggle != null) {
                        boolean isActive = toggle.isSelected();
                        System.out.println(name + " --> " + (isActive ? "ACTIVE" : "DISABLED"));
                    } else {
                        System.out.println(name + " --> CHECKBOX NOT FOUND");
                    }
                }

                // Handle pagination
                try {
                    WebElement nextBtn = driver.findElement(By.xpath("//button[contains(@class,'next')]"));

                    // Check if disabled
                    if (!nextBtn.isEnabled() || nextBtn.getAttribute("class").contains("disabled")) {
                        break; // last page
                    }

                    // Click next
                    nextBtn.click();

                    By firstRowLocator = By.xpath("(//table//tbody//tr)[1]/td[4]");

                    // Wait for element to be visible first
                    WebElement firstCell = wait.until(
                            ExpectedConditions.visibilityOfElementLocated(firstRowLocator)
                    );

                    // Wait until text is:
                    // 1. Not empty
                    // 2. Not equal to previous page
                    wait.until(driver -> {
                        String newText = firstCell.getText().trim();
                        return !newText.isEmpty() && !newText.equals(firstRowName);
                    });



                } catch (NoSuchElementException e) {
                    break; // no next button → exit
                }

            }
        } catch (TimeoutException e) {
            throw new RuntimeException("Failed to fetch legal team members", e);
        }
    }

    public void searchLegalTeamMember(String hrID){
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

            WebElement searchBox = wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput));

            searchBox.clear();
            searchBox.sendKeys(hrID);
            searchBox.sendKeys(Keys.ENTER);

            // extract topmost row
            wait.until(ExpectedConditions.textToBePresentInElementLocated(
                    By.xpath("(//table//tbody//tr)[1]/td[2]"),
                    hrID
            ));

            WebElement firstRow = driver.findElement(By.xpath("(//table//tbody//tr)[1]"));
            WebElement nameCell = firstRow.findElement(By.xpath("./td[4]"));
            System.out.println(nameCell.getText().trim());

        } catch (TimeoutException e) {
            throw new RuntimeException("Searching legal team member failed", e);
        }
    }

    public void editEmailTemplate(String newTemplate){
        try {
            // click on edit button
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Edit']"))).click();

            // enter new template in the text-area
            WebElement editorElement = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.cssSelector("div[contenteditable='true']")
                    )
            );
            editorElement.click();

            editorElement.sendKeys(Keys.CONTROL + "a");
            editorElement.sendKeys(Keys.BACK_SPACE);

            editorElement.sendKeys(newTemplate);

            // click on preview button
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Preview']"))).click();

            // click on save button
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Save']"))).click();

        } catch (TimeoutException e) {
            throw new RuntimeException("Couldn't edit email template", e);
        }
    }

    public void previewEmailTemplate(){
        try {
            // click on edit button
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Edit']"))).click();

            // click on preview button
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Preview']"))).click();

            // click on save button
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Save']"))).click();

        } catch (TimeoutException e) {
            throw new RuntimeException("Couldn't preview email template", e);
        }
    }

    public void enterGroupName(String name){
        try {
            WebElement nameInput = wait.until(ExpectedConditions.visibilityOfElementLocated(groupNameInput));
            nameInput.clear();
            nameInput.sendKeys(name);

        } catch (TimeoutException e) {
            throw new RuntimeException("Couldn't enter group name", e);
        }
    }

    public void clearGroupManagerField() {
        try {
            By removeButtons = By.xpath(
                    "//div[@id='groupManager']//div[@role='button' and contains(@aria-label,'Remove')]"
            );

            List<WebElement> buttons = driver.findElements(removeButtons);

            // Loop until all managers are removed
            while (!buttons.isEmpty()) {
                for (WebElement btn : buttons) {
                    wait.until(ExpectedConditions.elementToBeClickable(btn)).click();
                }

                // Re-fetch after each iteration (DOM changes after click)
                buttons = driver.findElements(removeButtons);
            }

            System.out.println("All group managers cleared");

        } catch (Exception e) {
            throw new RuntimeException("Failed to clear group managers", e);
        }
    }

    public void enterGroupManagerName(String manager){
        try {
            WebElement managerInput = wait.until(
                    ExpectedConditions.elementToBeClickable(groupManagerInput)
            );
            managerInput.click();

            managerInput.sendKeys(manager);

            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[@role='option' or contains(@class,'option')]" +
                            "[contains(normalize-space(.),'" + manager + "')]")
            )).click();

        } catch (TimeoutException e) {
            throw new RuntimeException("Couldn't enter group manager's name", e);
        }
    }

    public void clearRequestTypeField() {
        try {
            By removeButtons = By.xpath(
                    "//div[@id='requestType']//div[@role='button' and contains(@aria-label,'Remove')]"
            );

            List<WebElement> buttons = driver.findElements(removeButtons);

            // Loop until all requestTypes are removed
            while (!buttons.isEmpty()) {
                for (WebElement btn : buttons) {
                    wait.until(ExpectedConditions.elementToBeClickable(btn)).click();
                }

                // Re-fetch after each iteration (DOM changes after click)
                buttons = driver.findElements(removeButtons);
            }

            System.out.println("All request types are cleared");

        } catch (Exception e) {
            throw new RuntimeException("Failed to clear request types", e);
        }
    }

    public void enterRequestType(String requestType){
        try {
            WebElement requestInput = wait.until(
                    ExpectedConditions.elementToBeClickable(By.id("requestType"))
            );
            requestInput.click();

            WebElement input = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(requestTypeInput)
            );
            input.sendKeys(requestType);

            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[@role='option' or contains(@class,'option')]" +
                            "[contains(normalize-space(.),'" + requestType + "')]")
            )).click();

        } catch (TimeoutException e) {
            throw new RuntimeException("Couldn't enter request type", e);
        }
    }

    public void createNewAllocationGroup(String name, String manager, String requestType){
        try {
            wait.until(ExpectedConditions.elementToBeClickable(createNewAllocationGroupLink)).click();



            // fill the new row
            enterGroupName(name);
            enterGroupManagerName(manager);
            enterRequestType(requestType);

            // save button
            wait.until(ExpectedConditions.elementToBeClickable(saveButton)).click();

        } catch (TimeoutException e) {
            throw new RuntimeException("New allocation group creation failed", e);
        }
    }

    public void editAllocationGroup(String newGroupManager) {
        try {
            // Check if any rows[groups] are present
            List<WebElement> rows = driver.findElements(By.xpath("//table//tr[position()>1]"));
            if (rows.isEmpty()) {throw new NoSuchElementException("No groups available to edit.");}

            // locate the group
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            WebElement editBtn = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.xpath("//table//tr[last()]//button[contains(@data-testid,'edit')]")
                    )
            );
            editBtn.click();


            // edit the group fields

            clearGroupManagerField();
            enterGroupManagerName(newGroupManager);


            // save button
            wait.until(ExpectedConditions.elementToBeClickable(saveButton)).click();

        } catch (TimeoutException e) {
            throw new RuntimeException("Allocation group editing failed", e);
        }
    }

    public void addGroupManagerToAllocationGroup(List<String> groupManagers) {
        try {
            // Check if any rows[groups] are present
            List<WebElement> rows = driver.findElements(By.xpath("//table//tr[position()>1]"));
            if (rows.isEmpty()) {throw new NoSuchElementException("No groups available to edit.");}

            // locate the group
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            WebElement editBtn = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.xpath("//table//tr[last()]//button[contains(@data-testid,'edit')]")
                    )
            );
            editBtn.click();


            // add group manager's
            for (String manager : groupManagers) {
                enterGroupManagerName(manager);
            }


            // save button
            wait.until(ExpectedConditions.elementToBeClickable(saveButton)).click();

        } catch (TimeoutException e) {
            throw new RuntimeException("Adding multiple group manager to allocation group failed", e);
        }
    }


    public void enterHRID(String hrID){
        try {
            WebElement input = wait.until(ExpectedConditions.elementToBeClickable(hrIdInput));
            input.click();
            input.sendKeys(hrID);

        } catch (TimeoutException e) {
            throw new RuntimeException("Couldn't enter HR ID", e);
        }
    }

    public void enterFirstName(String firstName){
        try {
            WebElement input = wait.until(ExpectedConditions.elementToBeClickable(firstNameInput));
            input.click();
            input.sendKeys(firstName);

        } catch (TimeoutException e) {
            throw new RuntimeException("Couldn't enter first name", e);
        }
    }

    public void enterLastName(String lastName){
        try {
            WebElement input = wait.until(ExpectedConditions.elementToBeClickable(lastNameInput));
            input.click();
            input.sendKeys(lastName);

        } catch (TimeoutException e) {
            throw new RuntimeException("Couldn't enter last name", e);
        }
    }

    public void enterEmail(String email){
        try {
            WebElement input = wait.until(ExpectedConditions.elementToBeClickable(emailInput));
            input.click();
            input.sendKeys(email);

        } catch (TimeoutException e) {
            throw new RuntimeException("Couldn't enter email", e);
        }
    }

    public void selectLineManager(String lineManager){
        try {
            wait.until(
                    ExpectedConditions.elementToBeClickable(lineManagerInput)
            ).click();

            WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[@id='linemanager']//input")
            ));
            input.sendKeys(lineManager);

            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[@role='option' and contains(.,'" + lineManager + "')]")
            )).click();


        } catch (TimeoutException e) {
            throw new RuntimeException("Couldn't select line manager", e);
        }
    }

    public void selectRegion(String region){
        try {
            wait.until(
                    ExpectedConditions.elementToBeClickable(regionInput)
            ).click();

            WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[@id='region']//input")
            ));
            input.sendKeys(region);

            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[@role='option' and contains(.,'" + region + "')]")
            )).click();


        } catch (TimeoutException e) {
            throw new RuntimeException("Couldn't select region", e);
        }
    }

    public void selectBCGOffice(String bcgOffice){
        try {
            wait.until(
                    ExpectedConditions.elementToBeClickable(bcgOfficeInput)
            ).click();

            WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[@id='bcgOffice']//input")
            ));
            input.sendKeys(bcgOffice);

            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[@role='option' and normalize-space(.)='" + bcgOffice + "']")
            )).click();


        } catch (TimeoutException e) {
            throw new RuntimeException("Couldn't select BCG Office", e);
        }
    }

    public void selectLanguages(String languages){
        try {
            wait.until(
                    ExpectedConditions.elementToBeClickable(languagesInput)
            ).click();

            WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[@id='languages']//input")
            ));
            input.sendKeys(languages);

            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[@role='option' and contains(.,'" + languages + "')]")
            )).click();

            wait.until(
                    ExpectedConditions.elementToBeClickable(languagesInput)
            ).click();


        } catch (TimeoutException e) {
            throw new RuntimeException("Couldn't select language", e);
        }
    }

    public void selectAllocationGroups(String allocationGroups){
        try {
            wait.until(
                    ExpectedConditions.elementToBeClickable(allocationGroupsInput)
            ).click();

            WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[@id='allocationgroups']//input")
            ));
            input.sendKeys(allocationGroups);

            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[@role='option' and contains(.,'" + allocationGroups + "')]")
            )).click();

            wait.until(
                    ExpectedConditions.elementToBeClickable(allocationGroupsInput)
            ).click();


        } catch (TimeoutException e) {
            throw new RuntimeException("Couldn't select allocation groups", e);
        }
    }

    public void addNewLegalTeamMember(String hrID, String firstName, String lastName, String email, String lineManager, String region, String bcgOffice, String languages, String allocationGroups) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(addNewLegalTeamMemberLink)).click();

            // wait and let the form load
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            wait.until(
                    ExpectedConditions.elementToBeClickable(hrIdInput)
            );

            // fill the form
            enterHRID(hrID);
            enterFirstName(firstName);
            enterLastName(lastName);
            enterEmail(email);
            selectLineManager(lineManager);
            selectRegion(region);
            selectBCGOffice(bcgOffice);
            selectLanguages(languages);
//            selectAllocationGroups(allocationGroups);

            new WebDriverWait(driver, Duration.ofSeconds(10));

            // save
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[@type='submit' and text()='Save']"))).click();


        } catch (TimeoutException e) {
            throw new RuntimeException("Couldn't add new legal team member", e);
        }
    }

    public void checkForLegalTeamFormValidationMsg(){
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

            WebElement errorMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[@class='validation-error']//span")
            ));

            System.out.println(errorMsg.getText().trim());

        } catch (TimeoutException e) {
            throw new RuntimeException("Validation Msg didn't appear", e);
        }
    }

    public void editLegalTeamMember(String bcgOffice) {
        try {
            // click on the first row to edit
            driver.findElement(By.xpath("(//table//tbody//tr)[1]")).click();

            // wait and let the form load
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            wait.until(
                    ExpectedConditions.elementToBeClickable(hrIdInput)
            );

            // edit the form
            selectBCGOffice(bcgOffice);

            // save
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[@type='submit' and text()='Save']"))).click();


        } catch (TimeoutException e) {
            throw new RuntimeException("Couldn't edit legal team member", e);
        }
    }

    public void addMultipleGroups(String group1, String group2){
        try {
            // click on the first row to edit
            driver.findElement(By.xpath("(//table//tbody//tr)[1]")).click();

            // wait and let the form load
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            wait.until(
                    ExpectedConditions.elementToBeClickable(hrIdInput)
            );

            // edit the form
            selectAllocationGroups(group1);
            selectAllocationGroups(group2);

            // save
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[@type='submit' and text()='Save']"))).click();


        } catch (TimeoutException e) {
            throw new RuntimeException("Couldn't add multiple allocation group", e);
        }
    }

    public void addMultipleLanguages(String lang1, String lang2){
        try {
            // click on the first row to edit
            driver.findElement(By.xpath("(//table//tbody//tr)[1]")).click();

            // wait and let the form load
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            wait.until(
                    ExpectedConditions.elementToBeClickable(hrIdInput)
            );

            // edit the form
            selectLanguages(lang1);
            selectLanguages(lang2);

            // save
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[@type='submit' and text()='Save']"))).click();


        } catch (TimeoutException e) {
            throw new RuntimeException("Couldn't add multiple languages", e);
        }
    }

    public void changeStatus(boolean active){
        try {
            // click on the first row to edit
            driver.findElement(By.xpath("(//table//tbody//tr)[1]")).click();

            // Wait for form load
            WebElement statusCheckbox = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(statusInput)
            );

            // Get current state
            boolean isChecked = statusCheckbox.isSelected();

            // Change only if needed
            if (isChecked != active) {
                statusCheckbox.click();
            }

            // save
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[@type='submit' and text()='Save']"))).click();


        } catch (TimeoutException e) {
            throw new RuntimeException("Couldn't change the status of legal team member", e);
        }
    }

    public void clickNewRequest() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(newRequestLink)).click();
        } catch (TimeoutException e) {
            throw new RuntimeException("New request link not clickable", e);
        }
    }

    public void selectAssignee(String assignee) {
        WebElement dropdown = wait.until(
                ExpectedConditions.elementToBeClickable(By.id("assignee"))
        );

        Select select = new Select(dropdown);
        select.selectByVisibleText(assignee);
    }

    public void getAssigneeData() {

        List<WebElement> groups = driver.findElements(
                By.xpath("//select[@id='assignee']/optgroup[@label='Groups']/option")
        );

        List<WebElement> members = driver.findElements(
                By.xpath("//select[@id='assignee']/optgroup[@label='Legal Team Members']/option")
        );

        System.out.println("==== Groups ====");
        for (WebElement group : groups) {
            System.out.println(group.getText().trim());
        }

        System.out.println("==== Legal Team Members ====");
        for (WebElement member : members) {
            System.out.println(member.getText().trim());
        }
    }

    public void enterRequesterDescription(String descriptionText) {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(descriptionField)).clear();
            wait.until(ExpectedConditions.visibilityOfElementLocated(descriptionField)).sendKeys(descriptionText);        } catch (TimeoutException e) {
            throw new RuntimeException("Description field not visible.", e);
        }
    }

    public void clickSubmit() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(submitButton)).click();
        } catch (TimeoutException e) {
            throw new RuntimeException("Submit button not clickable", e);
        }
    }

    public String extractRequestId(){
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

            // Wait for the "Request ID" label
            WebElement value = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[normalize-space()='Request ID']/parent::div//div[2]")
            ));

            String requestId = value.getText().trim();

            if (requestId.isEmpty()) {
                throw new RuntimeException("Request ID is empty!");
            }

            System.out.println("Request ID: " + requestId);
            return requestId;

        } catch (TimeoutException e) {
            throw new RuntimeException("Failed to extract Request ID", e);
        }
    }

    public String checkValidationError() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//div[@class='validation-error']//span")
                )
        ).getText().trim();
    }
}
