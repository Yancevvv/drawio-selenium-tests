package tests;

import org.junit.jupiter.api.Test;
import pages.*;
import java.nio.file.Path;
import utils.*;
import java.nio.file.Files;
import static org.junit.jupiter.api.Assertions.assertTrue;
public class ExportRelationshipTest extends BaseTest{
    @Test
    void shouldExportRelationshipToCSV() throws Exception {

        MainMenuPage menu = new MainMenuPage(driver, wait);
        ExportConstructorsPage exportMenu = new ExportConstructorsPage(driver, wait);

        // ---------- 1. Создаем классы ----------
        menu.openDictionaryConstructor();
        menu.openClassConstructor();
        new ClassConstructorDialog(driver, wait)
                .setClassName(1, "base")
                .addClass()
                .setClassName(2, "token")
                .create();

        // ---------- 2. Создаем relationship ----------
        menu.openDictionaryConstructor();
        menu.openRelationshipsConstructor();
        new RelationshipConstructorDialog(driver, wait)
                .setName("prec")
                .addRelation()
                .selectTargetClass("token")
                .enableBetweenClasses()
                .setType("One to one")
                .create();

        // ---------- 3. Export ----------
        exportMenu.openExportRelationship();

        Path file = FileDownloadUtil.waitForDownload(downloadDir.toString(), "relationships.csv", 10);
        String content = Files.readString(file);

        ScreenshotUtil.take(driver, "export-relationship");

        assertTrue(content.contains("prec||token;base|||onetoone"));
    }
}
