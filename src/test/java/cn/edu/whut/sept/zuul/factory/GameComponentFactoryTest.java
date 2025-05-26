package cn.edu.whut.sept.zuul.factory;

import cn.edu.whut.sept.zuul.controller.CommandController;
import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.model.service.GameServiceImpl;
import cn.edu.whut.sept.zuul.view.ConsoleView;
import cn.edu.whut.sept.zuul.view.GameView;
import cn.edu.whut.sept.zuul.view.SwingView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;

import java.lang.reflect.Constructor;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 游戏组件工厂测试类
 * 验证工厂模式的正确性和向后兼容性
 * 
 * @author 工厂模式重构团队
 * @version 1.0
 * @since 2025-05-26
 */
@DisplayName("游戏组件工厂测试")
class GameComponentFactoryTest {
    
    private GameService gameService;
    
    @BeforeEach
    void setUp() {
        gameService = new GameServiceImpl();
    }
    
    @Test
    @DisplayName("应该能够创建控制台视图")
    void shouldCreateConsoleView() {
        // Given & When
        GameView view = GameComponentFactory.createView(ViewType.CONSOLE);
        
        // Then
        assertNotNull(view);
        assertInstanceOf(ConsoleView.class, view);
    }
    
    @Test
    @DisplayName("应该能够创建Swing视图")
    void shouldCreateSwingView() {
        // Given & When
        GameView view = GameComponentFactory.createView(ViewType.SWING);
        
        // Then
        assertNotNull(view);
        assertInstanceOf(SwingView.class, view);
    }
    
    @Test
    @DisplayName("创建JavaFX视图应该抛出未支持异常")
    void shouldThrowExceptionForJavaFXView() {
        // Given & When & Then
        UnsupportedOperationException exception = assertThrows(
            UnsupportedOperationException.class,
            () -> GameComponentFactory.createView(ViewType.JAVAFX)
        );
        
        assertTrue(exception.getMessage().contains("JavaFX"));
        assertTrue(exception.getMessage().contains("开发中"));
    }
    
    @Test
    @DisplayName("应该能够使用视图类型创建控制器")
    void shouldCreateControllerWithViewType() {
        // Given & When
        CommandController controller = GameComponentFactory.createController(
            gameService, 
            ViewType.CONSOLE
        );
        
        // Then
        assertNotNull(controller);
    }
    
    @Test
    @DisplayName("应该能够使用视图实例创建控制器（兼容模式）")
    void shouldCreateControllerWithViewInstance() {
        // Given
        GameView view = new ConsoleView();
        
        // When
        CommandController controller = GameComponentFactory.createController(gameService, view);
        
        // Then
        assertNotNull(controller);
    }
    
    @Test
    @DisplayName("应该正确检测命令行参数中的GUI模式")
    void shouldDetectGuiModeFromArgs() {
        // Test cases for GUI mode
        assertViewTypeDetection(new String[]{"--gui"}, ViewType.SWING);
        assertViewTypeDetection(new String[]{"-g"}, ViewType.SWING);
        assertViewTypeDetection(new String[]{"--swing"}, ViewType.SWING);
    }
    
    @Test
    @DisplayName("应该正确检测命令行参数中的控制台模式")
    void shouldDetectConsoleModeFromArgs() {
        // Test cases for console mode
        assertViewTypeDetection(new String[]{"--console"}, ViewType.CONSOLE);
        assertViewTypeDetection(new String[]{"-c"}, ViewType.CONSOLE);
        assertViewTypeDetection(new String[]{"--text"}, ViewType.CONSOLE);
        assertViewTypeDetection(new String[]{}, ViewType.CONSOLE); // Default
        assertViewTypeDetection(null, ViewType.CONSOLE); // Null args
    }
    
    @Test
    @DisplayName("应该正确检测命令行参数中的JavaFX模式")
    void shouldDetectJavaFXModeFromArgs() {
        // Test cases for JavaFX mode
        assertViewTypeDetection(new String[]{"--javafx"}, ViewType.JAVAFX);
        assertViewTypeDetection(new String[]{"-fx"}, ViewType.JAVAFX);
        assertViewTypeDetection(new String[]{"--jfx"}, ViewType.JAVAFX);
    }
    
    @Test
    @DisplayName("应该处理混合命令行参数")
    void shouldHandleMixedCommandLineArgs() {
        // Given
        String[] mixedArgs = {"--verbose", "--gui", "--debug"};
        
        // When
        ViewType detectedType = GameComponentFactory.detectViewType(mixedArgs);
        
        // Then
        assertEquals(ViewType.SWING, detectedType);
    }
    
    @Test
    @DisplayName("应该正确报告视图类型可用性")
    void shouldReportViewTypeAvailability() {
        // Console and Swing should be available
        assertTrue(GameComponentFactory.isViewTypeAvailable(ViewType.CONSOLE));
        assertTrue(GameComponentFactory.isViewTypeAvailable(ViewType.SWING));
        
        // JavaFX should not be available yet
        assertFalse(GameComponentFactory.isViewTypeAvailable(ViewType.JAVAFX));
    }
    
    @Test
    @DisplayName("应该返回所有支持的视图类型")
    void shouldReturnAllSupportedViewTypes() {
        // Given & When
        ViewType[] supportedTypes = GameComponentFactory.getSupportedViewTypes();
        
        // Then
        assertNotNull(supportedTypes);
        assertEquals(3, supportedTypes.length);
        assertTrue(containsViewType(supportedTypes, ViewType.CONSOLE));
        assertTrue(containsViewType(supportedTypes, ViewType.SWING));
        assertTrue(containsViewType(supportedTypes, ViewType.JAVAFX));
    }
    
    @Test
    @DisplayName("createGameComponents应该处理不可用的视图类型")
    void shouldHandleUnavailableViewTypeInCreateGameComponents() {
        // Given
        String[] javaFxArgs = {"--javafx"};
        
        // When
        CommandController controller = GameComponentFactory.createGameComponents(gameService, javaFxArgs);
        
        // Then
        assertNotNull(controller);
        // Should fallback to console mode
    }
    
    @Test
    @DisplayName("ViewType.fromString应该正确解析字符串")
    void shouldParseViewTypeFromString() {
        // GUI variants
        assertEquals(ViewType.SWING, ViewType.fromString("gui"));
        assertEquals(ViewType.SWING, ViewType.fromString("swing"));
        assertEquals(ViewType.SWING, ViewType.fromString("GUI"));
        
        // Console variants
        assertEquals(ViewType.CONSOLE, ViewType.fromString("console"));
        assertEquals(ViewType.CONSOLE, ViewType.fromString("text"));
        assertEquals(ViewType.CONSOLE, ViewType.fromString("CONSOLE"));
        
        // JavaFX variants
        assertEquals(ViewType.JAVAFX, ViewType.fromString("javafx"));
        assertEquals(ViewType.JAVAFX, ViewType.fromString("fx"));
        assertEquals(ViewType.JAVAFX, ViewType.fromString("JAVAFX"));
        
        // Default cases
        assertEquals(ViewType.CONSOLE, ViewType.fromString("unknown"));
        assertEquals(ViewType.CONSOLE, ViewType.fromString(""));
        assertEquals(ViewType.CONSOLE, ViewType.fromString(null));
    }
    
    @Test
    @DisplayName("ViewType应该正确识别GUI模式")
    void shouldIdentifyGuiModes() {
        assertFalse(ViewType.CONSOLE.isGuiMode());
        assertTrue(ViewType.SWING.isGuiMode());
        assertTrue(ViewType.JAVAFX.isGuiMode());
    }
      @Test
    @DisplayName("工厂类不应该被实例化")
    void shouldNotAllowInstantiation() {
        // Using reflection to test private constructor
        assertThrows(UnsupportedOperationException.class, () -> {
            try {
                Constructor<?> constructor = GameComponentFactory.class.getDeclaredConstructor();
                constructor.setAccessible(true);
                constructor.newInstance();
            } catch (Exception e) {
                if (e.getCause() instanceof UnsupportedOperationException) {
                    throw (UnsupportedOperationException) e.getCause();
                }
                throw new RuntimeException(e);
            }
        });
    }
    
    // === 辅助方法 ===
    
    /**
     * 验证视图类型检测的辅助方法
     */
    private void assertViewTypeDetection(String[] args, ViewType expectedType) {
        ViewType actualType = GameComponentFactory.detectViewType(args);
        assertEquals(expectedType, actualType, 
            "参数 " + java.util.Arrays.toString(args) + " 应该检测为 " + expectedType);
    }
    
    /**
     * 检查数组是否包含指定的视图类型
     */
    private boolean containsViewType(ViewType[] types, ViewType target) {
        for (ViewType type : types) {
            if (type == target) {
                return true;
            }
        }
        return false;
    }
}
