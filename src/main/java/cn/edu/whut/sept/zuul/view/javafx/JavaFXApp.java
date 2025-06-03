package cn.edu.whut.sept.zuul.view.javafx;

import cn.edu.whut.sept.zuul.controller.CommandController;
import cn.edu.whut.sept.zuul.factory.GameComponentFactory;
import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.model.service.GameServiceImpl;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

/**
 * JavaFX应用程序主类
 * 负责启动JavaFX版本的游戏客户端
 * 
 * @author JavaFX重构团队
 * @version 1.0
 * @since 2025-05-28
 */
public class JavaFXApp extends Application {
      private CommandController controller;
    private ModernGameView view;
    
    @Override
    public void start(Stage primaryStage) {
        try {
            // 创建现代化游戏视图并设置主舞台
            view = new ModernGameView(primaryStage);
            
            // 创建游戏服务
            GameService gameService = new GameServiceImpl();
            
            // 创建控制器
            controller = GameComponentFactory.createController(gameService, view);
            
            // 初始化视图
            view.initialize();
            
            // 设置窗口关闭事件
            primaryStage.setOnCloseRequest(event -> {
                // 优雅关闭游戏
                if (controller != null) {
                    // 这里可以添加保存游戏状态的逻辑
                }
                Platform.exit();
                System.exit(0);
            });
            
            // 在新线程中启动游戏逻辑
            Thread gameThread = new Thread(() -> {
                try {
                    controller.play();
                } catch (Exception e) {
                    e.printStackTrace();
                    Platform.runLater(() -> {
                        view.showError("游戏运行时发生错误: " + e.getMessage());
                    });
                }
            });
            
            gameThread.setDaemon(true);
            gameThread.setName("GameLogicThread");
            gameThread.start();
            
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("JavaFX应用启动失败: " + e.getMessage());
            Platform.exit();
        }
    }
    
    @Override
    public void stop() throws Exception {
        // 应用程序关闭时的清理工作
        if (view != null) {
            view.close();
        }
        super.stop();
    }
    
    /**
     * JavaFX应用程序入口点
     * 
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        // 设置JavaFX系统属性（如果需要）
        System.setProperty("javafx.preloader", "");
        
        // 启动JavaFX应用程序
        launch(args);
    }
    
    /**
     * 启动JavaFX游戏的静态方法
     * 用于从Main类调用
     * 
     * @param args 命令行参数
     */
    public static void launchJavaFXGame(String[] args) {
        // 检查JavaFX运行时是否可用
        try {
            Class.forName("javafx.application.Application");
            launch(args);
        } catch (ClassNotFoundException e) {
            System.err.println("错误: JavaFX运行时不可用。");
            System.err.println("请确保您使用的是包含JavaFX的JDK版本，或正确配置了JavaFX模块路径。");
            System.err.println("运行命令示例: java --module-path /path/to/javafx/lib --add-modules javafx.controls,javafx.fxml -jar game.jar --javafx");
            System.exit(1);
        } catch (Exception e) {
            System.err.println("JavaFX启动失败: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
