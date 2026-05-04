package tests;

import org.openqa.selenium.support.ui.ExpectedConditions;
import utils.*;
import pages.*;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import static org.junit.jupiter.api.Assertions.*;

public class TreeCreationTest extends BaseTest {

    @Test
    void shouldCreateFullDecisionTree() {

        MainMenuPage menu = new MainMenuPage(driver, wait);
        NodeConstructorsPage nodeMenu = new NodeConstructorsPage(driver, wait);
        CanvasPage canvas = new CanvasPage(driver);
        actions = new Actions(driver);

        DialogHelper.close(driver);

        // =================== 0. Создание базового класса ===================
        menu.openDictionaryConstructor();
        menu.openClassConstructor();
        new ClassConstructorDialog(driver, wait)
                .setClassName(1, "token")
                .create();

        // =================== 1. Start Node ===================
        nodeMenu.openStartNode();
        new StartNodeDialog(driver, wait)
                .setVariable("x")
                .create();

        ScreenshotUtil.take(driver, "tree-start-node");

        // смещение на холсте
        for (int i = 0; i < 7; i++) {
            actions.keyDown(Keys.SHIFT)
                    .sendKeys(Keys.ARROW_DOWN)
                    .keyUp(Keys.SHIFT)
                    .perform();
        }

        // =================== 2. Добавление Action Node через ALT+SHIFT+↓ ===================
        duplicateSelectedNodeDown();

        // корректный: Convert → Action Node
        openConvertMenuAndClick("Convert to Action Node");

        // ==== Новый шаг: Edit → Edit value → ввод переменной y ====
        openEditValueDialog();
        new ActionNodeDialog(driver, wait)
                .setText("value")
                .setVariable("y");
        clickApplyButton();

        ScreenshotUtil.take(driver, "tree-action-node");


        // =================== 3. Добавление Condition Node ===================
        duplicateSelectedNodeDown();

        openConvertMenuAndClick("Convert node in condition node");
        openEditValueDialog();
        new ComplexNodeDialog(driver, wait)
                .setText("x > 0")
                .apply();
        openEditTextDialog();
        new TextAreaNodeDialog(driver, wait)
                .setText("x > 0")
                .save();
        int conditionNodeIndex = canvas.getElementsCount() - 1;
        // =================== 4. TRUE Node ===================
        canvas.selectElementByIndex(conditionNodeIndex);
        duplicateSelectedNodeDown();

        openConvertMenuAndClick("Convert to True Node");
        openEditValueDialog();
        // True node → текст вводится в textarea
        new TextAreaNodeDialog(driver, wait)
                .setText("positive")
                .apply();
        openEditTextDialog();
        new TextAreaNodeDialog(driver, wait)
                .setText("positive")
                .save();
        ScreenshotUtil.take(driver, "tree-true-node");


        // =================== 5. FALSE Node ===================
        clickOnSelectedNode(canvas.selectLastCreatedElement());
        focusPreviousElement();
        duplicateSelectedNodeRight();

        openConvertMenuAndClick("Convert to Node False");
        openEditValueDialog();
        new TextAreaNodeDialog(driver, wait)
                .setText("non_positive")
                .apply();
        openEditTextDialog();
        new TextAreaNodeDialog(driver, wait)
                .setText("non_positive")
                .save();
        ScreenshotUtil.take(driver, "tree-false-node");


        // =================== Проверка ===================
        assertTrue(canvas.countElements() >= 5,
                "Tree should contain at least 5 nodes (Start, Action, Condition, True, False)");
    }


    // ======= ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ =======

    /** Копирование узла через Alt+Shift+↓ */
    private void duplicateSelectedNodeDown() {
        new Actions(driver)
                .keyDown(Keys.ALT)
                .keyDown(Keys.SHIFT)
                .sendKeys(Keys.ARROW_DOWN)
                .keyUp(Keys.SHIFT)
                .keyUp(Keys.ALT)
                .perform();
    }

    /** Копирование узла через Alt+Shift+↓ */
    private void duplicateSelectedNodeRight() {
        new Actions(driver)
                .keyDown(Keys.ALT)
                .keyDown(Keys.SHIFT)
                .sendKeys(Keys.ARROW_RIGHT)
                .keyUp(Keys.SHIFT)
                .keyUp(Keys.ALT)
                .perform();
    }

    /** Convert Node → {text} */
    private void openConvertMenuAndClick(String text) {
        wait.until(d -> d.findElement(By.xpath("//a[contains(text(),'Convert Node')]"))).click();
        wait.until(d -> d.findElement(By.xpath("//*[contains(text(),'" + text + "')]"))).click();
    }

    /** Переход Edit → Edit value */
    private void openEditValueDialog() {
        // Находим ВСЕ кнопки "Edit"
        java.util.List<WebElement> editButtons = wait.until(
                ExpectedConditions.presenceOfAllElementsLocatedBy(
                        By.xpath("//a[contains(text(),'Edit')]")
                )
        );

        WebElement editButton10 = editButtons.get(1);
        editButton10.click();

        wait.until(d -> d.findElement(By.xpath("//*[contains(text(),'Edit value')]"))).click();
    }
    private void openEditTextDialog() {
        java.util.List<WebElement> editButtons = wait.until(
                ExpectedConditions.presenceOfAllElementsLocatedBy(
                        By.xpath("//a[contains(text(),'Edit')]")
                )
        );

        WebElement editButton10 = editButtons.get(1);
        editButton10.click();
        
        wait.until(d -> d.findElement(By.xpath("//*[contains(text(),'Edit text in node')]"))).click();
    }

    /** Нажатие кнопки Apply в диалоге */
    private void clickApplyButton() {
        wait.until(d -> d.findElement(By.xpath("//button[contains(text(),'Apply')]"))).click();
    }
    private void focusPreviousElement() {
        new Actions(driver)
                .keyDown(Keys.SHIFT)
                .sendKeys(Keys.TAB)
                .keyUp(Keys.SHIFT)
                .perform();

        try { Thread.sleep(300); } catch (InterruptedException ignored) {}
    }

    public void clickOnSelectedNode(WebElement node) {
        Actions actions = new Actions(driver);
        actions.moveToElement(node)
                .click()
                .build()
                .perform();
    }
}