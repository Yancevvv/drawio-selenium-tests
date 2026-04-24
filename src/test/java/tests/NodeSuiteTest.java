package tests;

import org.junit.jupiter.api.BeforeEach;
import pages.*;
import org.junit.jupiter.api.Test;
import utils.DialogHelper;
import utils.ScreenshotUtil;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class NodeSuiteTest extends BaseTest {

    private NodeConstructorsPage nodeMenu;
    private CanvasPage canvas;

    @BeforeEach
    void init() {
        nodeMenu = new NodeConstructorsPage(driver, wait);
        canvas = new CanvasPage(driver);

        DialogHelper.close(driver);
        createBaseClass();
    }

    /*// ---------- 1. Start Node ----------
    @Test
    void shouldCreateStartNode() {
        int before = canvas.countElements();

        nodeMenu.openStartNode();

        new StartNodeDialog(driver, wait)
                .setVariable("x")
                .create();

        try{
            Thread.sleep(3000);
        } catch (Exception ignored){
        }
        ScreenshotUtil.take(driver, "start-node");

        assertTrue(canvas.hasNewElements(before));
    }

    // ---------- 2. True Node ----------
    @Test
    void shouldCreateTrueNode() {
        int before = canvas.countElements();

        nodeMenu.openTrueNode();

        new TextAreaNodeDialog(driver, wait)
                .setText("true")
                .create();
        try{
            Thread.sleep(3000);
        } catch (Exception ignored){
        }
        assertTrue(canvas.hasNewElements(before));
    }

    // ---------- 3. False Node ----------
    @Test
    void shouldCreateFalseNode() {
        int before = canvas.countElements();

        nodeMenu.openFalseNode();

        new TextAreaNodeDialog(driver, wait)
                .setText("false")
                .create();
        try{
            Thread.sleep(3000);
        } catch (Exception ignored){
        }
        assertTrue(canvas.hasNewElements(before));
    }

    // ---------- 4. Aggregation Node ----------
    @Test
    void shouldCreateAggregationNode() {
        int before = canvas.countElements();

        nodeMenu.openAgregationNode();

        new AggregationNodeDialog(driver, wait)
                .selectAnd();

        try{
            Thread.sleep(3000);
        } catch (Exception ignored){
        }
        ScreenshotUtil.take(driver, "aggregation-node");

        assertTrue(canvas.hasNewElements(before));
    }

    // ---------- 5. Mutex Node ----------
    @Test
    void shouldCreateMutexNode() {
        int before = canvas.countElements();

        nodeMenu.openMutexNode();

        new MutexNodeDialog(driver, wait)
                .setValue("lock")
                .create();

        assertTrue(canvas.hasNewElements(before));
    }

    // ---------- 6. Null Node ----------
    @Test
    void shouldCreateNullNode() {
        int before = canvas.countElements();

        nodeMenu.openNullNode();

        new TextAreaNodeDialog(driver, wait)
                .setText("null")
                .create();

        assertTrue(canvas.hasNewElements(before));
    }

    // ---------- 7. Action Node ----------
    @Test
    void shouldCreateActionNode() {
        int before = canvas.countElements();

        nodeMenu.openActionNode();

        new ActionNodeDialog(driver, wait)
                .setText("do_something")
                .setVariable("var1")
                .create();
        try{
            Thread.sleep(3000);
        } catch (Exception ignored){
        }
        assertTrue(canvas.hasNewElements(before));
    }

    // ---------- 8. Cycle Node ----------
    @Test
    void shouldCreateCycleNode() {
        int before = canvas.countElements();

        nodeMenu.openCycleNode();

        new ComplexNodeDialog(driver, wait)
                .setText("i < 10")
                .setVariable("i")
                .selectToken()
                .create();

        assertTrue(canvas.hasNewElements(before));
    }

    // ---------- 9. While Node ----------
    @Test
    void shouldCreateWhileNode() {
        int before = canvas.countElements();

        nodeMenu.openWhileNode();

        new ComplexNodeDialog(driver, wait)
                .setText("condition")
                .setVariable("x")
                .selectToken()
                .create();

        assertTrue(canvas.hasNewElements(before));
    }

    // ---------- 10. Condition Node ----------
    @Test
    void shouldCreateConditionNode() {
        int before = canvas.countElements();

        nodeMenu.openConditionNode();

        new ComplexNodeDialog(driver, wait)
                .setText("x > 0")
                .create();

        assertTrue(canvas.hasNewElements(before));
    }
*/
    // ---------- 11. Switch Case ----------
    @Test
    void shouldCreateSwitchCaseNode() {
        int before = canvas.countElements();

        nodeMenu.openSwitchCaseNode();

        new ComplexNodeDialog(driver, wait)
                .setText("x")
                .create();

        assertTrue(canvas.hasNewElements(before));
    }

    // ---------- helper ----------
    private void createBaseClass() {
        MainMenuPage menu = new MainMenuPage(driver, wait);

        menu.openDictionaryConstructor();
        menu.openClassConstructor();

        new ClassConstructorDialog(driver, wait)
                .setClassName(1,"BaseClass")
                .create();
    }
}
