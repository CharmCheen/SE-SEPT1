package cn.edu.whut.sept.zuul.view.javafx;

import cn.edu.whut.sept.zuul.factory.GameComponentFactory;
import cn.edu.whut.sept.zuul.factory.ViewType;
import cn.edu.whut.sept.zuul.model.service.GameServiceImpl;
import cn.edu.whut.sept.zuul.view.GameView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnJre;
import org.junit.jupiter.api.condition.JRE;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JavaFX视图集成测试
 * 
 * @author JavaFX重构团队
 * @version 1.0
 */
class JavaFXIntegrationTest {
    
    @Test
    void testAllViewTypesSupported() {
        // 测试所有视图类型都被正确识别
        ViewType[] supportedTypes = GameComponentFactory.getSupportedViewTypes();
        
        assertTrue(supportedTypes.length >= 3, "应该支持至少3种视图类型");
        
        boolean hasConsole = false;
        boolean hasSwing = false;
        boolean hasJavaFX = false;
        
        for (ViewType type : supportedTypes) {
            switch (type) {
                case CONSOLE:
                    hasConsole = true;
                    break;
                case SWING:
                    hasSwing = true;
                    break;
                case JAVAFX:
                    hasJavaFX = true;
                    break;
            }
        }
        
        assertTrue(hasConsole, "应该支持Console视图");
        assertTrue(hasSwing, "应该支持Swing视图");
        assertTrue(hasJavaFX, "应该支持JavaFX视图");
    }
    
    @Test
    void testConsoleViewCreation() {
        // 测试Console视图创建
        GameView consoleView = GameComponentFactory.createView(ViewType.CONSOLE);
        assertNotNull(consoleView, "Console视图应该能够创建");
        assertEquals("cn.edu.whut.sept.zuul.view.ConsoleView", 
                    consoleView.getClass().getName(),
                    "应该创建正确的Console视图类型");
    }
    
    @Test
    void testSwingViewCreation() {
        // 测试Swing视图创建
        GameView swingView = GameComponentFactory.createView(ViewType.SWING);
        assertNotNull(swingView, "Swing视图应该能够创建");
        assertEquals("cn.edu.whut.sept.zuul.view.SwingView", 
                    swingView.getClass().getName(),
                    "应该创建正确的Swing视图类型");
    }
    
    @Test
    @EnabledOnJre({JRE.JAVA_11, JRE.JAVA_17, JRE.JAVA_21})
    void testJavaFXViewCreation() {
        // 测试JavaFX视图创建（仅在Java 11+上运行）
        try {
            GameView javaFXView = GameComponentFactory.createView(ViewType.JAVAFX);
            assertNotNull(javaFXView, "JavaFX视图应该能够创建");
            assertEquals("cn.edu.whut.sept.zuul.view.javafx.JavaFXView", 
                        javaFXView.getClass().getName(),
                        "应该创建正确的JavaFX视图类型");
        } catch (Exception e) {
            // 如果JavaFX不可用，测试应该优雅失败
            assertTrue(e.getMessage().contains("JavaFX") || 
                      e.getCause() instanceof ClassNotFoundException,
                      "JavaFX不可用时应该提供有意义的错误信息");
        }
    }
    
    @Test
    void testViewTypeDetection() {
        // 测试命令行参数检测
        assertEquals(ViewType.CONSOLE, 
                    GameComponentFactory.detectViewType(new String[]{}),
                    "无参数时应该默认为Console模式");
        
        assertEquals(ViewType.CONSOLE, 
                    GameComponentFactory.detectViewType(new String[]{"--console"}),
                    "--console参数应该检测为Console模式");
        
        assertEquals(ViewType.SWING, 
                    GameComponentFactory.detectViewType(new String[]{"--gui"}),
                    "--gui参数应该检测为Swing模式");
        
        assertEquals(ViewType.JAVAFX, 
                    GameComponentFactory.detectViewType(new String[]{"--javafx"}),
                    "--javafx参数应该检测为JavaFX模式");
    }
    
    @Test
    void testControllerCreation() {
        // 测试控制器创建
        var gameService = new GameServiceImpl();
        
        // 测试Console控制器创建
        var consoleController = GameComponentFactory.createController(gameService, ViewType.CONSOLE);
        assertNotNull(consoleController, "Console控制器应该能够创建");
        
        // 测试Swing控制器创建
        var swingController = GameComponentFactory.createController(gameService, ViewType.SWING);
        assertNotNull(swingController, "Swing控制器应该能够创建");
        
        // 测试使用命令行参数创建
        var autoController = GameComponentFactory.createGameComponents(gameService, new String[]{"--console"});
        assertNotNull(autoController, "自动检测创建的控制器应该不为null");
    }
    
    @Test
    void testGameComponentsIntegration() {
        // 测试完整的游戏组件集成
        var gameService = new GameServiceImpl();
        
        // 测试不同参数组合
        String[][] testArgs = {
            {},
            {"--console"},
            {"--gui"},
            {"--help"}
        };
        
        for (String[] args : testArgs) {
            if (!java.util.Arrays.asList(args).contains("--help")) {
                // 跳过help参数，因为它不创建控制器
                assertDoesNotThrow(() -> {
                    var controller = GameComponentFactory.createGameComponents(gameService, args);
                    assertNotNull(controller, "控制器不应该为null，参数: " + 
                                java.util.Arrays.toString(args));
                }, "创建游戏组件不应该抛出异常，参数: " + java.util.Arrays.toString(args));
            }
        }
    }
}
