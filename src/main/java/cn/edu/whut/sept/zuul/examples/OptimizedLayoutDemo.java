package cn.edu.whut.sept.zuul.examples;

import cn.edu.whut.sept.zuul.controller.OptimizedGameController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * 优化布局演示主类
 * 用于展示优化后的界面效果
 */
public class OptimizedLayoutDemo extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // 加载FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/optimized-game-layout.fxml"));
            Parent root = loader.load();
            
            // 获取控制器
            OptimizedGameController controller = loader.getController();
            
            // 设置场景
            Scene scene = new Scene(root, 1400, 900);
            
            // 设置舞台
            primaryStage.setTitle("World of Zuul - Pokemon版 (优化布局)");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(1200);
            primaryStage.setMinHeight(800);
            
            // 显示舞台
            primaryStage.show();
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 主方法
     */
    public static void main(String[] args) {
        launch(args);
    }
}
