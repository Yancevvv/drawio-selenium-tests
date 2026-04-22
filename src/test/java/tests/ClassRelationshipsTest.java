package tests;

import org.junit.jupiter.api.Test;
import pages.MainMenuPage;
import pages.CanvasPage;
import utils.DialogHelper;
import pages.ClassConstructorDialog;
import pages.RelationshipConstructorDialog;
import utils.ScreenshotUtil;
import static org.junit.jupiter.api.Assertions.assertTrue;
public class ClassRelationshipsTest extends BaseTest {

    @Test
    void shouldCreateRelationshipBetweenClasses() {

        MainMenuPage menu = new MainMenuPage(driver, wait);
        CanvasPage canvas = new CanvasPage(driver);
        DialogHelper.close(driver);

        int before = canvas.countElements();

        // ---------- 1. Создаём два класса в одном диалоге ----------
        menu.openDictionaryConstructor();
        menu.openClassConstructor();

        ClassConstructorDialog classDialog = new ClassConstructorDialog(driver, wait);

        classDialog
                .setClassName(1, "Person")
                .addClass()
                .setClassName(2, "Company")
                .create();

        try{
            Thread.sleep(3000);
        } catch (Exception ignored){
        }
        ScreenshotUtil.take(driver, "two-classes-created");

        // ---------- 2. Создаём отношение ----------
        menu.openDictionaryConstructor();
        menu.openRelationshipsConstructor();

        RelationshipConstructorDialog relDialog = new RelationshipConstructorDialog(driver, wait);

        relDialog
                .setName("worksAt")
                .addRelation()
                .selectTargetClass("Company")
                .enableBetweenClasses()
                .setType("One to many")
                .create();

        try{
            Thread.sleep(3000);
        } catch (Exception ignored){
        }
        ScreenshotUtil.take(driver, "relationship-created");

        // ---------- 3. Проверка ----------
        assertTrue(canvas.hasNewElements(before),
                "New relationship element should appear on canvas");
    }
}
