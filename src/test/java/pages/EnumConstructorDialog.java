package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.util.List;
public class EnumConstructorDialog {

    private final WebDriver driver;
    private final WebDriverWait wait;
    private boolean firstValueAdded = false;
    private String currentEnumName = null;

    public EnumConstructorDialog(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void addEnum() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(),'Add Enum')]")
        )).click();
        firstValueAdded = false;
    }

    public void setName(String name) {
        WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("(//input[@placeholder='Name enum'])[2]")
        ));

        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center'}); arguments[0].focus();",
                input
        );

        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].removeAttribute('readonly'); arguments[0].removeAttribute('disabled');",
                input
        );

        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value = arguments[1]; " +
                        "arguments[0].dispatchEvent(new Event('input', {bubbles: true})); " +
                        "arguments[0].dispatchEvent(new Event('change', {bubbles: true}));",
                input, name
        );
        currentEnumName = name;
    }
    public void addValue(String value) {

        if (!firstValueAdded) {
            // Первое значение: заполняем существующее поле Value (второе на странице)
            WebElement valueInput = getValueInputForCurrentEnum();

            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block: 'center'}); " +
                            "arguments[0].removeAttribute('readonly'); " +
                            "arguments[0].removeAttribute('disabled'); " +
                            "arguments[0].value = arguments[1]; " +
                            "arguments[0].dispatchEvent(new Event('input', {bubbles: true})); " +
                            "arguments[0].dispatchEvent(new Event('change', {bubbles: true}));",
                    valueInput, value
            );

            firstValueAdded = true;
        } else {
            // Последующие значения: нажимаем "+" и заполняем новое поле
            List<WebElement> addValueButtons = driver.findElements(By.xpath("//td/button[contains(text(), '+')]"));
            WebElement addValueButton = null;

            for (WebElement button : addValueButtons) {
                if (button.isDisplayed() && button.isEnabled()) {
                    addValueButton = button;
                    break;
                }
            }

            if (addValueButton != null) {
                addValueButton.click();
                // Заполняем новое значение
                List<WebElement> valueInputs = driver.findElements(By.xpath("//input[@placeholder='Value']"));
                WebElement newValueInput = valueInputs.get(valueInputs.size() - 1);

                ((JavascriptExecutor) driver).executeScript(
                        "arguments[0].scrollIntoView({block: 'center'}); " +
                                "arguments[0].removeAttribute('readonly'); " +
                                "arguments[0].removeAttribute('disabled'); " +
                                "arguments[0].value = arguments[1]; " +
                                "arguments[0].dispatchEvent(new Event('input', {bubbles: true})); " +
                                "arguments[0].dispatchEvent(new Event('change', {bubbles: true}));",
                        newValueInput, value
                );
            } else {
                throw new RuntimeException("Could not find add button for new value");
            }
        }

        try {
            Thread.sleep(300);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    private WebElement getValueInputForCurrentEnum() {
        // Берём последнее (пустое) поле Value — оно принадлежит новой форме enum
        List<WebElement> valueInputs = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
                By.xpath("//input[@placeholder='Value']")
        ));

        if (valueInputs.isEmpty()) {
            throw new RuntimeException("No Value fields found");
        }

        // Возвращаем последнее поле — оно пустое и предназначено для нового enum
        return valueInputs.get(valueInputs.size() - 1);
    }
    public void create() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(),'Create')]")
        )).click();
    }
}
