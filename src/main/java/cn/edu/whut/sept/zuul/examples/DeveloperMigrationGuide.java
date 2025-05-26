package cn.edu.whut.sept.zuul.examples;

import cn.edu.whut.sept.zuul.controller.CommandController;
import cn.edu.whut.sept.zuul.factory.GameComponentFactory;
import cn.edu.whut.sept.zuul.factory.ViewType;
import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.view.ConsoleView;
import cn.edu.whut.sept.zuul.view.GameView;
import cn.edu.whut.sept.zuul.view.SwingView;

/**
 * 开发者迁移指南和最佳实践示例
 * 
 * 本类展示了如何从现有的直接构造方式迁移到推荐的工厂模式，
 * 同时保持代码的向后兼容性。
 * 
 * 🎯 目标：
 * 1. 提供清晰的迁移路径
 * 2. 展示新旧接口的对比
 * 3. 说明最佳实践
 * 4. 演示测试友好的用法
 * 
 * @author 工厂模式重构团队
 * @version 1.0
 * @since 2025-05-26
 */
public class DeveloperMigrationGuide {
    
    /**
     * ❌ 旧方式1：直接构造（仍然支持，但不推荐）
     * 
     * 问题：
     * - 硬编码了具体的视图类型
     * - 无法通过配置切换界面模式
     * - 测试时难以模拟不同视图类型
     */
    @Deprecated
    public void oldWayDirect(GameService gameService) {
        // 控制台模式
        GameView consoleView = new ConsoleView();
        CommandController consoleController = new CommandController(gameService, consoleView);
        consoleController.play();
        
        // GUI模式
        GameView swingView = new SwingView();
        CommandController guiController = new CommandController(gameService, swingView);
        guiController.play();
    }
    
    /**
     * ✅ 新方式1：使用工厂方法指定类型（推荐）
     * 
     * 优势：
     * - 类型安全，避免字符串硬编码
     * - 统一的创建接口
     * - 便于配置和测试
     */
    public void newWayWithType(GameService gameService) {
        // 控制台模式
        CommandController consoleController = GameComponentFactory.createController(
            gameService, 
            ViewType.CONSOLE
        );
        consoleController.play();
        
        // GUI模式
        CommandController guiController = GameComponentFactory.createController(
            gameService, 
            ViewType.SWING
        );
        guiController.play();
    }
    
    /**
     * ✅ 新方式2：命令行参数自动检测（最佳实践）
     * 
     * 优势：
     * - 用户可通过命令行选择界面模式
     * - 自动回退机制保证程序稳定性
     * - 减少硬编码，提高灵活性
     */
    public void bestPracticeAutoDetect(GameService gameService, String[] args) {
        // 一键创建，自动处理所有配置
        CommandController controller = GameComponentFactory.createGameComponents(gameService, args);
        controller.play();
    }
    
    /**
     * ✅ 新方式3：兼容现有接口（过渡期使用）
     * 
     * 说明：
     * - 如果你已经有了GameView实例，仍可使用现有方式
     * - 工厂方法提供了统一的创建入口
     * - 便于逐步迁移现有代码
     */
    public void compatibilityMode(GameService gameService) {
        // 先创建视图
        GameView view = GameComponentFactory.createView(ViewType.CONSOLE);
        
        // 使用兼容接口创建控制器
        CommandController controller = GameComponentFactory.createController(gameService, view);
        controller.play();
    }
    
    /**
     * 🧪 测试代码最佳实践
     * 
     * 工厂模式使测试更加灵活和可控
     */
    public void testingBestPractices() {
        // 示例：测试不同视图类型的控制器行为
        GameService mockGameService = createMockGameService();
        
        // 测试控制台模式
        testControllerWithViewType(mockGameService, ViewType.CONSOLE);
        
        // 测试GUI模式
        testControllerWithViewType(mockGameService, ViewType.SWING);
    }
    
    /**
     * 📋 配置驱动的游戏启动（高级用法）
     * 
     * 展示如何通过配置文件或环境变量控制界面类型
     */
    public void configDrivenStartup(GameService gameService) {
        // 从配置读取视图类型
        String configViewType = System.getProperty("game.view.type", "console");
        ViewType viewType = ViewType.fromString(configViewType);
        
        // 检查可用性，自动回退
        if (!GameComponentFactory.isViewTypeAvailable(viewType)) {
            System.out.println("配置的视图类型不可用，使用默认控制台模式");
            viewType = ViewType.CONSOLE;
        }
        
        CommandController controller = GameComponentFactory.createController(gameService, viewType);
        controller.play();
    }
    
    /**
     * 🔧 开发环境vs生产环境差异化配置
     */
    public void environmentSpecificConfig(GameService gameService) {
        String environment = System.getProperty("game.environment", "production");
        ViewType viewType;
        
        switch (environment.toLowerCase()) {
            case "development":
            case "dev":
                // 开发环境默认使用GUI，方便调试
                viewType = ViewType.SWING;
                break;
            case "test":
                // 测试环境使用控制台，便于自动化
                viewType = ViewType.CONSOLE;
                break;
            case "production":
            default:
                // 生产环境根据命令行参数决定
                viewType = GameComponentFactory.detectViewType(new String[]{});
                break;
        }
        
        CommandController controller = GameComponentFactory.createController(gameService, viewType);
        controller.play();
    }
    
    /**
     * 📊 性能监控和错误处理示例
     */
    public void productionReadyExample(GameService gameService, String[] args) {
        try {
            long startTime = System.currentTimeMillis();
            
            // 显示启动信息
            ViewType detectedType = GameComponentFactory.detectViewType(args);
            System.out.println("检测到视图类型: " + detectedType.getDisplayName());
            
            // 创建并启动游戏
            CommandController controller = GameComponentFactory.createGameComponents(gameService, args);
            
            long initTime = System.currentTimeMillis() - startTime;
            System.out.println("游戏初始化完成，耗时: " + initTime + "ms");
            
            controller.play();
            
        } catch (Exception e) {
            System.err.println("游戏启动失败: " + e.getMessage());
            
            // 尝试使用安全的控制台模式
            System.out.println("尝试使用安全模式启动...");
            try {
                CommandController safeController = GameComponentFactory.createController(
                    gameService, 
                    ViewType.CONSOLE
                );
                safeController.play();
            } catch (Exception safeException) {
                System.err.println("安全模式启动也失败: " + safeException.getMessage());
                System.exit(1);
            }
        }
    }
    
    // === 辅助方法 ===
    
    private GameService createMockGameService() {
        // 这里应该返回Mock对象或测试用的GameService实现
        return null; // 实际测试时需要实现
    }
    
    private void testControllerWithViewType(GameService gameService, ViewType viewType) {
        try {
            CommandController controller = GameComponentFactory.createController(gameService, viewType);
            System.out.println("✅ " + viewType.getDisplayName() + " 测试通过");
        } catch (Exception e) {
            System.out.println("❌ " + viewType.getDisplayName() + " 测试失败: " + e.getMessage());
        }
    }
    
    /**
     * 🚀 快速开始示例
     * 
     * 新开发者可以直接复制这个方法作为起点
     */
    public static void quickStart(GameService gameService, String[] args) {
        // 一行代码启动游戏，自动处理所有配置
        GameComponentFactory.createGameComponents(gameService, args).play();
    }
    
    /**
     * 📝 迁移检查清单
     * 
     * 开发者在迁移时可以参考这个清单：
     * 
     * ✅ 现有代码是否仍然工作？
     * ✅ 是否使用了推荐的工厂方法？
     * ✅ 是否支持命令行参数？
     * ✅ 是否有适当的错误处理？
     * ✅ 测试代码是否使用了类型安全的接口？
     * ✅ 是否考虑了不同环境的配置需求？
     */
}
