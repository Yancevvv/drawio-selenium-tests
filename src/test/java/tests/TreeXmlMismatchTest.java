package tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import utils.FileDownloadUtil;
import pages.*;
import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

public class TreeXmlMismatchTest extends BaseTest {

    private TreeCreationTest treeCreationTest;

    @BeforeEach
    void setUpTree() {
        treeCreationTest = new TreeCreationTest();
        treeCreationTest.driver = this.driver;
        treeCreationTest.wait = this.wait;
        treeCreationTest.actions = this.actions;
    }

    @Test
    void shouldDetectXmlMismatch() throws Exception {
        // Создание дерева через экземпляр TreeCreationTest
        treeCreationTest.createDecisionTree();

        // Экспорт дерева
        ExportConstructorsPage exportMenu = new ExportConstructorsPage(driver, wait);
        exportMenu.openExportTree();

        Path treePath = FileDownloadUtil.waitForDownload(downloadDir.toString(), ".xml", 15);

        String wrongExpectedXml = new String(
                getClass().getResourceAsStream("/expectedXml_wrong.xml").readAllBytes(),
                StandardCharsets.UTF_8
        );

        String actualXml = Files.readString(treePath);

        String normalizedExpected = wrongExpectedXml.replaceAll("\\s+", " ").trim();
        String normalizedActual = actualXml.replaceAll("\\s+", " ").trim();

        Assertions.assertNotEquals(normalizedExpected, normalizedActual,
                "XML should NOT match the wrong expected structure");
    }
}