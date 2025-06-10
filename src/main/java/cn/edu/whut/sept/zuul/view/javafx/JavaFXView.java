package cn.edu.whut.sept.zuul.view.javafx;

import cn.edu.whut.sept.zuul.view.GameView;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * JavaFX图形界面视图实现
 * 提供现代化的游戏界面体验
 * 
 * @author JavaFX重构团队
 * @version 1.0
 * @since 2025-05-28
 */
public class JavaFXView implements GameView {
    
    private Stage primaryStage;
    private TextArea messageArea;
    private TextField commandField;
    private Label roomNameLabel;
    private TextArea roomDescriptionArea;
    private ListView<String> exitsListView;
    private ListView<String> itemsListView;
    private ListView<String> inventoryListView;
    private Label playerInfoLabel;
    private ProgressBar weightProgressBar;
    private Label statusLabel;
    private ProgressBar gameStatusBar;
    
    // 命令队列，用于在JavaFX线程和游戏线程之间传递命令
    private final BlockingQueue<String> commandQueue = new LinkedBlockingQueue<>();
    
    private javafx.scene.canvas.Canvas miniMapCanvas;
    private javafx.scene.layout.StackPane miniMapPane;
    
    private RichTextMessageArea richTextArea; // 添加富文本消息区域属性
    
    // 主题类型
    private enum Theme {
        LIGHT, DARK
    }
    
    private Theme currentTheme = Theme.DARK; // 默认使用深色主题
    
    /**
     * 构造函数
     * 
     * @param primaryStage 主舞台
     */
    public JavaFXView(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }
    
    /**
     * 默认构造函数
     * 用于工厂模式创建，需要后续设置Stage
     */
    public JavaFXView() {
        // 将在JavaFXApp中设置Stage
    }
    
    /**
     * 设置主舞台
     * 
     * @param primaryStage 主舞台
     */
    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }
    
    @Override
    public void initialize() {
        Platform.runLater(this::createUI);
    }
    
    /**
     * 创建用户界面
     */    private void createUI() {
        if (primaryStage == null) {
            throw new IllegalStateException("Primary stage not set. Call setPrimaryStage() first.");
        }
        
        primaryStage.setTitle("World of Zuul - 冒险游戏");
        
        // 创建主布局
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));
        root.setStyle("-fx-background-color: #f7f9fc;");
        
        // 顶部：房间信息
        VBox topSection = createRoomInfoSection();
        root.setTop(topSection);
        
        // 中间：游戏信息和玩家信息
        HBox centerSection = createCenterSection();
        root.setCenter(centerSection);
        
        // 底部：命令输入和快捷操作区域
        VBox bottomSection = createCommandSection();
        root.setBottom(bottomSection);
        
        // 创建场景并显示
        javafx.scene.Scene scene = new javafx.scene.Scene(root, 1100, 750);
        scene.getStylesheets().add(getClass().getResource("/css/game-styles-improved.css").toExternalForm());
        
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(650);
        primaryStage.show();
        
        // 设置焦点到命令输入框
        commandField.requestFocus();
        
        // 设置应用程序图标(如果有)
        try {
            // javafx.scene.image.Image appIcon = new javafx.scene.image.Image(getClass().getResourceAsStream("/images/app_icon.png"));
            // primaryStage.getIcons().add(appIcon);
        } catch (Exception e) {
            // 图标加载失败不影响程序运行
            System.err.println("无法加载应用图标: " + e.getMessage());
        }
    }
      /**
     * 创建房间信息区域
     */
    private VBox createRoomInfoSection() {
        VBox roomSection = new VBox(15);
        roomSection.setPadding(new Insets(15));
        roomSection.getStyleClass().add("room-panel");
        
        // 房间名称和描述部分
        VBox roomInfoBox = new VBox(10);
        
        roomNameLabel = new Label("当前位置");
        roomNameLabel.getStyleClass().add("room-title");
        
        roomDescriptionArea = new TextArea();
        roomDescriptionArea.setEditable(false);
        roomDescriptionArea.setPrefRowCount(3);
        roomDescriptionArea.setWrapText(true);
        roomDescriptionArea.getStyleClass().add("room-description");
        
        roomInfoBox.getChildren().addAll(roomNameLabel, roomDescriptionArea);
          // 出口和物品部分
        HBox roomDetailsBox = new HBox(20);
        roomDetailsBox.setPrefHeight(130);
        
        // 小地图区域
        VBox mapBox = new VBox(5);
        mapBox.setPrefWidth(150);
        Label mapLabel = new Label("小地图");
        mapLabel.getStyleClass().add("section-header");
        
        // 创建小地图画布
        miniMapCanvas = new javafx.scene.canvas.Canvas(130, 130);
        miniMapPane = new javafx.scene.layout.StackPane(miniMapCanvas);
        miniMapPane.getStyleClass().add("mini-map");
        miniMapPane.setMinSize(130, 100);
        miniMapPane.setMaxSize(130, 100);
        
        // 初始化小地图
        initializeMiniMap();
        
        mapBox.getChildren().addAll(mapLabel, miniMapPane);
        
        // 出口列表
        VBox exitsBox = new VBox(5);
        Label exitsLabel = new Label("可用出口");
        exitsLabel.getStyleClass().add("section-header");
        exitsListView = new ListView<>();
        exitsListView.setPrefHeight(100);
        exitsListView.getStyleClass().add("exit-list");
        
        // 添加出口双击事件
        exitsListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                String selectedExit = exitsListView.getSelectionModel().getSelectedItem();
                if (selectedExit != null) {
                    // 从类似 "north -> Office" 的格式中提取方向
                    String direction = selectedExit.split(" ->")[0].trim();
                    sendCommand("go " + direction);
                }
            }
        });
          exitsBox.getChildren().addAll(exitsLabel, exitsListView);
        HBox.setHgrow(exitsBox, Priority.ALWAYS);
        
        // 房间物品列表
        VBox itemsBox = new VBox(5);
        Label itemsLabel = new Label("房间物品");
        itemsLabel.getStyleClass().add("section-header");
        itemsListView = new ListView<>();
        itemsListView.setPrefHeight(100);
        itemsListView.getStyleClass().add("item-list");
          // 添加物品双击事件
        itemsListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                String selectedItem = itemsListView.getSelectionModel().getSelectedItem();
                if (selectedItem != null && !selectedItem.startsWith("[")) {
                    // 修复bug：去除显示用的图标，只发送物品名称
                    String itemName = selectedItem.replaceFirst("^📦 ", "");
                    sendCommand("take " + itemName);
                }
            }
        });
        
        // 添加右键菜单
        ContextMenu itemsContextMenu = new ContextMenu();
        MenuItem takeItem = new MenuItem("拾取物品");
        MenuItem lookItem = new MenuItem("查看物品");
          takeItem.setOnAction(e -> {
            String selectedItem = itemsListView.getSelectionModel().getSelectedItem();
            if (selectedItem != null && !selectedItem.startsWith("[")) {
                // 修复bug：去除显示用的图标，只发送物品名称
                String itemName = selectedItem.replaceFirst("^📦 ", "");
                sendCommand("take " + itemName);
            }
        });
        
        lookItem.setOnAction(e -> {
            String selectedItem = itemsListView.getSelectionModel().getSelectedItem();
            if (selectedItem != null && !selectedItem.startsWith("[")) {
                // 修复bug：去除显示用的图标，只发送物品名称
                String itemName = selectedItem.replaceFirst("^📦 ", "");
                sendCommand("look " + itemName);
            }
        });
        
        itemsContextMenu.getItems().addAll(takeItem, lookItem);
        itemsListView.setContextMenu(itemsContextMenu);
        
        itemsBox.getChildren().addAll(itemsLabel, itemsListView);
        HBox.setHgrow(itemsBox, Priority.ALWAYS);
          roomDetailsBox.getChildren().addAll(mapBox, exitsBox, itemsBox);
        
        roomSection.getChildren().addAll(roomInfoBox, roomDetailsBox);
        VBox.setMargin(roomDetailsBox, new Insets(5, 0, 0, 0));
        
        return roomSection;
    }
      /**
     * 创建中间区域（消息显示和玩家信息）
     */
    private HBox createCenterSection() {
        HBox centerSection = new HBox(20);
        centerSection.setPadding(new Insets(15, 0, 15, 0));
          // 左侧：消息显示区域
        VBox messageSection = new VBox(10);
        Label messageLabel = new Label("游戏信息");
        messageLabel.getStyleClass().add("section-header");
        
        // 创建富文本消息区域
        richTextArea = new RichTextMessageArea();
        richTextArea.setPrefHeight(400);
        richTextArea.setPrefWidth(500);
        richTextArea.getStyleClass().add("rich-text-area");
        
        // 保留原始TextArea用于兼容性
        messageArea = new TextArea();
        messageArea.setEditable(false);
        messageArea.setWrapText(true);
        messageArea.setPrefRowCount(15);
        messageArea.setVisible(false);
        messageArea.setManaged(false);
        messageArea.getStyleClass().add("message-area");
        
        messageSection.getChildren().addAll(messageLabel, richTextArea);
        
        // 右侧：玩家信息
        VBox playerSection = createPlayerInfoSection();
        
        centerSection.getChildren().addAll(messageSection, playerSection);
        HBox.setHgrow(messageSection, Priority.ALWAYS);
        
        return centerSection;
    }
    
    /**
     * 创建玩家信息区域
     */
    private VBox createPlayerInfoSection() {
        VBox playerSection = new VBox(15);
        playerSection.setPrefWidth(280);
        playerSection.setPadding(new Insets(15));
        playerSection.getStyleClass().add("player-panel");
        
        playerInfoLabel = new Label("玩家信息");
        playerInfoLabel.getStyleClass().add("player-name");
        
        // 负重进度条
        VBox weightBox = new VBox(8);
        Label weightLabel = new Label("背包负重");
        weightLabel.getStyleClass().add("section-header");
        weightProgressBar = new ProgressBar(0);
        weightProgressBar.setPrefWidth(240);
        weightProgressBar.getStyleClass().add("progress-bar-normal");
        
        // 添加负重提示文本
        Label weightTextLabel = new Label("0/0 kg");
        weightTextLabel.getStyleClass().add("status-label");
        
        weightBox.getChildren().addAll(weightLabel, weightProgressBar, weightTextLabel);
        
        // 背包物品列表
        VBox inventoryBox = new VBox(8);
        Label inventoryLabel = new Label("背包物品");
        inventoryLabel.getStyleClass().add("section-header");
        
        inventoryListView = new ListView<>();
        inventoryListView.setPrefHeight(250);
        
        // 添加双击丢弃功能
        inventoryListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                String selectedItem = inventoryListView.getSelectionModel().getSelectedItem();
                if (selectedItem != null) {
                    sendCommand("drop " + selectedItem);
                }
            }
        });
        
        // 添加右键菜单
        ContextMenu inventoryMenu = new ContextMenu();
        MenuItem dropItem = new MenuItem("丢弃物品");
        MenuItem useItem = new MenuItem("使用物品");
        MenuItem examineItem = new MenuItem("检查物品");
        
        dropItem.setOnAction(e -> {
            String selectedItem = inventoryListView.getSelectionModel().getSelectedItem();
            if (selectedItem != null) {
                sendCommand("drop " + selectedItem);
            }
        });
        
        useItem.setOnAction(e -> {
            String selectedItem = inventoryListView.getSelectionModel().getSelectedItem();
            if (selectedItem != null) {
                // 假设命令是"use"，根据实际游戏调整
                sendCommand("use " + selectedItem);
            }
        });
        
        examineItem.setOnAction(e -> {
            String selectedItem = inventoryListView.getSelectionModel().getSelectedItem();
            if (selectedItem != null) {
                sendCommand("look " + selectedItem);
            }
        });
        
        inventoryMenu.getItems().addAll(dropItem, useItem, examineItem);
        inventoryListView.setContextMenu(inventoryMenu);
        
        // 快捷按钮
        HBox inventoryActions = new HBox(10);
        Button dropButton = new Button("丢弃");
        Button useButton = new Button("使用");
        
        dropButton.getStyleClass().add("action-button");
        useButton.getStyleClass().add("action-button");
        
        dropButton.setPrefWidth(120);
        useButton.setPrefWidth(120);
        
        dropButton.setOnAction(e -> {
            String selectedItem = inventoryListView.getSelectionModel().getSelectedItem();
            if (selectedItem != null) {
                sendCommand("drop " + selectedItem);
            } else {
                showMessage("请先选择一个物品");
            }
        });
        
        useButton.setOnAction(e -> {
            String selectedItem = inventoryListView.getSelectionModel().getSelectedItem();
            if (selectedItem != null) {
                sendCommand("use " + selectedItem);
            } else {
                showMessage("请先选择一个物品");
            }
        });
        
        inventoryActions.getChildren().addAll(dropButton, useButton);
        inventoryActions.setAlignment(Pos.CENTER);
        
        inventoryBox.getChildren().addAll(inventoryLabel, inventoryListView, inventoryActions);
        
        playerSection.getChildren().addAll(playerInfoLabel, weightBox, inventoryBox);
        return playerSection;
    }
      /**
     * 创建命令输入区域
     */
    private VBox createCommandSection() {
        VBox commandSection = new VBox(15);
        commandSection.setPadding(new Insets(15, 0, 0, 0));
        commandSection.getStyleClass().add("command-section");
        
        // 快捷方向按钮区域
        VBox quickActionsSection = new VBox(10);
        Label directionsLabel = new Label("快捷操作");
        directionsLabel.getStyleClass().add("section-header");
        
        // 方向按钮
        HBox directionsBox = new HBox(10);
        directionsBox.setAlignment(Pos.CENTER);
        directionsBox.getStyleClass().add("quick-actions");
        
        Button northButton = new Button("北");
        Button southButton = new Button("南");
        Button eastButton = new Button("东");
        Button westButton = new Button("西");
        Button upButton = new Button("上");
        Button downButton = new Button("下");
        
        northButton.getStyleClass().add("direction-button");
        southButton.getStyleClass().add("direction-button");
        eastButton.getStyleClass().add("direction-button");
        westButton.getStyleClass().add("direction-button");
        upButton.getStyleClass().add("direction-button");
        downButton.getStyleClass().add("direction-button");
        
        northButton.setOnAction(e -> sendCommand("go north"));
        southButton.setOnAction(e -> sendCommand("go south"));
        eastButton.setOnAction(e -> sendCommand("go east"));
        westButton.setOnAction(e -> sendCommand("go west"));
        upButton.setOnAction(e -> sendCommand("go up"));
        downButton.setOnAction(e -> sendCommand("go down"));
        
        // 添加工具提示
        northButton.setTooltip(new Tooltip("向北移动"));
        southButton.setTooltip(new Tooltip("向南移动"));
        eastButton.setTooltip(new Tooltip("向东移动"));
        westButton.setTooltip(new Tooltip("向西移动"));
        upButton.setTooltip(new Tooltip("向上移动"));
        downButton.setTooltip(new Tooltip("向下移动"));
        
        directionsBox.getChildren().addAll(westButton, northButton, southButton, eastButton, 
                                         new Separator(), upButton, downButton);
        
        // 常用动作按钮
        HBox actionsBox = new HBox(10);
        actionsBox.setAlignment(Pos.CENTER);
        actionsBox.getStyleClass().add("quick-actions");
        
        Button lookButton = new Button("查看");
        Button backButton = new Button("返回");
        Button inventoryButton = new Button("背包");
        
        // 设置样式
        lookButton.getStyleClass().add("action-button");
        backButton.getStyleClass().add("action-button");
        inventoryButton.getStyleClass().add("action-button");
        
        // 设置动作
        lookButton.setOnAction(e -> sendCommand("look"));
        backButton.setOnAction(e -> sendCommand("back"));
        inventoryButton.setOnAction(e -> sendCommand("inventory"));
        
        // 添加工具提示
        lookButton.setTooltip(new Tooltip("查看当前房间"));
        backButton.setTooltip(new Tooltip("返回上一房间"));
        inventoryButton.setTooltip(new Tooltip("查看物品栏"));
        
        actionsBox.getChildren().addAll(lookButton, backButton, inventoryButton);
        
        quickActionsSection.getChildren().addAll(directionsLabel, directionsBox, actionsBox);
        
        // 命令输入区域
        Label commandLabel = new Label("输入命令");
        commandLabel.getStyleClass().add("section-header");
        
        HBox commandInputBox = new HBox(10);
        commandField = new TextField();
        commandField.setPromptText("输入命令并按回车...");
        commandField.getStyleClass().add("command-field");
          Button sendButton = new Button("发送");
        Button helpButton = new Button("帮助");
        Button themeButton = new Button("主题"); // 主题切换按钮
        Button quitButton = new Button("退出");
        
        // 设置样式
        helpButton.getStyleClass().add("help-button");
        themeButton.getStyleClass().add("theme-button");
        quitButton.getStyleClass().add("quit-button");
        
        // 设置命令输入事件
        commandField.setOnAction(e -> sendCommand());
        sendButton.setOnAction(e -> sendCommand());
        helpButton.setOnAction(e -> sendHelpCommand());
        themeButton.setOnAction(e -> toggleTheme()); // 添加主题切换
        quitButton.setOnAction(e -> sendQuitCommand());
          // 添加工具提示
        helpButton.setTooltip(new Tooltip("显示帮助信息"));
        themeButton.setTooltip(new Tooltip("切换亮色/深色主题"));
        quitButton.setTooltip(new Tooltip("退出游戏"));
        
        commandInputBox.getChildren().addAll(commandField, sendButton, helpButton, themeButton, quitButton);
        HBox.setHgrow(commandField, Priority.ALWAYS);
        
        // 状态栏
        statusLabel = new Label("准备就绪，请输入命令或使用快捷按钮");
        statusLabel.getStyleClass().add("status-label");
        
        gameStatusBar = new ProgressBar(0);
        gameStatusBar.setPrefHeight(10);
        gameStatusBar.getStyleClass().add("status-bar");
        
        VBox commandInputSection = new VBox(5);
        commandInputSection.getChildren().addAll(commandLabel, commandInputBox, statusLabel, gameStatusBar);
        
        commandSection.getChildren().addAll(quickActionsSection, commandInputSection);
        return commandSection;
    }    /**
     * 发送命令
     */
    private void sendCommand() {
        String command = commandField.getText().trim();
        if (!command.isEmpty()) {
            commandQueue.offer(command);
            commandField.clear();
            appendMessage("> " + command);
            
            // 更新状态栏
            updateStatusBar("执行命令: " + command, "normal");
            
            // 根据命令类型更改状态栏样式
            if (command.startsWith("go ")) {
                updateStatusBar("正在移动: " + command.substring(3), "normal");
            } else if (command.equals("look")) {
                updateStatusBar("正在观察周围环境...", "normal");
            } else if (command.startsWith("take ")) {
                updateStatusBar("正在尝试拾取: " + command.substring(5), "normal");
            } else if (command.startsWith("drop ")) {
                updateStatusBar("正在丢弃: " + command.substring(5), "warning");
            } else if (command.startsWith("use ")) {
                updateStatusBar("正在使用: " + command.substring(4), "success");
            } else if (command.equals("quit")) {
                updateStatusBar("正在退出游戏...", "danger");
            }
        }
    }
    
    /**
     * 发送指定的命令
     * 
     * @param command 要发送的命令
     */    private void sendCommand(String command) {
        if (command != null && !command.trim().isEmpty()) {
            commandQueue.offer(command);
            appendMessage("> " + command);
            // 可选：将命令也显示在输入框中
            commandField.setText("");
            
            // 更新状态栏显示当前执行的命令
            updateStatusBar("执行命令: " + command, "normal");
            
            // 根据命令类型更改状态栏样式
            if (command.startsWith("go ")) {
                updateStatusBar("正在移动: " + command.substring(3), "normal");
            } else if (command.equals("look")) {
                updateStatusBar("正在观察周围环境...", "normal");
            } else if (command.startsWith("take ")) {
                updateStatusBar("正在尝试拾取: " + command.substring(5), "normal");
            } else if (command.startsWith("drop ")) {
                updateStatusBar("正在丢弃: " + command.substring(5), "warning");
            } else if (command.startsWith("use ")) {
                updateStatusBar("正在使用: " + command.substring(4), "success");
            } else if (command.equals("quit")) {
                updateStatusBar("正在退出游戏...", "danger");
            }
        }
    }
    
    /**
     * 发送帮助命令
     */
    private void sendHelpCommand() {
        commandQueue.offer("help");
        appendMessage("> help");
    }
    
    /**
     * 发送退出命令
     */
    private void sendQuitCommand() {
        commandQueue.offer("quit");
        appendMessage("> quit");
    }
      @Override
    public void showWelcome() {
        Platform.runLater(() -> {
            appendMessage("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            appendMessage("🌟 欢迎来到 World of Zuul - JavaFX 版！");
            appendMessage("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            appendMessage("📖 这是一个令人兴奋的文字冒险游戏！");
            appendMessage("🎮 使用左下角的命令输入框输入命令来探索世界");
            appendMessage("💡 双击列表项目可以快速执行相关操作：");
            appendMessage("  • 双击出口进行移动");
            appendMessage("  • 双击房间物品进行拾取");
            appendMessage("  • 双击背包物品进行丢弃");
            appendMessage("🆘 输入 'help' 获取可用命令的帮助信息");
            appendMessage("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        });
    }
  
    
    @Override
    public String getCommand() {
        try {
            // 阻塞等待用户输入命令
            return commandQueue.take();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "quit";
        }
    }
    
    @Override
    public void showGoodbye() {
        Platform.runLater(() -> {
            appendMessage("感谢游玩！再见！");
            // 延迟关闭窗口
            new Thread(() -> {
                try {
                    Thread.sleep(2000);
                    Platform.runLater(() -> primaryStage.close());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        });
    }    @Override
    public void updateRoomView(String roomName, String description, Map<String, String> exits, List<String> items) {
        Platform.runLater(() -> {
            // 创建房间过渡动画
            playRoomTransitionAnimation(roomName);
            
            // 更新房间名称不在这里设置，而是在动画回调中设置
              // 更新房间描述
            roomDescriptionArea.setText(description);
            
            // 更新小地图
            updateMiniMap(roomName, exits);
            
            // 更新出口列表，使用淡入淡出效果
            javafx.animation.FadeTransition listFade = new javafx.animation.FadeTransition(
                    javafx.util.Duration.millis(300), exitsListView);
            listFade.setFromValue(0.5);
            listFade.setToValue(1.0);
            
            exitsListView.getItems().clear();
            if (exits != null && !exits.isEmpty()) {
                for (Map.Entry<String, String> exit : exits.entrySet()) {
                    String direction = exit.getKey();
                    String destination = exit.getValue();
                    
                    // 根据方向添加图标
                    String exitDisplay = getDirectionIcon(direction) + " " + direction + " → " + destination;
                    exitsListView.getItems().add(exitDisplay);
                }
                listFade.play();  // 仅当有内容时播放动画
            } else {
                exitsListView.getItems().add("[无法离开]");
                exitsListView.setDisable(true);
            }
            
            // 如果有出口，启用列表
            if (exits != null && !exits.isEmpty() && exitsListView.isDisable()) {
                exitsListView.setDisable(false);
            }
            
            // 更新物品列表，使用淡入淡出效果
            javafx.animation.FadeTransition itemsFade = new javafx.animation.FadeTransition(
                    javafx.util.Duration.millis(300), itemsListView);
            itemsFade.setFromValue(0.5);
            itemsFade.setToValue(1.0);
            
            itemsListView.getItems().clear();
            if (items != null && !items.isEmpty()) {
                for (String item : items) {
                    // 添加物品图标
                    String itemDisplay = "📦 " + item;
                    itemsListView.getItems().add(itemDisplay);
                }
                itemsFade.play();  // 仅当有内容时播放动画
            } else {
                itemsListView.getItems().add("[房间内没有物品]");
                itemsListView.setDisable(true);
            }
              // 如果有物品，启用列表
            if (items != null && !items.isEmpty() && itemsListView.isDisable()) {
                itemsListView.setDisable(false);
                HBox actionButtons = (HBox) ((VBox) itemsListView.getParent()).getChildren().get(2);
                actionButtons.getChildren().forEach(node -> node.setDisable(false));
            }
            
            // 更新状态栏，显示当前位置
            updateStatusBar("当前位置: " + roomName + " | 可用出口: " + (exits != null ? exits.size() : 0) + 
                           " | 房间物品: " + (items != null ? items.size() : 0), "success");
        });
    }
    
    /**
     * 获取方向对应的图标
     * 
     * @param direction 方向
     * @return 对应的图标
     */
    private String getDirectionIcon(String direction) {
        switch (direction.toLowerCase()) {
            case "north": return "⬆️";
            case "south": return "⬇️";
            case "east": return "➡️";
            case "west": return "⬅️";
            case "up": return "🔼";
            case "down": return "🔽";
            default: return "🚪";
        }
    }
      @Override
    public void updatePlayerView(String playerName, List<String> inventory, double currentWeight, double maxWeight) {
        Platform.runLater(() -> {
            // 更新玩家信息标签
            playerInfoLabel.setText("冒险者: " + playerName);
            
            // 更新负重进度条
            double weightRatio = maxWeight > 0 ? currentWeight / maxWeight : 0;
            weightProgressBar.setProgress(weightRatio);
            
            // 更新负重提示文本
            Label weightTextLabel = (Label) ((VBox) weightProgressBar.getParent()).getChildren().get(2);
            weightTextLabel.setText(String.format("负重: %.1f/%.1f kg", currentWeight, maxWeight));
            
            // 根据负重比例动态调整样式
            if (weightRatio > 0.9) {
                // 危险区域
                weightProgressBar.getStyleClass().removeAll("progress-bar-normal", "progress-bar-warning");
                weightProgressBar.getStyleClass().add("progress-bar-danger");
                weightTextLabel.setStyle("-fx-text-fill: #e03131; -fx-font-weight: bold;");
                
                // 如果已经超过90%，添加警告消息
                if (weightRatio >= 0.95 && !weightTextLabel.getText().contains("⚠")) {
                    weightTextLabel.setText(weightTextLabel.getText() + " ⚠ 接近最大负重!");
                }
            } else if (weightRatio > 0.7) {
                // 警告区域
                weightProgressBar.getStyleClass().removeAll("progress-bar-normal", "progress-bar-danger");
                weightProgressBar.getStyleClass().add("progress-bar-warning");
                weightTextLabel.setStyle("-fx-text-fill: #f59f00;");
            } else {
                // 正常区域
                weightProgressBar.getStyleClass().removeAll("progress-bar-warning", "progress-bar-danger");
                weightProgressBar.getStyleClass().add("progress-bar-normal");
                weightTextLabel.setStyle("-fx-text-fill: #2f9e44;");
            }
            
            // 更新背包列表
            inventoryListView.getItems().clear();
            if (inventory != null && !inventory.isEmpty()) {
                inventoryListView.getItems().addAll(inventory);
            } else {
                // 添加提示信息
                inventoryListView.getItems().add("[背包为空]");
                inventoryListView.setDisable(true);
                
                // 如果背包为空，禁用动作按钮
                HBox actionButtons = (HBox) ((VBox) inventoryListView.getParent()).getChildren().get(2);
                actionButtons.getChildren().forEach(node -> node.setDisable(true));
            }
              // 如果背包不为空，恢复按钮
            if (inventory != null && !inventory.isEmpty() && inventoryListView.isDisable()) {
                inventoryListView.setDisable(false);
                HBox actionButtons = (HBox) ((VBox) inventoryListView.getParent()).getChildren().get(2);
                actionButtons.getChildren().forEach(node -> node.setDisable(false));
            }
            
            // 更新状态栏显示玩家信息
            String statusMessage = "冒险者: " + playerName + " | 物品数量: " + 
                                 (inventory != null ? inventory.size() : 0) + 
                                 " | 负重: " + String.format("%.1f/%.1f", currentWeight, maxWeight);
            
            // 根据负重比例设置状态类型
            String statusType = "normal";
            if (currentWeight / maxWeight > 0.9) {
                statusType = "danger";
            } else if (currentWeight / maxWeight > 0.7) {
                statusType = "warning";
            }
            
            updateStatusBar(statusMessage, statusType);
        });
    }
    
    @Override
    public void close() {
        Platform.runLater(() -> {
            if (primaryStage != null) {
                primaryStage.close();
            }
        });
    }
      /**
     * 向消息区域添加文本
     * 
     * @param message 要添加的消息
     */    /**
     * 向消息区域添加文本
     * 
     * @param message 要添加的消息
     */    private void appendMessage(String message) {
        if (messageArea == null && richTextArea == null) {
            return;
        }
        
        // 添加时间戳
        String timestamp = java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));
        
        // 确定消息样式
        String messageStyle;
        
        // 根据消息类型设置不同的样式
        if (message.startsWith(">")) {
            // 命令输入，使用蓝色
            messageStyle = "-fx-fill: #3498db; -fx-font-weight: bold;";
        } else if (message.startsWith("错误:") || message.startsWith("Error:")) {
            // 错误信息，使用红色
            messageStyle = "-fx-fill: #e74c3c; -fx-font-weight: bold;";
        } else if (message.contains("拾取") || message.contains("获得") || 
                   message.contains("成功") || message.contains("发现") ||
                   message.contains("take") || message.contains("picked")) {
            // 成功或积极的消息，使用绿色
            messageStyle = "-fx-fill: #2ecc71;";
        } else if (message.startsWith("警告:") || message.contains("注意") || 
                   message.contains("不能") || message.contains("无法") || 
                   message.startsWith("Warning:") || message.contains("cannot")) {
            // 警告信息，使用橙色
            messageStyle = "-fx-fill: #f39c12; -fx-font-weight: bold;";
        } else if (message.startsWith("━━━")) {
            // 分隔线，使用紫色
            messageStyle = "-fx-fill: #9b59b6;";
        } else if (message.startsWith("•") || message.startsWith("➤")) {
            // 列表项，使用深蓝色
            messageStyle = "-fx-fill: #2980b9;";
        } else if (message.trim().startsWith("欢迎") || message.contains("World of Zuul")) {
            // 欢迎信息，使用亮蓝色
            messageStyle = "-fx-fill: #3498db; -fx-font-weight: bold;";
        } else if (message.contains("游戏帮助") || message.contains("命令:")) {
            // 帮助信息，使用深绿色
            messageStyle = "-fx-fill: #27ae60; -fx-font-weight: bold;";
        } else {
            // 普通信息，白色
            messageStyle = "-fx-fill: #ecf0f1;";
        }
        
        // 添加到富文本区域
        if (richTextArea != null) {
            richTextArea.appendMessage(timestamp, message, messageStyle);
            
            // 添加动画效果用于重要消息
            if (message.startsWith("错误:") || message.contains("警告:") || 
                message.contains("成功") || message.trim().startsWith("欢迎")) {
                // 创建闪烁动画
                javafx.animation.FadeTransition fade = new javafx.animation.FadeTransition(
                        javafx.util.Duration.millis(300), richTextArea);
                fade.setFromValue(0.8);
                fade.setToValue(1.0);
                fade.setCycleCount(2);
                fade.play();
            }
        }
        
        // 兼容模式：同时添加到原始TextArea
        if (messageArea != null) {
            try {
                // 合并时间戳和消息
                String combinedText = "[" + timestamp + "] " + message + "\n";
                
                // 添加到TextArea
                messageArea.appendText(combinedText);
                
                // 为不同消息类型设置样式
                if (message.startsWith(">")) {
                    // 应用命令样式 - 蓝色
                    messageArea.setStyle("-fx-highlight-fill: #3498db; -fx-highlight-text-fill: white;");
                }
            } catch (Exception e) {
                // 如果有错误，尝试直接添加
                messageArea.appendText("[" + timestamp + "] " + message + "\n");
            }
            
            // 滚动到底部
            messageArea.setScrollTop(Double.MAX_VALUE);
        }
    }
    
    /**
     * 播放房间过渡动画
     * 
     * @param newRoomName 新房间名称
     */
    private void playRoomTransitionAnimation(String newRoomName) {
        // 创建淡出效果
        javafx.animation.FadeTransition fadeOut = new javafx.animation.FadeTransition(
                javafx.util.Duration.millis(300), roomNameLabel);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        
        // 创建房间说明淡出效果
        javafx.animation.FadeTransition descFadeOut = new javafx.animation.FadeTransition(
                javafx.util.Duration.millis(300), roomDescriptionArea);
        descFadeOut.setFromValue(1.0);
        descFadeOut.setToValue(0.0);
        
        // 创建淡入效果
        javafx.animation.FadeTransition fadeIn = new javafx.animation.FadeTransition(
                javafx.util.Duration.millis(300), roomNameLabel);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);
        
        // 创建房间说明淡入效果
        javafx.animation.FadeTransition descFadeIn = new javafx.animation.FadeTransition(
                javafx.util.Duration.millis(300), roomDescriptionArea);
        descFadeIn.setFromValue(0.0);
        descFadeIn.setToValue(1.0);
        
        // 平移效果
        javafx.animation.TranslateTransition translate = new javafx.animation.TranslateTransition(
                javafx.util.Duration.millis(400), roomDescriptionArea);
        translate.setFromX(-20);
        translate.setToX(0);
        
        // 创建顺序动画
        javafx.animation.SequentialTransition sequence = new javafx.animation.SequentialTransition();
        // 添加淡出后回调设置文本
        fadeOut.setOnFinished(e -> roomNameLabel.setText("当前位置: " + newRoomName));
        descFadeOut.setOnFinished(e -> {
            // 为了同步，这里不做操作
        });
        
        // 添加动画
        javafx.animation.ParallelTransition parallel1 = new javafx.animation.ParallelTransition(fadeOut, descFadeOut);
        javafx.animation.ParallelTransition parallel2 = new javafx.animation.ParallelTransition(fadeIn, descFadeIn, translate);
        
        sequence.getChildren().addAll(parallel1, parallel2);
        sequence.play();
    }
    
    /**
     * 初始化小地图
     */
    private void initializeMiniMap() {
        // 获取绘图上下文
        javafx.scene.canvas.GraphicsContext gc = miniMapCanvas.getGraphicsContext2D();
        
        // 绘制小地图背景
        gc.setFill(javafx.scene.paint.Color.rgb(30, 30, 38));
        gc.fillRect(0, 0, miniMapCanvas.getWidth(), miniMapCanvas.getHeight());
        
        // 绘制网格线
        gc.setStroke(javafx.scene.paint.Color.rgb(70, 70, 80));
        gc.setLineWidth(0.5);
        
        // 绘制水平线
        for (int i = 0; i <= 5; i++) {
            double y = i * (miniMapCanvas.getHeight() / 5);
            gc.strokeLine(0, y, miniMapCanvas.getWidth(), y);
        }
        
        // 绘制垂直线
        for (int i = 0; i <= 5; i++) {
            double x = i * (miniMapCanvas.getWidth() / 5);
            gc.strokeLine(x, 0, x, miniMapCanvas.getHeight());
        }
        
        // 绘制中心位置
        gc.setFill(javafx.scene.paint.Color.rgb(92, 124, 250));
        gc.fillOval(miniMapCanvas.getWidth()/2 - 8, miniMapCanvas.getHeight()/2 - 8, 16, 16);
        
        // 添加"你在这里"标记
        gc.setFill(javafx.scene.paint.Color.WHITE);
        gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
        gc.setFont(new javafx.scene.text.Font(9));
        gc.fillText("当前位置", miniMapCanvas.getWidth()/2, miniMapCanvas.getHeight()/2 + 18);
    }
      /**
     * 更新小地图显示
     * 
     * @param roomName 房间名称
     * @param exits 房间出口信息
     */
    private void updateMiniMap(String roomName, Map<String, String> exits) {
        // 获取绘图上下文
        javafx.scene.canvas.GraphicsContext gc = miniMapCanvas.getGraphicsContext2D();
        
        // 重新绘制地图背景
        gc.setFill(javafx.scene.paint.Color.rgb(20, 25, 35));
        gc.fillRect(0, 0, miniMapCanvas.getWidth(), miniMapCanvas.getHeight());
        
        // 绘制网格线
        gc.setStroke(javafx.scene.paint.Color.rgb(70, 75, 85));
        gc.setLineWidth(0.5);
        
        // 绘制水平线
        for (int i = 0; i <= 5; i++) {
            double y = i * (miniMapCanvas.getHeight() / 5);
            gc.strokeLine(0, y, miniMapCanvas.getWidth(), y);
        }
        
        // 绘制垂直线
        for (int i = 0; i <= 5; i++) {
            double x = i * (miniMapCanvas.getWidth() / 5);
            gc.strokeLine(x, 0, x, miniMapCanvas.getHeight());
        }
        
        // 地图中心点
        double centerX = miniMapCanvas.getWidth() / 2;
        double centerY = miniMapCanvas.getHeight() / 2;
        
        // 绘制当前位置 - 更醒目的设计
        gc.setFill(javafx.scene.paint.Color.rgb(255, 215, 0)); // 金色
        gc.fillOval(centerX - 10, centerY - 10, 20, 20);
        
        // 添加边框
        gc.setStroke(javafx.scene.paint.Color.rgb(255, 140, 0)); // 橙色边框
        gc.setLineWidth(2);
        gc.strokeOval(centerX - 10, centerY - 10, 20, 20);
        
        // 添加房间名称
        gc.setFill(javafx.scene.paint.Color.WHITE);
        gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
        gc.setFont(new javafx.scene.text.Font("Arial", 9));
        
        // 显示房间名称（简化）
        String displayName = roomName.length() > 8 ? roomName.substring(0, 6) + ".." : roomName;
        gc.fillText(displayName, centerX, centerY - 15);
        
        // 绘制出口连接
        if (exits != null && !exits.isEmpty()) {
            for (Map.Entry<String, String> exit : exits.entrySet()) {
                String direction = exit.getKey();
                String destination = exit.getValue();
                
                // 根据方向确定相对坐标
                double destX = centerX;
                double destY = centerY;
                
                switch (direction.toLowerCase()) {
                    case "north":
                        destY = centerY - 35;
                        break;
                    case "south":
                        destY = centerY + 35;
                        break;
                    case "east":
                        destX = centerX + 35;
                        break;
                    case "west":
                        destX = centerX - 35;
                        break;
                    case "up":
                        destX = centerX + 25;
                        destY = centerY - 25;
                        break;
                    case "down":
                        destX = centerX - 25;
                        destY = centerY + 25;
                        break;
                }
                
                // 绘制连接线
                gc.setStroke(javafx.scene.paint.Color.rgb(100, 150, 255));
                gc.setLineWidth(2);
                gc.strokeLine(centerX, centerY, destX, destY);
                
                // 绘制目标房间
                gc.setFill(javafx.scene.paint.Color.rgb(70, 120, 200));
                gc.fillOval(destX - 6, destY - 6, 12, 12);
                
                // 添加目标房间名称（简化）
                gc.setFill(javafx.scene.paint.Color.rgb(180, 200, 255));
                gc.setFont(new javafx.scene.text.Font("Arial", 7));
                String destDisplayName = destination.length() > 6 ? destination.substring(0, 4) + ".." : destination;
                gc.fillText(destDisplayName, destX, destY + 15);
            }
        }
        
        // 添加指南针方向指示
        gc.setFill(javafx.scene.paint.Color.rgb(180, 180, 200));
        gc.setFont(new javafx.scene.text.Font("Arial", 8));
        gc.fillText("N", centerX, 12);
        gc.fillText("S", centerX, miniMapCanvas.getHeight() - 4);
        gc.fillText("W", 8, centerY + 3);
        gc.fillText("E", miniMapCanvas.getWidth() - 8, centerY + 3);
    }
    
    /**
     * 更新状态栏信息
     * 
     * @param status 状态信息
     * @param statusType 状态类型（可选，如"normal"、"warning"、"danger"）
     */
    private void updateStatusBar(String status, String statusType) {
        Platform.runLater(() -> {
            // 更新状态文本
            statusLabel.setText(status);
            
            // 更新状态栏样式
            switch (statusType.toLowerCase()) {
                case "warning":
                    gameStatusBar.getStyleClass().removeAll("progress-bar-normal", "progress-bar-danger");
                    gameStatusBar.getStyleClass().add("progress-bar-warning");
                    gameStatusBar.setProgress(0.6);
                    break;
                case "danger":
                    gameStatusBar.getStyleClass().removeAll("progress-bar-normal", "progress-bar-warning");
                    gameStatusBar.getStyleClass().add("progress-bar-danger");
                    gameStatusBar.setProgress(0.3);
                    break;
                case "success":
                    gameStatusBar.getStyleClass().removeAll("progress-bar-warning", "progress-bar-danger");
                    gameStatusBar.getStyleClass().add("progress-bar-normal");
                    gameStatusBar.setProgress(1.0);
                    // 添加闪烁动画
                    javafx.animation.FadeTransition fade = new javafx.animation.FadeTransition(
                            javafx.util.Duration.millis(300), statusLabel);
                    fade.setFromValue(0.5);
                    fade.setToValue(1.0);
                    fade.setCycleCount(2);
                    fade.play();
                    break;
                default: // normal
                    gameStatusBar.getStyleClass().removeAll("progress-bar-warning", "progress-bar-danger");
                    gameStatusBar.getStyleClass().add("progress-bar-normal");
                    gameStatusBar.setProgress(0.8);
                    break;
            }
        });
    }
      /**
     * 切换用户界面主题
     */
    private void toggleTheme() {
        if (currentTheme == Theme.DARK) {
            // 切换到亮色主题
            currentTheme = Theme.LIGHT;
            
            javafx.scene.Scene scene = primaryStage.getScene();
            scene.getStylesheets().clear();
            scene.getStylesheets().add(getClass().getResource("/css/game-styles-light.css").toExternalForm());
            
            // 显示主题切换消息
            appendMessage("已切换到亮色主题");
            
        } else {
            // 切换到深色主题
            currentTheme = Theme.DARK;
            
            javafx.scene.Scene scene = primaryStage.getScene();
            scene.getStylesheets().clear();
            scene.getStylesheets().add(getClass().getResource("/css/game-styles-improved.css").toExternalForm());
            
            // 显示主题切换消息
            appendMessage("已切换到深色主题");
        }
    }
    
    @Override
    public void showMessage(String message) {
        Platform.runLater(() -> {
            appendMessage(message);
        });
    }
    
    @Override
    public void showError(String message) {
        Platform.runLater(() -> {
            appendMessage("错误: " + message);
        });
    }
    
    @Override
    public void showHelp() {
        Platform.runLater(() -> {
            appendMessage("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            appendMessage("🎮 游戏帮助");
            appendMessage("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            appendMessage("🗺️  移动命令:");
            appendMessage("  • go [方向] - 向指定方向移动 (north/south/east/west/up/down)");
            appendMessage("  • back - 返回上一个房间");
            appendMessage("");
            appendMessage("📦 物品操作:");
            appendMessage("  • take [物品名] - 拾取物品");
            appendMessage("  • drop [物品名] - 丢弃物品");
            appendMessage("  • use [物品名] - 使用物品");
            appendMessage("  • inventory - 查看背包");
            appendMessage("");
            appendMessage("👁️ 观察命令:");
            appendMessage("  • look - 观察当前房间");
            appendMessage("  • look [物品名] - 检查特定物品");
            appendMessage("");
            appendMessage("🔧 系统命令:");
            appendMessage("  • help - 显示帮助信息");
            appendMessage("  • quit - 退出游戏");
            appendMessage("");
            appendMessage("💡 提示:");
            appendMessage("  • 双击物品可以快速拾取/丢弃");
            appendMessage("  • 使用左下角的快捷按钮进行常用操作");
            appendMessage("  • 点击主题按钮可以切换亮色/深色主题");
            appendMessage("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        });
    }
}
