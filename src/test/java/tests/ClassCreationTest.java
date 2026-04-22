package tests;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import pages.MainMenuPage;
import pages.ClassConstructorDialog;
import pages.CanvasPage;
import utils.DialogHelper;
import utils.ScreenshotUtil;

public class ClassCreationTest extends BaseTest {

    @Test
    void shouldCreateClassViaDictionaryConstructor() {

        // ---------- Arrange ----------
        MainMenuPage menu = new MainMenuPage(driver, wait);
        ClassConstructorDialog dialog = new ClassConstructorDialog(driver, wait);
        CanvasPage canvas = new CanvasPage(driver);

        DialogHelper.close(driver);

        int elementsBefore = canvas.countElements();

        // ---------- Act ----------
        menu.openDictionaryConstructor();
        menu.openClassConstructor();

        dialog
                .setClassName(1,"TestClass")
                .setExtend("BaseEntity")
                .setExpression("123");

        // Скриншот заполненной формы
        ScreenshotUtil.take(driver, "class-form-filled");

        dialog.create();

        boolean dialogClosed = dialog.isClosed();

        // Небольшая пауза для визуализации
        try{
            Thread.sleep(3000);
        } catch (Exception ignored){
        }

        // Скриншот результата
        ScreenshotUtil.take(driver, "class-created");

        // ---------- Assert ----------
        assertTrue(dialogClosed, "Dialog should be closed after class creation");

        int elementsAfter = canvas.countElements();

        assertTrue(elementsAfter > elementsBefore,
                "New class element should appear on canvas");
    }
}