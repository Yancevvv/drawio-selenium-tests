package tests;

import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import utils.*;
import pages.*;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import static org.junit.jupiter.api.Assertions.*;
import its.model.DomainSolvingModel;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.io.File;
import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.Path;

public class TreeCreationTest extends BaseTest {

    @Test
    void shouldCreateFullDecisionTree() throws Exception {

        MainMenuPage menu = new MainMenuPage(driver, wait);
        NodeConstructorsPage nodeMenu = new NodeConstructorsPage(driver, wait);
        CanvasPage canvas = new CanvasPage(driver);
        actions = new Actions(driver);
        ExportConstructorsPage exportMenu = new ExportConstructorsPage(driver, wait);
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
                .setVariable("X")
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

        openConvertMenuAndClick("Convert to Action Node");

        // ==== Edit → Edit value → ввод переменной y ====
        openEditValueDialog();
        new ActionNodeDialog(driver, wait)
                .setText("X")
                .setVariable("Y");
        clickApplyButton();

        ScreenshotUtil.take(driver, "tree-action-node");
        setConnectionText("assignment",canvas.selectLastCreatedElement());
        // Выделяем стрелку, чтобы вернуться к узлу
        clickOnSelectedNode(canvas.selectLastCreatedElement());
        new Actions(driver).sendKeys(Keys.TAB).sendKeys(Keys.TAB).perform();
        // =================== 3. Добавление Condition Node ===================
        duplicateSelectedNodeDown();

        openConvertMenuAndClick("Convert node in condition node");
        openEditValueDialog();
        new ComplexNodeDialog(driver, wait)
                .setText("Y is class:token")
                .apply();
        openEditTextDialog();
        new TextAreaNodeDialog(driver, wait)
                .setText("Y is class:token")
                .save();
        int conditionNodeIndex = canvas.getElementsCount() - 1;

        setConnectionText("body",canvas.selectLastCreatedElement());
        clickOnSelectedNode(canvas.selectLastCreatedElement());
        new Actions(driver).sendKeys(Keys.TAB).sendKeys(Keys.TAB).perform();
        // =================== 4. TRUE Node ===================
        canvas.selectElementByIndex(conditionNodeIndex);
        duplicateSelectedNodeDown();

        openConvertMenuAndClick("Convert to True Node");
        
        ScreenshotUtil.take(driver, "tree-true-node");

        setConnectionText("yes",canvas.selectLastCreatedElement());
        clickOnSelectedNode(canvas.selectLastCreatedElement());
        new Actions(driver).sendKeys(Keys.TAB).sendKeys(Keys.TAB).perform();
        // =================== 5. FALSE Node ===================
        clickOnSelectedNode(canvas.selectLastCreatedElement());
        focusPreviousElement();
        duplicateSelectedNodeRight();

        openConvertMenuAndClick("Convert to Node False");
        
        ScreenshotUtil.take(driver, "tree-false-node");

        clickOnSelectedNode(canvas.selectLastCreatedElement());
        focusPreviousElement();
        setConnectionText("no",canvas.selectLastCreatedElement());
        selectFalseNodeValue();
        new Actions(driver).sendKeys(Keys.TAB).sendKeys(Keys.TAB).perform();
        // =================== 6. Экспорт дерева и валидация через DomainSolvingModel ===================

        // Открываем меню Export и выбираем tree
        exportMenu.openExportTree();

        // Ждем загрузки файла
        Path treePath = FileDownloadUtil.waitForDownload(downloadDir.toString(), ".xml", 15);
        File treeFile = treePath.toFile();

        assertTrue(treeFile.exists(), "Tree XML file should exist at: " + treePath);
        assertTrue(treeFile.length() > 0, "Tree XML file should not be empty");

        System.out.println("Tree file saved: " + treeFile.getAbsolutePath());
        System.out.println("File size: " + treeFile.length() + " bytes");
        // Загружаем эталонный XML
        String expectedXml = new String(
                getClass().getResourceAsStream("/expectedXml.xml").readAllBytes(),
                StandardCharsets.UTF_8
        );

        // Читаем фактический XML
        String actualXml = Files.readString(treePath);

        // Нормализуем
        String normalizedExpected = expectedXml.replaceAll("\\s+", " ").trim();
        String normalizedActual = actualXml.replaceAll("\\s+", " ").trim();

        // Сравниваем
        assertEquals(normalizedExpected, normalizedActual,
                "Generated tree XML should match expected structure");

        // Создаем временную директорию для валидации
        Path validationDir = Files.createTempDirectory("drawio-validation");
        System.out.println("Validation directory: " + validationDir);

        // Копируем tree.xml во временную директорию
        Path copiedTreePath = validationDir.resolve("tree.xml");
        Files.copy(treePath, copiedTreePath, StandardCopyOption.REPLACE_EXISTING);

        try (InputStream domainLoqiStream = getClass().getResourceAsStream("/domain.loqi")) {
            if (domainLoqiStream == null) {
                throw new RuntimeException("domain.loqi not found in resources");
            }
            Path domainLoqiPath = validationDir.resolve("domain.loqi");
            Files.copy(domainLoqiStream, domainLoqiPath, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("domain.loqi copied from resources");
        } catch (IOException e) {
            fail("Failed to copy domain.loqi from resources: " + e.getMessage());
        }

        // Создаем модель для валидации
        try {
            URI validationUri = validationDir.toUri();
            DomainSolvingModel model = new DomainSolvingModel(
                    validationUri.toURL(),
                    DomainSolvingModel.BuildMethod.LOQI
            );

            // Валидируем
            model.validate();
            System.out.println("Decision tree validated successfully!");

        } catch (MalformedURLException e) {
            fail("Invalid URL for directory: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Validation error: " + e.getMessage());
            e.printStackTrace();

            // Сохраняем файлы для отладки
            Path debugDir = Paths.get("target", "debug-validation");
            Files.createDirectories(debugDir);
            Files.copy(copiedTreePath, debugDir.resolve("tree.xml"), StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Debug files saved to: " + debugDir);

            fail("Tree validation failed: " + e.getMessage());
        }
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

    /**
     * Устанавливает текст на соединении (стрелке) между узлами
     * @param connectionText текст для ввода в поле "Human-readable text"
     */
    private void setConnectionText(String connectionText,WebElement node) {
        // 1. Выделяем текущую стрелку
        clickOnSelectedNode(node);
        focusPreviousElement();  // переходим на стрелку (SHIFT+TAB)
        focusPreviousElement();  // двойной SHIFT+TAB, если нужно

        // 2. Открываем вкладку Edit → Edit value
        openEditValueDialog();

        // 3. Вводим текст
        WebElement input = wait.until(d -> d.findElement(
                By.cssSelector("input[placeholder='Human-readable text']")
        ));
        input.clear();
        input.sendKeys(connectionText);

        // 4. Сохраняем
        WebElement saveButton = wait.until(d -> d.findElement(
                By.xpath("//button[contains(text(),'Save')]")
        ));
        saveButton.click();
    }
    /**
     * Выбирает значение "Not found" для false node в селекте
     */
    private void selectFalseNodeValue() {
        openEditValueDialog();
        try {
            // Ждем появления селекта
            WebElement selectElement = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.id("value_input")
            ));

            // Создаем объект Select и выбираем значение "Not found"
            Select dropdown = new Select(selectElement);
            dropdown.selectByVisibleText("False");

            WebElement saveButton = wait.until(d -> d.findElement(
                    By.xpath("//button[contains(text(),'Save')]")
            ));
            saveButton.click();

            try { Thread.sleep(300); } catch (InterruptedException ignored) {}

        } catch (Exception e) {
            System.out.println("Could not select 'Not found' value: " + e.getMessage());
        }
    }
}