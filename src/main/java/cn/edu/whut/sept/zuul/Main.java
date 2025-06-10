package cn.edu.whut.sept.zuul;

import cn.edu.whut.sept.zuul.controller.CommandController;
import cn.edu.whut.sept.zuul.factory.GameComponentFactory;
import cn.edu.whut.sept.zuul.factory.ViewType;
import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.model.service.GameServiceImpl;
import cn.edu.whut.sept.zuul.view.javafx.JavaFXApp;

/**
 * 游戏主入口
 * 
 * 版本更新说明：
 * - 使用新的工厂模式创建游戏组件
 * - 支持更多命令行参数选项
 * - 增加了错误处理和帮助信息
 * 
 * @author 原开发团队 + 工厂模式重构团队
 * @version 1.1
 * @since 2025-05-26
 */
public class Main {

    /**
     * 程序入口点
     * 
     * 支持的命令行参数：
     * - 无参数：控制台模式
     * - --gui, -g：Swing图形界面模式
     * - --console, -c：明确指定控制台模式
     * - --javafx, -fx：JavaFX模式
     * - --help, -h：显示帮助信息
     * 
     * @param args 命令行参数
     */    public static void main(String[] args) {
        try {
            // 检查是否需要显示帮助信息
            if (needsHelp(args)) {
                GameComponentFactory.printUsage();
                return;
            }
            
            // 检测视图类型
            ViewType viewType = GameComponentFactory.detectViewType(args);
            
            // 如果是JavaFX模式，启动JavaFX应用程序
            if (viewType == ViewType.JAVAFX) {
                JavaFXApp.launchJavaFXGame(args);
                return;
            }
            
            // 创建游戏服务
            GameService gameService = new GameServiceImpl();
            
            // 使用工厂模式创建游戏组件（推荐方式）
            CommandController controller = GameComponentFactory.createGameComponents(gameService, args);
            
            // 开始游戏
            controller.play();
            
        } catch (Exception e) {
            System.err.println("游戏启动失败: " + e.getMessage());
            e.printStackTrace();
            
            // 显示帮助信息
            System.out.println("\n请检查命令行参数，或使用 --help 查看使用说明");
            System.exit(1);
        }
    }
    
    /**
     * 检查是否需要显示帮助信息
     * 
     * @param args 命令行参数
     * @return 如果需要显示帮助信息返回true
     */
    private static boolean needsHelp(String[] args) {
        if (args == null || args.length == 0) {
            return false;
        }
        
        for (String arg : args) {
            if ("--help".equals(arg) || "-h".equals(arg)) {
                return true;
            }
        }
        return false;
    }
}
