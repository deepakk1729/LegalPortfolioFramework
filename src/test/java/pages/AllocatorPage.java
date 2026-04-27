package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

public class AllocatorPage extends BaseProfilePage{

    public AllocatorPage(WebDriver driver){
        super(driver);
    }

    public String extractAssigneeName() {
        WebElement assignee = wait.until(
                ExpectedConditions.presenceOfElementLocated(By.xpath("//div[contains(@class,'_field')]//div[text()='Assignee']/following-sibling::div//button"))
        );

        return assignee.getText().trim();
    }

}
