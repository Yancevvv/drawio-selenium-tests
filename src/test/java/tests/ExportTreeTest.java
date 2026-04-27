package tests;

import org.junit.jupiter.api.Test;
import pages.*;
import java.nio.file.Path;
import utils.*;
import java.nio.file.Files;
import static org.junit.jupiter.api.Assertions.assertTrue;
public class ExportTreeTest extends BaseTest{
    @Test
    void shouldExportTreeXML() throws Exception {

        NodeConstructorsPage nodeMenu = new NodeConstructorsPage(driver, wait);
        ExportConstructorsPage exportMenu = new ExportConstructorsPage(driver, wait);
        MainMenuPage menu = new MainMenuPage(driver, wait);

        // Создаём класс
        menu.openDictionaryConstructor();
        menu.openClassConstructor();
        new ClassConstructorDialog(driver, wait)
                .setClassName(1,"token")
                .create();

        // ---------- Create Start Node ----------
        nodeMenu.openStartNode();
        new StartNodeDialog(driver, wait)
                .setVariable("x")
                .create();

        // ---------- Export ----------
        exportMenu.openExportTree();
        Path file = FileDownloadUtil.waitForDownload(downloadDir.toString(), ".xml", 10);

        String content = Files.readString(file);

        ScreenshotUtil.take(driver, "export-tree");

        assertTrue(content.contains("<StartNode>"));
        assertTrue(content.contains("DecisionTreeVarDecl name=\"x\" type=\"token\""));
    }
}
