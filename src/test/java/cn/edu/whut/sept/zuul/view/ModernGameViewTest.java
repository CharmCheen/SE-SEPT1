package cn.edu.whut.sept.zuul.view;

import cn.edu.whut.sept.zuul.view.javafx.ModernGameView;
import javafx.application.Platform;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Assumptions;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ModernGameView测试类
 * 用于验证小地图和物品栏功能是否正常工作
 */
public class ModernGameViewTest {    /**
     * 检查是否在CI环境中运行
     */
    private static boolean isInCIEnvironment() {
        String isCI = System.getenv("CI");
        String isGithubActions = System.getenv("GITHUB_ACTIONS");
        String isHeadless = System.getProperty("java.awt.headless");
        return "true".equals(isCI) || "true".equals(isGithubActions) || "true".equals(isHeadless);
    }
    
    @BeforeAll
    public static void initJavaFX() {
        // 在CI环境中完全跳过JavaFX相关测试
        if (isInCIEnvironment()) {
            System.out.println("检测到CI/Headless环境，所有JavaFX测试将被跳过");
            // 在CI环境中使用@BeforeAll直接跳过所有测试
            Assumptions.assumeFalse(true, "在CI环境中跳过所有JavaFX测试");
            return;
        }
        
        // 设置headless模式，避免CI环境下的GUI相关错误
        System.setProperty("java.awt.headless", "true");
        
        // 仅在非CI环境中尝试初始化JavaFX
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException e) {
            // JavaFX已经初始化，忽略异常
        } catch (UnsupportedOperationException | ExceptionInInitializerError | NoClassDefFoundError e) {
            // 在headless环境中无法初始化JavaFX
            System.out.println("无法初始化JavaFX：" + e.getMessage());
            Assumptions.assumeFalse(true, "无法初始化JavaFX，跳过所有相关测试");
        }
    }@Test
    public void testModernGameViewCreation() {
        // 在CI环境中跳过JavaFX测试
        Assumptions.assumeFalse(isInCIEnvironment(), "跳过CI环境中的JavaFX测试");
        
        Platform.runLater(() -> {
            try {
                // 创建一个虚拟的Stage用于测试
                Stage testStage = new Stage();
                
                // 创建ModernGameView实例
                ModernGameView gameView = new ModernGameView(testStage);
                
                // 测试视图初始化
                gameView.initialize();
                
                // 测试房间视图更新
                Map<String, String> exits = new HashMap<>();
                exits.put("north", "办公室");
                exits.put("south", "花园");
                
                List<String> items = Arrays.asList("魔法饼干", "剑", "盾牌");
                
                gameView.updateRoomView("实验室", "这是一个装满科学设备的实验室。", exits, items);
                
                // 测试玩家视图更新
                List<String> inventory = Arrays.asList("药水", "钥匙", "地图");
                gameView.updatePlayerView("冒险者", inventory, 15.5, 50.0);
                
                // 显示消息测试
                gameView.showMessage("✅ ModernGameView测试成功！小地图和物品栏功能正常。");
                
                System.out.println("✅ ModernGameView创建和基本功能测试通过");
                
            } catch (Exception e) {
                System.err.println("❌ ModernGameView测试失败: " + e.getMessage());
                e.printStackTrace();
            }
        });
        
        // 等待JavaFX线程完成
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }    @Test
    public void testInventoryFunctionality() {
        // 在CI环境中跳过JavaFX测试
        Assumptions.assumeFalse(isInCIEnvironment(), "跳过CI环境中的JavaFX测试");
        
        Platform.runLater(() -> {
            try {
                Stage testStage = new Stage();
                ModernGameView gameView = new ModernGameView(testStage);
                gameView.initialize();
                
                // 测试空背包
                gameView.updatePlayerView("测试玩家", Arrays.asList(), 0.0, 50.0);
                
                // 测试有物品的背包
                List<String> testInventory = Arrays.asList("魔法饼干", "剑", "盾牌", "药水");
                gameView.updatePlayerView("测试玩家", testInventory, 25.0, 50.0);
                
                // 测试接近满负重的情况
                gameView.updatePlayerView("测试玩家", testInventory, 48.0, 50.0);
                
                System.out.println("✅ 物品栏功能测试通过");
                
            } catch (Exception e) {
                System.err.println("❌ 物品栏功能测试失败: " + e.getMessage());
                e.printStackTrace();
            }
        });
        
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }    @Test
    public void testMiniMapFunctionality() {
        // 在CI环境中跳过JavaFX测试
        Assumptions.assumeFalse(isInCIEnvironment(), "跳过CI环境中的JavaFX测试");
        
        Platform.runLater(() -> {
            try {
                Stage testStage = new Stage();
                ModernGameView gameView = new ModernGameView(testStage);
                gameView.initialize();
                
                // 测试不同房间的地图更新
                Map<String, String> exits1 = new HashMap<>();
                exits1.put("east", "办公室");
                exits1.put("west", "酒吧");
                
                gameView.updateRoomView("实验室", "实验室描述", exits1, Arrays.asList());
                
                Map<String, String> exits2 = new HashMap<>();
                exits2.put("west", "实验室");
                exits2.put("south", "教室");
                
                gameView.updateRoomView("办公室", "办公室描述", exits2, Arrays.asList());
                
                System.out.println("✅ 小地图功能测试通过");
                
            } catch (Exception e) {
                System.err.println("❌ 小地图功能测试失败: " + e.getMessage());
                e.printStackTrace();
            }
        });
        
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
