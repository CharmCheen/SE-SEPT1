package cn.edu.whut.sept.zuul.view.javafx;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.animation.*;
import javafx.util.Duration;

/**
 * Pokemon风格的游戏欢迎界面
 * 提供游戏启动、设置和退出功能
 * 
 * @author 现代化重构团队
 * @version 2.0
 * @since 2025-06-03
 */
public class WelcomeView {
    
    private Stage primaryStage;
    private VBox mainContainer;
    private Runnable onStartGame;
    private Timeline backgroundAnimation;
    
    public WelcomeView(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }
    
    /**
     * 设置开始游戏的回调函数
     */
    public void setOnStartGame(Runnable onStartGame) {
        this.onStartGame = onStartGame;
    }
    
    /**
     * 显示欢迎界面
     */
    public void show() {
        primaryStage.setTitle("World of Zuul - 宝可梦冒险世界");
        
        createWelcomeUI();
        
        Scene scene = new Scene(mainContainer, 800, 600);
        scene.getStylesheets().add(getClass().getResource("/css/modern-pokemon-style.css").toExternalForm());
        
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.centerOnScreen();
        primaryStage.show();
        
        // 启动背景动画
        startBackgroundAnimation();
    }
    
    /**
     * 创建欢迎界面UI
     */
    private void createWelcomeUI() {
        mainContainer = new VBox(30);
        mainContainer.getStyleClass().add("welcome-container");
        mainContainer.setAlignment(Pos.CENTER);
        mainContainer.setPadding(new Insets(50));
        
        // 设置渐变背景
        BackgroundFill backgroundFill = new BackgroundFill(
            new javafx.scene.paint.LinearGradient(
                0, 0, 0, 1, true, 
                javafx.scene.paint.CycleMethod.NO_CYCLE,
                new javafx.scene.paint.Stop(0, Color.web("#87CEEB")),
                new javafx.scene.paint.Stop(0.5, Color.web("#98FB98")),
                new javafx.scene.paint.Stop(1, Color.web("#F0E68C"))
            ),
            CornerRadii.EMPTY,
            Insets.EMPTY
        );
        mainContainer.setBackground(new Background(backgroundFill));
        
        // 游戏标题
        Label titleLabel = createGameTitle();
        
        // 游戏Logo/图标
        VBox logoContainer = createGameLogo();
        
        // 主菜单按钮
        VBox menuButtons = createMenuButtons();
        
        // 版本信息
        Label versionLabel = createVersionInfo();
        
        mainContainer.getChildren().addAll(titleLabel, logoContainer, menuButtons, versionLabel);
    }
    
    /**
     * 创建游戏标题
     */
    private Label createGameTitle() {
        Label titleLabel = new Label("World of Zuul");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 48));
        titleLabel.setTextFill(Color.web("#FF6B35"));
        
        // 添加阴影效果
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.web("#FFD700"));
        shadow.setOffsetX(3);
        shadow.setOffsetY(3);
        shadow.setRadius(10);
        titleLabel.setEffect(shadow);
        
        // 添加标题动画
        ScaleTransition scaleTransition = new ScaleTransition(Duration.seconds(2), titleLabel);
        scaleTransition.setFromX(0.8);
        scaleTransition.setFromY(0.8);
        scaleTransition.setToX(1.1);
        scaleTransition.setToY(1.1);
        scaleTransition.setCycleCount(Timeline.INDEFINITE);
        scaleTransition.setAutoReverse(true);
        scaleTransition.play();
        
        return titleLabel;
    }
    
    /**
     * 创建游戏Logo
     */
    private VBox createGameLogo() {
        VBox logoContainer = new VBox(10);
        logoContainer.setAlignment(Pos.CENTER);
        
        // 尝试加载游戏Logo
        try {
            ImageView logoImage = new ImageView();
            Image logo = new Image(getClass().getResourceAsStream("/images/ui/game_logo.png"));
            logoImage.setImage(logo);
            logoImage.setFitWidth(200);
            logoImage.setFitHeight(150);
            logoImage.setPreserveRatio(true);
            logoContainer.getChildren().add(logoImage);
        } catch (Exception e) {
            // 如果没有Logo图片，使用文本替代
            Label logoText = new Label("🏰⚔️🎮");
            logoText.setFont(Font.font(72));
            logoContainer.getChildren().add(logoText);
        }
        
        // 副标题
        Label subtitle = new Label("宝可梦风格冒险游戏");
        subtitle.setFont(Font.font("Arial", FontWeight.NORMAL, 18));
        subtitle.setTextFill(Color.web("#4169E1"));
        logoContainer.getChildren().add(subtitle);
        
        return logoContainer;
    }
    
    /**
     * 创建主菜单按钮
     */
    private VBox createMenuButtons() {
        VBox buttonContainer = new VBox(15);
        buttonContainer.setAlignment(Pos.CENTER);
        buttonContainer.setPrefWidth(300);
          // 开始游戏按钮
        Button startButton = createMenuButton("🎮 开始新游戏", () -> {
            System.out.println("🎮 开始游戏按钮被点击！");
            if (onStartGame != null) {
                System.out.println("✅ onStartGame回调存在，正在调用...");
                stopBackgroundAnimation();
                onStartGame.run();
            } else {
                System.err.println("❌ onStartGame回调为null！");
                javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
                alert.setTitle("错误");
                alert.setHeaderText("游戏启动失败");
                alert.setContentText("游戏回调未正确设置！");
                alert.showAndWait();
            }
        });
        startButton.getStyleClass().add("start-game-button");
        
        // 加载游戏按钮
        Button loadButton = createMenuButton("📁 加载游戏", () -> {
            showNotImplementedDialog("加载游戏功能");
        });
        
        // 游戏设置按钮
        Button settingsButton = createMenuButton("⚙️ 游戏设置", () -> {
            showGameSettings();
        });
        
        // 帮助按钮
        Button helpButton = createMenuButton("❓ 游戏帮助", () -> {
            showGameHelp();
        });
        
        // 退出游戏按钮
        Button exitButton = createMenuButton("🚪 退出游戏", () -> {
            Platform.exit();
        });
        exitButton.getStyleClass().add("exit-button");
        
        buttonContainer.getChildren().addAll(startButton, loadButton, settingsButton, helpButton, exitButton);
        
        return buttonContainer;
    }
    
    /**
     * 创建菜单按钮
     */
    private Button createMenuButton(String text, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add("welcome-menu-button");
        button.setPrefWidth(250);
        button.setPrefHeight(50);
        button.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        
        // 悬停效果
        button.setOnMouseEntered(e -> {
            ScaleTransition scale = new ScaleTransition(Duration.millis(100), button);
            scale.setToX(1.05);
            scale.setToY(1.05);
            scale.play();
        });
        
        button.setOnMouseExited(e -> {
            ScaleTransition scale = new ScaleTransition(Duration.millis(100), button);
            scale.setToX(1.0);
            scale.setToY(1.0);
            scale.play();
        });
        
        button.setOnAction(e -> action.run());
        
        return button;
    }
    
    /**
     * 创建版本信息
     */
    private Label createVersionInfo() {
        Label versionLabel = new Label("版本 2.0 - 现代化宝可梦风格界面");
        versionLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        versionLabel.setTextFill(Color.web("#708090"));
        return versionLabel;
    }
    
    /**
     * 启动背景动画
     */
    private void startBackgroundAnimation() {
        backgroundAnimation = new Timeline(
            new KeyFrame(Duration.seconds(5), e -> {
                // 背景颜色循环变化
                BackgroundFill backgroundFill = new BackgroundFill(
                    new javafx.scene.paint.LinearGradient(
                        0, 0, 0, 1, true, 
                        javafx.scene.paint.CycleMethod.NO_CYCLE,
                        new javafx.scene.paint.Stop(0, Color.web("#FFB6C1")),
                        new javafx.scene.paint.Stop(0.5, Color.web("#98FB98")),
                        new javafx.scene.paint.Stop(1, Color.web("#87CEEB"))
                    ),
                    CornerRadii.EMPTY,
                    Insets.EMPTY
                );
                mainContainer.setBackground(new Background(backgroundFill));
            }),
            new KeyFrame(Duration.seconds(10), e -> {
                BackgroundFill backgroundFill = new BackgroundFill(
                    new javafx.scene.paint.LinearGradient(
                        0, 0, 0, 1, true, 
                        javafx.scene.paint.CycleMethod.NO_CYCLE,
                        new javafx.scene.paint.Stop(0, Color.web("#87CEEB")),
                        new javafx.scene.paint.Stop(0.5, Color.web("#98FB98")),
                        new javafx.scene.paint.Stop(1, Color.web("#F0E68C"))
                    ),
                    CornerRadii.EMPTY,
                    Insets.EMPTY
                );
                mainContainer.setBackground(new Background(backgroundFill));
            })
        );
        backgroundAnimation.setCycleCount(Timeline.INDEFINITE);
        backgroundAnimation.play();
    }
    
    /**
     * 停止背景动画
     */
    private void stopBackgroundAnimation() {
        if (backgroundAnimation != null) {
            backgroundAnimation.stop();
        }
    }
    
    /**
     * 显示未实现功能对话框
     */
    private void showNotImplementedDialog(String feature) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle("功能提示");
        alert.setHeaderText(null);
        alert.setContentText(feature + "功能正在开发中，敬请期待！");
        alert.showAndWait();
    }
    
    /**
     * 显示游戏设置
     */
    private void showGameSettings() {
        Stage settingsStage = new Stage();
        settingsStage.setTitle("游戏设置");
        
        VBox settingsContainer = new VBox(20);
        settingsContainer.setPadding(new Insets(30));
        settingsContainer.setAlignment(Pos.CENTER);
        
        Label settingsTitle = new Label("🎛️ 游戏设置");
        settingsTitle.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        
        Label soundLabel = new Label("🔊 音效音量: 50%");
        Label musicLabel = new Label("🎵 背景音乐: 开启");
        Label difficultyLabel = new Label("⚡ 游戏难度: 普通");
        
        Button closeButton = new Button("关闭");
        closeButton.setOnAction(e -> settingsStage.close());
        
        settingsContainer.getChildren().addAll(settingsTitle, soundLabel, musicLabel, difficultyLabel, closeButton);
        
        Scene settingsScene = new Scene(settingsContainer, 400, 300);
        settingsScene.getStylesheets().add(getClass().getResource("/css/modern-pokemon-style.css").toExternalForm());
        
        settingsStage.setScene(settingsScene);
        settingsStage.setResizable(false);
        settingsStage.show();
    }
    
    /**
     * 显示游戏帮助
     */
    private void showGameHelp() {
        Stage helpStage = new Stage();
        helpStage.setTitle("游戏帮助");
        
        VBox helpContainer = new VBox(15);
        helpContainer.setPadding(new Insets(30));
        
        Label helpTitle = new Label("🆘 游戏帮助");
        helpTitle.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        
        javafx.scene.control.TextArea helpText = new javafx.scene.control.TextArea();
        helpText.setEditable(false);
        helpText.setPrefWidth(500);
        helpText.setPrefHeight(300);
        helpText.setWrapText(true);
        helpText.setText(
            "欢迎来到 World of Zuul 宝可梦风格冒险游戏！\n\n" +
            "🎮 游戏操作：\n" +
            "• 使用方向按钮（⬆⬇⬅➡🔼🔽）进行移动\n" +
            "• 双击房间物品进行拾取\n" +
            "• 使用动作按钮进行观察、返回等操作\n" +
            "• 按 M 键打开游戏菜单\n\n" +
            "🎒 背包系统：\n" +
            "• 双击背包物品进行丢弃\n" +
            "• 使用\"使用\"按钮来使用物品\n" +
            "• 注意负重限制\n\n" +
            "🗺️ 地图导航：\n" +
            "• 查看小地图了解当前位置\n" +
            "• 点击地图展开按钮查看更大地图\n\n" +
            "⚡ 特殊功能：\n" +
            "• 实时天气系统\n" +
            "• 游戏时间显示\n" +
            "• 经验值和等级系统\n" +
            "• 动态状态效果\n\n" +
            "祝您游戏愉快！"
        );
        
        Button closeButton = new Button("关闭");
        closeButton.setOnAction(e -> helpStage.close());
        
        helpContainer.getChildren().addAll(helpTitle, helpText, closeButton);
        
        Scene helpScene = new Scene(helpContainer, 550, 450);
        helpScene.getStylesheets().add(getClass().getResource("/css/modern-pokemon-style.css").toExternalForm());
        
        helpStage.setScene(helpScene);
        helpStage.setResizable(false);
        helpStage.show();
    }
}
