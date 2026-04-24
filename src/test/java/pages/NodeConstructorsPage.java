package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class NodeConstructorsPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public NodeConstructorsPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    private void open() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[contains(text(),'Node constructors')]")
        )).click();
    }

    private void click(String text) {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[contains(text(),'" + text + "')]")
        )).click();
    }

    public void openStartNode()              { open(); click("Create start node"); }
    public void openTrueNode()               { open(); click("Create true node"); }
    public void openFalseNode()              { open(); click("Create false node"); }
    public void openAgregationNode()         { open(); click("Create agregation node"); }
    public void openMutexNode()              { open(); click("Create Mutex node"); }
    public void openNullNode()               { open(); click("Create node Null"); }
    public void openActionNode()             { open(); click("Action Node Constructor"); }
    public void openCycleNode()              { open(); click("Cycle Node Constructor"); }
    public void openWhileNode()              { open(); click("While Node Constructor"); }
    public void openConditionNode()          { open(); click("Condition Node Constructor"); }
    public void openSwitchCaseNode()         { open(); click("Switch case Node Constructor"); }
}