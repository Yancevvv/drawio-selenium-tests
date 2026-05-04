package pages;

import org.openqa.selenium.*;

import java.util.List;

public class CanvasPage {

    private final WebDriver driver;

    public CanvasPage(WebDriver driver) {
        this.driver = driver;
    }

    public int countElements() {
        return driver.findElements(
                By.xpath("//*[name()='svg']//*[name()='g' and @transform]")
        ).size();
    }

    public boolean hasNewElements(int before) {
        return countElements() > before;
    }
    public WebElement selectLastCreatedElement() {
        var elements = driver.findElements(By.xpath("//*[name()='g' and @transform]"));
        return elements.get(elements.size() - 1);
    }
    /** Возвращает количество элементов на холсте */
    public int getElementsCount() {
        List<WebElement> elements = driver.findElements(By.cssSelector(".geDiagramContainer g"));
        return elements.size();
    }
    /** Возвращает элемент по индексу */
    public WebElement getElementByIndex(int index) {
        List<WebElement> elements = driver.findElements(
                By.xpath("//*[name()='svg']//*[name()='g' and @transform]")
        );
        if (index < elements.size()) {
            return elements.get(index);
        }
        throw new IndexOutOfBoundsException("Element index " + index + " out of range");
    }
    /** Выбирает элемент по индексу — корректно, через JS-клик */
    public void selectElementByIndex(int index) {
        WebElement element = getElementByIndex(index);

        // Прокручиваем к элементу
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center', inline: 'center'});",
                element
        );

        try { Thread.sleep(300); } catch (InterruptedException ignored) {}

        // Отправляем событие клика
        ((JavascriptExecutor) driver).executeScript(
                "var evt = new MouseEvent('click', {bubbles: true, cancelable: true, view: window});" +
                        "arguments[0].dispatchEvent(evt);",
                element
        );

        try { Thread.sleep(500); } catch (InterruptedException ignored) {}
    }
}
