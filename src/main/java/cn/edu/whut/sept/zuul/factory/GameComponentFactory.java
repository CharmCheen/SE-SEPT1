package cn.edu.whut.sept.zuul.factory;

import cn.edu.whut.sept.zuul.controller.CommandController;
import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.view.ConsoleView;
import cn.edu.whut.sept.zuul.view.GameView;
import cn.edu.whut.sept.zuul.view.SwingView;
import cn.edu.whut.sept.zuul.view.javafx.JavaFXView;

/**
 * 游戏组件工厂类
 * 提供统一的游戏组件创建接口，支持不同类型的视图和控制器
 * 
 * 设计原则：
 * 1. 向后兼容：现有的直接构造方式仍然有效
 * 2. 类型安全：通过枚举避免字符串硬编码
 * 3. 扩展友好：新增视图类型只需修改工厂类
 * 4. 职责单一：专门负责对象创建和配置
 * 
 * @author 工厂模式重构团队
 * @version 1.0
 * @since 2025-05-26
 */
public class GameComponentFactory {
    
    /**
     * 私有构造函数，防止实例化
     * 该类设计为静态工具类
     */
    private GameComponentFactory() {
        throw new UnsupportedOperationException("工厂类不支持实例化");
    }
    
    /**
     * 创建游戏视图对象
     * 
     * @param viewType 视图类型
     * @return 对应类型的游戏视图实例
     * @throws IllegalArgumentException 如果视图类型不支持
     */    public static GameView createView(ViewType viewType) {
        switch (viewType) {
            case CONSOLE:
                return new ConsoleView();
            case SWING:
                return new SwingView();
            case JAVAFX:
                if (!isJavaFXAvailable()) {
                    throw new UnsupportedOperationException("JavaFX不可用。请确保运行时环境包含JavaFX模块。");
                }
                return new JavaFXView();
            default:
                throw new IllegalArgumentException("不支持的视图类型: " + viewType);
        }
    }
    
    /**
     * 创建命令控制器（推荐方式）
     * 自动创建对应类型的视图并配置控制器
     * 
     * @param gameService 游戏服务实例
     * @param viewType 视图类型
     * @return 配置完成的命令控制器
     */
    public static CommandController createController(GameService gameService, ViewType viewType) {
        GameView view = createView(viewType);
        return new CommandController(gameService, view);
    }
    
    /**
     * 创建命令控制器（兼容现有接口）
     * 保持与现有代码的兼容性
     * 
     * @param gameService 游戏服务实例
     * @param view 游戏视图实例
     * @return 命令控制器
     */
    public static CommandController createController(GameService gameService, GameView view) {
        return new CommandController(gameService, view);
    }
    
    /**
     * 从命令行参数自动检测视图类型
     * 支持常用的命令行参数格式
     *     * 支持的参数：
     * - --gui, -g: Swing图形界面
     * - --console, -c: 控制台界面
     * - --javafx, -fx: JavaFX界面
     * - 无参数: 默认控制台界面
     * 
     * @param args 命令行参数数组
     * @return 检测到的视图类型
     */
    public static ViewType detectViewType(String[] args) {
        if (args == null || args.length == 0) {
            return ViewType.CONSOLE;
        }
        
        for (String arg : args) {
            String normalizedArg = arg.toLowerCase().trim();
            switch (normalizedArg) {
                case "--gui":
                case "-g":
                case "--swing":
                    return ViewType.SWING;
                case "--console":
                case "-c":
                case "--text":
                    return ViewType.CONSOLE;
                case "--javafx":
                case "-fx":
                case "--jfx":
                    return ViewType.JAVAFX;
            }
        }
        
        return ViewType.CONSOLE; // 默认返回控制台模式
    }
    
    /**
     * 获取所有支持的视图类型
     * 
     * @return 视图类型数组
     */
    public static ViewType[] getSupportedViewTypes() {
        return ViewType.values();
    }
      /**
     * 检查指定的视图类型是否可用
     * 
     * @param viewType 要检查的视图类型
     * @return 如果可用返回true，否则返回false
     */
    public static boolean isViewTypeAvailable(ViewType viewType) {
        try {
            // 对于JavaFX，我们检查类是否存在而不是创建实例
            if (viewType == ViewType.JAVAFX) {
                return isJavaFXAvailable();
            }
            createView(viewType);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
      /**
     * 检查JavaFX是否可用
     * 
     * @return 如果JavaFX可用返回true，否则返回false
     */
    private static boolean isJavaFXAvailable() {
        try {
            Class.forName("javafx.application.Application");
            Class.forName("javafx.scene.Scene");
            // 尝试创建一个Platform实例来确保运行时真正可用
            Class.forName("javafx.application.Platform");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
    
    /**
     * 创建完整的游戏组件集合（一键创建）
     * 适用于简单的游戏启动场景
     * 
     * @param gameService 游戏服务实例
     * @param args 命令行参数
     * @return 配置完成的命令控制器
     */
    public static CommandController createGameComponents(GameService gameService, String[] args) {
        ViewType viewType = detectViewType(args);
        
        // 如果检测到不可用的视图类型，回退到控制台模式
        if (!isViewTypeAvailable(viewType)) {
            System.out.println("警告: " + viewType.getDisplayName() + " 当前不可用，回退到控制台模式");
            viewType = ViewType.CONSOLE;
        }
        
        System.out.println("启动游戏: " + viewType.getDisplayName());
        return createController(gameService, viewType);
    }
    
    /**
     * 显示工厂使用帮助信息
     */
    public static void printUsage() {
        System.out.println("=== 游戏启动参数说明 ===");
        System.out.println("java Game [选项]");
        System.out.println();
        System.out.println("选项:");
        System.out.println("  --console, -c     使用控制台文本界面（默认）");
        System.out.println("  --gui, -g         使用Swing图形界面");
        System.out.println("  --javafx, -fx     使用JavaFX界面");
        System.out.println();
        System.out.println("示例:");
        System.out.println("  java Game                # 控制台模式");
        System.out.println("  java Game --gui          # Swing GUI模式");
        System.out.println("  java Game --javafx       # JavaFX模式");
        System.out.println();
        
        System.out.println("当前支持的视图类型:");
        for (ViewType type : ViewType.values()) {
            String status = isViewTypeAvailable(type) ? "✅ 可用" : "🚧 开发中";
            System.out.printf("  %-15s %s - %s%n", 
                type.getDisplayName(), status, type.getDescription());
        }
    }
}
