package cn.edu.whut.sept.zuul.view.javafx;

import cn.edu.whut.sept.zuul.view.GameView;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;
import javafx.animation.*;
import javafx.util.Duration;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Pokemon风格的现代化游戏界面
 * 提供沉浸式的游戏体验，隐藏传统命令行界面
 * 
 * @author 现代化重构团队
 * @version 2.0
 * @since 2025-01-15
 */
public class ModernGameView implements GameView {
      protected Stage primaryStage;
    protected BorderPane mainContainer;
    
    // 游戏状态显示
    protected Label playerNameLabel;
    protected ProgressBar healthBar;
    protected ProgressBar weightBar;
    protected Label weightLabel;
    protected ImageView playerAvatar;
    protected Label levelLabel;
    protected ProgressBar expBar;
    protected HBox statusEffects;
    
    // 房间显示
    protected VBox roomDisplay;
    protected Label roomNameLabel;
    protected TextArea roomDescriptionArea;
    protected StackPane roomBackgroundPane;
    protected ImageView characterSprite;
    protected Label weatherLabel;    protected Label timeLabel;
      // 交互元素
    protected ListView<String> roomItemsList;
    protected ListView<String> inventoryList;
    protected VBox gameMenu;
    protected TextArea messageDisplay;
      // 控制按钮
    protected GridPane directionButtons;
    protected VBox actionButtons;
    protected Button menuButton;
    
    // 小地图组件
    protected GridPane mapGrid;
    protected ScrollPane mapScrollPane;
    
    // 动画和效果
    private Timeline weatherAnimation;
    private Timeline timeUpdateTimer;
    private final Random random = new Random();
      // 隐藏的命令系统
    private TextField hiddenCommandField;
    private final BlockingQueue<String> commandQueue = new LinkedBlockingQueue<>();    // 房间背景图片映射 - 根据实际房间名称更新
    private final Map<String, String> roomBackgrounds = Map.of(
        "computing admin office", "file:img/background/office.jpg",
        "computing lab", "file:img/background/lab.jpg", 
        "lecture theater", "file:img/background/lecture.jpg",
        "campus pub", "file:img/background/entrance.jpg",
        "campus", "file:img/background/campus_hub.jpg",
        "outside", "file:img/background/campus_hub.jpg",
        "mysterious magic room", "file:img/background/lab.jpg",
        "theater", "file:img/background/lecture.jpg",
        "pub", "file:img/background/entrance.jpg",
        "default", "file:img/background/campus_hub.jpg"
    );
    
    // 角色精灵映射
    private final Map<String, String> characterSprites = Map.of(
        "walk_down", "/images/characters/player_down.png",
        "walk_up", "/images/characters/player_up.png",
        "walk_left", "/images/characters/player_left.png",
        "walk_right", "/images/characters/player_right.png",
        "idle", "/images/characters/player_idle.png"
    );
    
    // UI图标映射
    private final Map<String, String> uiIcons = Map.of(
        "heart", "/images/ui/heart.png",
        "star", "/images/ui/star.png",
        "coin", "/images/ui/coin.png",
        "bag", "/images/ui/bag.png",
        "sword", "/images/ui/sword.png",
        "shield", "/images/ui/shield.png",
        "potion", "/images/ui/potion.png",
        "menu", "/images/ui/menu.png"
    );
    
    // 天气效果映射
    private final Map<String, String> weatherEffects = Map.of(
        "sunny", "☀️ 晴朗",
        "cloudy", "☁️ 多云",
        "rainy", "🌧️ 下雨",
        "snowy", "❄️ 下雪",
        "stormy", "⛈️ 雷暴"
    );
      // 游戏状态
    private boolean menuVisible = false;
    protected String currentRoomName = "";
    protected String currentWeather = "sunny";
    protected int gameTime = 480; // 8:00 AM in minutes
    protected int playerLevel = 1;
    protected double playerExp = 0;
    
    @Override
    public void showError(String error) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("错误");
            alert.setHeaderText(null);
            alert.setContentText(error);
            alert.showAndWait();
        });
    }
    
    /**
     * 创建现代化游戏界面
     */
    private void createModernUI() {
        if (primaryStage == null) {
            throw new IllegalStateException("Primary stage not set. Call setPrimaryStage() first.");
        }
        
        primaryStage.setTitle("World of Zuul - 冒险之旅");
        
        // 创建主容器
        mainContainer = new BorderPane();
        mainContainer.getStyleClass().add("game-container");
        
        // 创建游戏头部（玩家信息）
        HBox gameHeader = createGameHeader();
        mainContainer.setTop(gameHeader);
        
        // 创建主游戏区域
        BorderPane gameMain = createGameMain();
        mainContainer.setCenter(gameMain);
        
        // 创建隐藏的命令输入
        createHiddenCommandInput();
          // 创建场景并显示
        javafx.scene.Scene scene = new javafx.scene.Scene(mainContainer, 1200, 800);
        scene.getStylesheets().add(getClass().getResource("/css/modern-pokemon-style.css").toExternalForm());
        
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(700);
        primaryStage.show();
          // 设置键盘事件处理
        scene.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case M:
                    toggleMenu();
                    break;
                case ESCAPE:
                    if (menuVisible) {
                        hideMenu();
                    }
                    break;
                default:
                    // 忽略其他按键
                    break;
            }
        });
    }    /**
     * 创建游戏头部区域
     */
    protected HBox createGameHeader() {
        HBox header = new HBox(20);
        header.getStyleClass().add("game-header");
        header.setPadding(new Insets(10, 20, 10, 20));
        header.setAlignment(Pos.CENTER_LEFT);
        
        // 玩家头像
        playerAvatar = new ImageView();
        playerAvatar.getStyleClass().add("player-avatar");
        playerAvatar.setFitWidth(80);
        playerAvatar.setFitHeight(80);
        playerAvatar.setPreserveRatio(true);
        
        // 尝试加载玩家头像
        try {
            Image avatarImage = new Image(getClass().getResourceAsStream("/images/characters/player_avatar.png"));
            playerAvatar.setImage(avatarImage);
        } catch (Exception e) {
            // 如果没有图片，使用默认样式
            playerAvatar.setStyle("-fx-background-color: #FFD700; -fx-background-radius: 40px;");
        }
        
        // 玩家信息面板
        VBox playerInfoBox = new VBox(5);
        playerInfoBox.getStyleClass().add("player-info-box");
        
        playerNameLabel = new Label("冒险者");
        playerNameLabel.getStyleClass().add("player-name");
        
        // 等级和经验
        HBox levelBox = new HBox(10);
        levelBox.setAlignment(Pos.CENTER_LEFT);
        
        levelLabel = new Label("Lv.1");
        levelLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #FFD700;");
        
        expBar = new ProgressBar(0.0);
        expBar.getStyleClass().add("exp-bar");
        expBar.setPrefWidth(100);
        
        levelBox.getChildren().addAll(levelLabel, expBar);
          // 健康条
        HBox healthBox = new HBox(10);
        healthBox.setAlignment(Pos.CENTER_LEFT);
        
        ImageView heartIcon = new ImageView();
        try {
            heartIcon.setImage(new Image(getClass().getResourceAsStream(uiIcons.get("heart"))));
            heartIcon.setFitWidth(20);
            heartIcon.setFitHeight(20);
        } catch (Exception e) {
            heartIcon = null;
        }
        
        healthBar = new ProgressBar(1.0);
        healthBar.getStyleClass().add("health-bar");
        healthBar.setPrefWidth(150);
        
        if (heartIcon != null) {
            healthBox.getChildren().addAll(heartIcon, healthBar);
        } else {
            Label healthLabel = new Label("❤️");
            healthBox.getChildren().addAll(healthLabel, healthBar);
        }
        
        // 负重条
        HBox weightBox = new HBox(10);
        weightBox.setAlignment(Pos.CENTER_LEFT);
        
        ImageView bagIcon = new ImageView();
        try {
            bagIcon.setImage(new Image(getClass().getResourceAsStream(uiIcons.get("bag"))));
            bagIcon.setFitWidth(20);
            bagIcon.setFitHeight(20);
        } catch (Exception e) {
            bagIcon = null;
        }
        
        weightBar = new ProgressBar(0.0);
        weightBar.getStyleClass().add("weight-bar");
        weightBar.setPrefWidth(150);
        
        weightLabel = new Label("负重: 0/50 kg");
        weightLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #2E4BC6;");
        
        if (bagIcon != null) {
            weightBox.getChildren().addAll(bagIcon, weightBar);
        } else {
            Label bagLabel = new Label("🎒");
            weightBox.getChildren().addAll(bagLabel, weightBar);
        }
        
        playerInfoBox.getChildren().addAll(playerNameLabel, levelBox, healthBox, weightBox, weightLabel);
        
        // 状态效果区域
        statusEffects = new HBox(5);
        statusEffects.setAlignment(Pos.CENTER_LEFT);
        
        // 天气和时间显示
        VBox environmentBox = new VBox(5);
        environmentBox.setAlignment(Pos.CENTER);
        
        weatherLabel = new Label("☀️ 晴朗");
        weatherLabel.getStyleClass().add("hud-element");
        weatherLabel.setStyle("-fx-font-size: 12px;");
        
        timeLabel = new Label("08:00");
        timeLabel.getStyleClass().add("hud-element");
        timeLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        
        environmentBox.getChildren().addAll(weatherLabel, timeLabel);
        
        // 菜单按钮
        menuButton = new Button("菜单 (M)");
        menuButton.getStyleClass().add("menu-button");
        menuButton.setOnAction(e -> toggleMenu());
        
        header.getChildren().addAll(playerAvatar, playerInfoBox, statusEffects, 
                                  new Region(), environmentBox, menuButton);
        HBox.setHgrow(header.getChildren().get(3), Priority.ALWAYS);
        
        return header;
    }
      /**
     * 创建主游戏区域
     */
    private BorderPane createGameMain() {
        BorderPane gameMain = new BorderPane();
        gameMain.getStyleClass().add("game-main");
        
        // 中央房间显示区域
        roomDisplay = createRoomDisplay();
        gameMain.setCenter(roomDisplay);
        
        // 左侧背包面板
        VBox leftPanel = new VBox(10);
        leftPanel.getChildren().addAll(
            createInventoryPanel(),
            createMiniMap()
        );
        gameMain.setLeft(leftPanel);
        
        // 右侧控制面板
        VBox controlPanel = createControlPanel();
        gameMain.setRight(controlPanel);
        
        // 底部消息显示
        messageDisplay = createMessageDisplay();
        gameMain.setBottom(messageDisplay);
        
        return gameMain;
    }    /**
     * 创建小地图
     */
    private VBox createMiniMap() {
        VBox mapContainer = new VBox(10);
        mapContainer.getStyleClass().add("mini-map");
        mapContainer.setPadding(new Insets(10));
        mapContainer.setPrefWidth(250);
        mapContainer.setMaxHeight(300);
        
        Label mapTitle = new Label("🗺️ 区域地图");
        mapTitle.getStyleClass().add("section-header");
          // 创建可滚动的地图网格
        mapScrollPane = new ScrollPane();
        mapScrollPane.setFitToWidth(true);
        mapScrollPane.setFitToHeight(true);
        mapScrollPane.setPrefHeight(250);
        mapScrollPane.setStyle("-fx-background: transparent; -fx-border-color: #9370DB; -fx-border-width: 2px; -fx-border-radius: 10px;");
        
        mapGrid = new GridPane();
        mapGrid.setAlignment(Pos.CENTER);
        mapGrid.setHgap(3);
        mapGrid.setVgap(3);
        mapGrid.setPadding(new Insets(10));
        
        // 初始化一个较大的地图网格来表示游戏世界
        initializeMapGrid();
        
        mapScrollPane.setContent(mapGrid);
        mapContainer.getChildren().addAll(mapTitle, mapScrollPane);
        
        return mapContainer;
    }
      /**
     * 初始化地图网格
     */
    protected void initializeMapGrid() {
        mapGrid.getChildren().clear();
        
        // 创建5x5的地图网格来表示游戏世界
        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 5; col++) {
                Label mapCell = new Label();
                mapCell.setPrefSize(35, 35);
                mapCell.setStyle("-fx-background-color: #F0F0F0; -fx-border-color: #C0C0C0; -fx-border-width: 1px; -fx-background-radius: 5px; -fx-border-radius: 5px;");
                mapCell.setAlignment(Pos.CENTER);
                mapCell.setTextAlignment(TextAlignment.CENTER);
                
                // 根据位置设置房间信息
                String roomInfo = getRoomInfoForPosition(row, col);
                if (!roomInfo.isEmpty()) {
                    mapCell.setText(roomInfo);
                    mapCell.setStyle("-fx-background-color: #E6F3FF; -fx-border-color: #4169E1; -fx-border-width: 2px; -fx-background-radius: 5px; -fx-border-radius: 5px; -fx-font-size: 10px;");
                }
                
                mapGrid.add(mapCell, col, row);
            }
        }
        
        // 标记当前位置
        updateCurrentPositionOnMap();
    }    /**
     * 根据网格位置获取房间信息
     */
    private String getRoomInfoForPosition(int row, int col) {
        // 基于实际游戏世界的房间布局映射
        // 根据GameServiceImpl中的房间连接关系设计
        if (row == 2 && col == 2) return "校园\n🏫";           // outside (中心位置)
        if (row == 2 && col == 3) return "剧院\n🎭";           // theater (东)
        if (row == 2 && col == 1) return "酒吧\n🍺";           // pub (西)  
        if (row == 3 && col == 2) return "实验室\n🔬";         // lab (南)
        if (row == 3 && col == 3) return "办公室\n🏢";         // office (东南)
        if (row == 1 && col == 2) return "魔法房间\n✨";       // magic room (北)
        return "";
    }/**
     * 更新地图上的当前位置标记
     */    
    private void updateCurrentPositionOnMap() {
        if (mapGrid == null || currentRoomName == null || currentRoomName.isEmpty()) return;
        
        // 清除之前的当前位置标记和玩家图标
        for (javafx.scene.Node node : mapGrid.getChildren()) {
            if (node instanceof Label) {
                Label cell = (Label) node;
                String style = cell.getStyle();
                String cellText = cell.getText();
                // 找到金色背景的单元格（当前位置）
                if (style.contains("#FFD700")) {
                    // 恢复普通房间样式
                    cell.setStyle("-fx-background-color: #E6F3FF; -fx-border-color: #4169E1; -fx-border-width: 2px; -fx-background-radius: 5px; -fx-border-radius: 5px; -fx-font-size: 10px;");
                    
                    // 移除位置标记
                    if (cellText != null && cellText.contains("📍")) {
                        cell.setText(cellText.replace("\n📍", ""));
                    }
                }
            }
        }
        
        // 标记当前位置
        int[] currentPos = getRoomPosition(currentRoomName);
        if (currentPos != null) {
            Label currentCell = null;
            
            // 找到当前位置的单元格
            for (javafx.scene.Node node : mapGrid.getChildren()) {
                if (node instanceof Label) {
                    Integer colIndex = GridPane.getColumnIndex(node);
                    Integer rowIndex = GridPane.getRowIndex(node);
                    
                    if (colIndex != null && rowIndex != null && 
                        colIndex == currentPos[1] && rowIndex == currentPos[0]) {
                        currentCell = (Label) node;
                        break;
                    }
                }
            }
            
            // 高亮当前位置并添加玩家标记
            if (currentCell != null) {
                String originalText = currentCell.getText();
                
                // 设置醒目样式 - 使用更鲜艳的颜色和动画效果
                currentCell.setStyle("-fx-background-color: #FFD700; -fx-border-color: #FF6B35; -fx-border-width: 3px; -fx-background-radius: 8px; -fx-border-radius: 8px; -fx-font-size: 10px; -fx-font-weight: bold;");
                
                // 添加玩家位置图标
                if (originalText != null && !originalText.isEmpty() && !originalText.contains("📍")) {
                    currentCell.setText(originalText + "\n📍");
                } else if (originalText == null || originalText.isEmpty()) {
                    currentCell.setText("📍");
                }
                
                // 播放位置更新动画 - 脉冲效果
                ScaleTransition pulse = new ScaleTransition(Duration.millis(300), currentCell);
                pulse.setFromX(1.0);
                pulse.setFromY(1.0);
                pulse.setToX(1.15);
                pulse.setToY(1.15);
                pulse.setCycleCount(2);
                pulse.setAutoReverse(true);
                
                // 添加旋转效果
                RotateTransition rotate = new RotateTransition(Duration.millis(400), currentCell);
                rotate.setByAngle(360);
                rotate.setCycleCount(1);
                
                // 同时播放脉冲和旋转动画
                ParallelTransition animation = new ParallelTransition(pulse, rotate);
                animation.play();
                
                // 确保这个单元格可见（如果在滚动区域中）
                if (mapScrollPane != null) {
                    // 计算滚动位置，使当前位置居中
                    double vValue = Math.max(0, Math.min(1, (double)(currentPos[0] - 1) / 3)); // 5x5网格，居中显示
                    double hValue = Math.max(0, Math.min(1, (double)(currentPos[1] - 1) / 3));
                    
                    // 平滑滚动到新位置
                    Timeline scrollAnimation = new Timeline(
                        new KeyFrame(Duration.millis(500),
                            new KeyValue(mapScrollPane.vvalueProperty(), vValue),
                            new KeyValue(mapScrollPane.hvalueProperty(), hValue)
                        )
                    );
                    scrollAnimation.play();
                }
            }
        }
    }    /**
     * 获取房间在地图上的位置
     */
    protected int[] getRoomPosition(String roomName) {
        if (roomName == null) return null;
        
        // 根据实际游戏中的房间名称和连接关系返回在5x5网格中的位置 [row, col]
        // 基于GameServiceImpl中定义的房间连接关系
        String cleanName = roomName.toLowerCase().trim();
        
        // 移除常见的前缀词
        cleanName = cleanName.replaceAll("^in (a|the) ", "").replaceAll("^outside (a|the) ", "");
        
        switch (cleanName) {
            case "campus":
            case "outside":
                return new int[]{2, 2}; // 中心位置
            case "lecture theater":
            case "theater":
                return new int[]{2, 3}; // 东边
            case "campus pub":
            case "pub":
                return new int[]{2, 1}; // 西边
            case "computing lab":
            case "lab":
                return new int[]{3, 2}; // 南边
            case "computing admin office":
            case "office":
                return new int[]{3, 3}; // 东南
            case "mysterious magic room":
            case "magic room":
                return new int[]{1, 2}; // 北边
            default: 
                return new int[]{2, 2}; // 默认位置 - 中心
        }
    }
      /**
     * 创建房间显示区域
     */
    private VBox createRoomDisplay() {
        VBox display = new VBox(15);
        display.getStyleClass().add("room-display");
        display.setPadding(new Insets(20));
        display.setAlignment(Pos.TOP_CENTER);
        
        // 房间名称
        roomNameLabel = new Label("未知区域");
        roomNameLabel.getStyleClass().add("room-title");
        
        // 房间背景容器
        roomBackgroundPane = new StackPane();
        roomBackgroundPane.getStyleClass().add("room-background");
        roomBackgroundPane.setPrefHeight(350);
        roomBackgroundPane.setMaxHeight(350);
        
        // 角色精灵容器
        StackPane characterContainer = new StackPane();
        characterSprite = new ImageView();
        characterSprite.getStyleClass().add("character-sprite");
        characterSprite.setFitWidth(80);
        characterSprite.setFitHeight(80);
        characterSprite.setPreserveRatio(true);
        
        // 尝试加载角色精灵
        try {
            Image spriteImage = new Image(getClass().getResourceAsStream("/images/characters/player_idle.png"));
            characterSprite.setImage(spriteImage);
        } catch (Exception e) {
            // 如果没有图片，使用文本
            Label spritePlaceholder = new Label("🚶‍♂️");
            spritePlaceholder.setStyle("-fx-font-size: 48px;");
            characterContainer.getChildren().add(spritePlaceholder);
        }
        
        if (characterSprite.getImage() != null) {
            characterContainer.getChildren().add(characterSprite);
        }
        
        // 添加阴影效果
        StackPane shadowPane = new StackPane();
        Label shadow = new Label("⬛");
        shadow.setStyle("-fx-font-size: 20px; -fx-opacity: 0.3;");
        shadowPane.getChildren().add(shadow);
        StackPane.setAlignment(shadow, Pos.BOTTOM_CENTER);
        
        roomBackgroundPane.getChildren().addAll(shadowPane, characterContainer);
        StackPane.setAlignment(characterContainer, Pos.BOTTOM_CENTER);
        StackPane.setAlignment(shadowPane, Pos.BOTTOM_CENTER);
        
        // 房间描述
        roomDescriptionArea = new TextArea();
        roomDescriptionArea.getStyleClass().add("room-description");
        roomDescriptionArea.setEditable(false);
        roomDescriptionArea.setPrefRowCount(3);
        roomDescriptionArea.setWrapText(true);
        
        // 房间物品列表
        HBox itemsHeader = new HBox(10);
        itemsHeader.setAlignment(Pos.CENTER_LEFT);
        
        Label itemsLabel = new Label("📦 房间物品");
        itemsLabel.getStyleClass().add("section-header");
        itemsLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2a2a2a;");
        
        Button collectAllButton = new Button("全部拾取");
        collectAllButton.getStyleClass().add("game-button");
        collectAllButton.setStyle("-fx-font-size: 12px; -fx-padding: 5px 10px; -fx-background-color: #4CAF50; -fx-text-fill: white;");
        collectAllButton.setOnAction(e -> collectAllItems());
        
        itemsHeader.getChildren().addAll(itemsLabel, new Region(), collectAllButton);
        HBox.setHgrow(itemsHeader.getChildren().get(1), Priority.ALWAYS);
        
        roomItemsList = new ListView<>();
        roomItemsList.getStyleClass().add("item-list");
        roomItemsList.setStyle("-fx-font-size: 14px; -fx-background-color: #f8f8ff; -fx-border-color: #4169E1; " + 
                              "-fx-border-width: 2px; -fx-border-radius: 8px; -fx-background-radius: 8px;");
        roomItemsList.setCellFactory(param -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    // 检查是否是消息标识符
                    if (item.startsWith("[") && item.endsWith("]")) {
                        setText(item);
                        setStyle("-fx-padding: 10px; -fx-background-color: #f0f0f0; -fx-text-fill: #707070; -fx-font-style: italic;");
                    } else {
                        String itemName = item.replaceFirst("^📦 ", "");
                        setText("📦 " + itemName);
                        setStyle("-fx-padding: 10px; -fx-background-color: #ffffff; -fx-border-color: #e0e0e0; " +
                                "-fx-border-width: 0 0 1 0; -fx-font-weight: normal;");
                        // 鼠标悬停效果
                        setOnMouseEntered(e -> setStyle("-fx-padding: 10px; -fx-background-color: #e9f5ff; -fx-border-color: #e0e0e0; " + 
                                                      "-fx-border-width: 0 0 1 0; -fx-font-weight: bold;"));
                        setOnMouseExited(e -> setStyle("-fx-padding: 10px; -fx-background-color: #ffffff; -fx-border-color: #e0e0e0; " + 
                                                     "-fx-border-width: 0 0 1 0; -fx-font-weight: normal;"));
                    }
                }
            }
        });
        roomItemsList.setPrefHeight(120);
        
        // 双击拾取物品
        roomItemsList.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                String selectedItem = roomItemsList.getSelectionModel().getSelectedItem();
                if (selectedItem != null && !selectedItem.startsWith("[")) {
                    String itemName = selectedItem.replaceFirst("^📦 ", "");
                    sendCommand("take " + itemName);
                    playItemPickupAnimation();
                    updatePlayerExp(5); // 拾取物品获得5经验
                    
                    // 增强反馈
                    Platform.runLater(() -> {
                        addStatusEffect("拾取物品", "📦", "rgba(50, 205, 50, 0.8)");
                        appendMessage("✅ 尝试拾取：" + itemName);
                    });
                }
            }
        });
        
        display.getChildren().addAll(roomNameLabel, roomBackgroundPane, 
                                   roomDescriptionArea, itemsHeader, roomItemsList);
        
        return display;
    }    /**
     * 收集所有物品
     */
    private void collectAllItems() {
        if (roomItemsList.getItems() != null && !roomItemsList.getItems().isEmpty()) {
            final int[] itemCount = {0}; // 使用数组解决final问题
            for (String item : roomItemsList.getItems()) {
                if (!item.startsWith("[")) {
                    String itemName = item.replaceFirst("^📦 ", "");
                    sendCommand("take " + itemName);
                    itemCount[0]++;
                }
            }
            
            if (itemCount[0] > 0) {
                playItemPickupAnimation();
                updatePlayerExp(10); // 全部拾取获得额外经验
                addStatusEffect("快速收集", "⚡", "rgba(255, 165, 0, 0.9)");
                
                Platform.runLater(() -> {
                    appendMessage("🧹 尝试拾取房间内的所有物品（" + itemCount[0] + "个）");
                });
            } else {
                Platform.runLater(() -> {
                    appendMessage("❌ 房间内没有可拾取的物品");
                    addStatusEffect("无物品", "🚫", "rgba(169, 169, 169, 0.8)");
                });
            }
        } else {
            Platform.runLater(() -> {
                appendMessage("❌ 房间内没有物品");
                addStatusEffect("无物品", "🚫", "rgba(169, 169, 169, 0.8)");
            });
        }
    }
    
    /**
     * 创建背包面板
     */
    private VBox createInventoryPanel() {
        VBox panel = new VBox(10);
        panel.getStyleClass().add("inventory-panel");
        panel.setPadding(new Insets(15));
        panel.setPrefWidth(250);
        
        Label inventoryLabel = new Label("🎒 背包");
        inventoryLabel.getStyleClass().add("section-header");
        inventoryLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2a2a2a;");
        
        inventoryList = new ListView<>();
        inventoryList.getStyleClass().add("item-list");
        inventoryList.setStyle("-fx-font-size: 14px; -fx-background-color: #f8f8ff; -fx-border-color: #4169E1; " + 
                             "-fx-border-width: 2px; -fx-border-radius: 8px; -fx-background-radius: 8px;");
        inventoryList.setCellFactory(param -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    // 检查是否是消息标识符
                    if (item.startsWith("[") && item.endsWith("]")) {
                        setText(item);
                        setStyle("-fx-padding: 10px; -fx-background-color: #f0f0f0; -fx-text-fill: #707070; -fx-font-style: italic;");
                    } else {
                        // 根据物品类型添加适当的图标
                        String icon = getItemIcon(item);
                        setText(icon + " " + item);
                        setStyle("-fx-padding: 10px; -fx-background-color: #ffffff; -fx-border-color: #e0e0e0; " +
                               "-fx-border-width: 0 0 1 0; -fx-font-weight: normal;");
                        // 鼠标悬停效果
                        setOnMouseEntered(e -> setStyle("-fx-padding: 10px; -fx-background-color: #fff8e1; -fx-border-color: #e0e0e0; " + 
                                                      "-fx-border-width: 0 0 1 0; -fx-font-weight: bold;"));
                        setOnMouseExited(e -> setStyle("-fx-padding: 10px; -fx-background-color: #ffffff; -fx-border-color: #e0e0e0; " + 
                                                     "-fx-border-width: 0 0 1 0; -fx-font-weight: normal;"));
                    }
                }
            }
        });
        inventoryList.setPrefHeight(300);
        
        // 双击丢弃物品
        inventoryList.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                String selectedItem = inventoryList.getSelectionModel().getSelectedItem();
                if (selectedItem != null && !selectedItem.startsWith("[")) {
                    // 移除图标，获取纯物品名称
                    final String itemName = extractItemName(selectedItem);
                    sendCommand("drop " + itemName);
                    playItemDropAnimation();
                    
                    // 增强反馈
                    Platform.runLater(() -> {
                        addStatusEffect("丢弃物品", "🗑️", "rgba(255, 69, 0, 0.8)");
                        appendMessage("⬇️ 尝试丢弃：" + itemName);
                    });
                }
            }
        });
        
        // 背包操作按钮
        HBox inventoryActions = new HBox(5);
        inventoryActions.setAlignment(Pos.CENTER);
        
        Button dropButton = createGameButton("丢弃", () -> {
            String selectedItem = inventoryList.getSelectionModel().getSelectedItem();
            if (selectedItem != null && !selectedItem.startsWith("[")) {
                // 移除图标，获取纯物品名称
                final String itemName = extractItemName(selectedItem);
                sendCommand("drop " + itemName);
                playItemDropAnimation();
                
                // 增强反馈
                Platform.runLater(() -> {
                    addStatusEffect("丢弃物品", "🗑️", "rgba(255, 69, 0, 0.8)");
                    appendMessage("⬇️ 丢弃：" + itemName);
                });
            } else {
                Platform.runLater(() -> {
                    appendMessage("❌ 请先选择要丢弃的物品");
                    addStatusEffect("无效操作", "⚠️", "rgba(255, 165, 0, 0.8)");
                });
            }
        });
        
        Button useButton = createGameButton("使用", () -> {
            String selectedItem = inventoryList.getSelectionModel().getSelectedItem();
            if (selectedItem != null && !selectedItem.startsWith("[")) {
                // 移除图标，获取纯物品名称
                final String itemName = extractItemName(selectedItem);
                sendCommand("use " + itemName);
                
                // 增强反馈
                Platform.runLater(() -> {
                    addStatusEffect("使用物品", "⚡", "rgba(138, 43, 226, 0.8)");
                    appendMessage("🔧 使用：" + itemName);
                });
            } else {
                Platform.runLater(() -> {
                    appendMessage("❌ 请先选择要使用的物品");
                    addStatusEffect("无效操作", "⚠️", "rgba(255, 165, 0, 0.8)");
                });
            }
        });
        
        inventoryActions.getChildren().addAll(dropButton, useButton);
        
        panel.getChildren().addAll(inventoryLabel, inventoryList, inventoryActions);
        return panel;
    }
      /**
     * 从显示文本中提取物品名称（去除图标）
     */
    protected String extractItemName(String itemText) {
        if (itemText.length() > 2 && itemText.charAt(1) == ' ') {
            return itemText.substring(2);
        }
        return itemText;
    }
    
    /**
     * 为物品选择适当的图标
     */
    protected String getItemIcon(String itemName) {
        String lowerName = itemName.toLowerCase();
        if (lowerName.contains("钥匙")) return "🔑";
        if (lowerName.contains("药水") || lowerName.contains("药剂")) return "🧪";
        if (lowerName.contains("剑") || lowerName.contains("刀")) return "🗡️";
        if (lowerName.contains("盾") || lowerName.contains("护甲")) return "🛡️";
        if (lowerName.contains("食物") || lowerName.contains("面包") || lowerName.contains("苹果")) return "🍎";
        if (lowerName.contains("书") || lowerName.contains("卷轴")) return "📜";
        if (lowerName.contains("金币") || lowerName.contains("钱")) return "💰";
        if (lowerName.contains("地图")) return "🗺️";
        if (lowerName.contains("戒指") || lowerName.contains("项链") || lowerName.contains("宝石")) return "💍";
        if (lowerName.contains("精灵球") || lowerName.contains("球")) return "⚪";
        // 默认图标
        return "🧰";
    }
    
    /**
     * 创建控制面板
     */
    private VBox createControlPanel() {
        VBox panel = new VBox(15);
        panel.getStyleClass().add("inventory-panel");
        panel.setPadding(new Insets(15));
        panel.setPrefWidth(200);
        
        // 方向控制
        Label directionLabel = new Label("🧭 移动");
        directionLabel.getStyleClass().add("section-header");
        
        directionButtons = createDirectionButtons();
        
        // 动作按钮
        Label actionLabel = new Label("⚡ 动作");
        actionLabel.getStyleClass().add("section-header");
        
        actionButtons = createActionButtons();
        
        panel.getChildren().addAll(directionLabel, directionButtons, 
                                 actionLabel, actionButtons);
        return panel;
    }
    
    /**
     * 创建方向按钮
     */
    private GridPane createDirectionButtons() {
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(5);
        grid.setVgap(5);
        
        Button northBtn = createDirectionButton("⬆", "go north");
        Button southBtn = createDirectionButton("⬇", "go south");
        Button eastBtn = createDirectionButton("➡", "go east");
        Button westBtn = createDirectionButton("⬅", "go west");
        Button upBtn = createDirectionButton("🔼", "go up");
        Button downBtn = createDirectionButton("🔽", "go down");
        
        grid.add(northBtn, 1, 0);
        grid.add(westBtn, 0, 1);
        grid.add(eastBtn, 2, 1);
        grid.add(southBtn, 1, 2);
        grid.add(upBtn, 0, 0);
        grid.add(downBtn, 2, 0);
        
        return grid;
    }    /**
     * 创建动作按钮
     */
    private VBox createActionButtons() {
        VBox actions = new VBox(8);
        actions.setAlignment(Pos.CENTER);
        
        Button lookBtn = createGameButton("👀 观察", () -> {
            sendCommand("look");
            performLookAction();
        });
        
        Button backBtn = createGameButton("↩ 返回", () -> {
            sendCommand("back");
            performBackAction();
        });
        
        Button inventoryBtn = createGameButton("🎒 背包", () -> {
            sendCommand("inventory");
            performInventoryAction();
        });
        
        Button helpBtn = createGameButton("❓ 帮助", () -> {
            sendCommand("help");
            performHelpAction();
        });
        
        actions.getChildren().addAll(lookBtn, backBtn, inventoryBtn, helpBtn);
        return actions;
    }
    
    /**
     * 创建消息显示区域
     */
    private TextArea createMessageDisplay() {
        TextArea display = new TextArea();
        display.getStyleClass().add("message-display");
        display.setEditable(false);
        display.setPrefHeight(100);
        display.setWrapText(true);
        return display;
    }
      /**
     * 创建隐藏的命令输入
     */
    private void createHiddenCommandInput() {
        hiddenCommandField = new TextField();
        hiddenCommandField.getStyleClass().add("hidden-command-input");
        hiddenCommandField.setOnAction(e -> {
            String command = hiddenCommandField.getText().trim();
            if (!command.isEmpty()) {
                commandQueue.offer(command);
                hiddenCommandField.clear();
                appendMessage("> " + command);
            }
        });
        // 设置为不可见但可接收焦点
        hiddenCommandField.setVisible(false);
        hiddenCommandField.setManaged(false);
        // 添加到主容器
        mainContainer.getChildren().add(hiddenCommandField);
    }
    
    /**
     * 创建游戏菜单
     */
    private VBox createGameMenu() {
        VBox menu = new VBox(15);
        menu.getStyleClass().add("game-menu");
        menu.setPadding(new Insets(20));
        menu.setAlignment(Pos.CENTER);
        menu.setPrefWidth(300);
        
        Label menuTitle = new Label("游戏菜单");
        menuTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");
        
        Button commandBtn = createMenuButton("💬 输入命令", () -> {
            hideMenu();
            openCommandDialog();
        });
          Button saveBtn = createMenuButton("💾 保存游戏", () -> {
            hideMenu();
            showMessage("保存功能暂未实现");
        });
        
        Button loadBtn = createMenuButton("📁 加载游戏", () -> {
            hideMenu();
            showMessage("加载功能暂未实现");
        });
        
        Button settingsBtn = createMenuButton("⚙ 设置", () -> {
            hideMenu();
            showMessage("设置功能暂未实现");
        });
        
        Button quitBtn = createMenuButton("🚪 退出游戏", () -> {
            hideMenu();
            sendCommand("quit");
        });
        
        Button closeBtn = createMenuButton("❌ 关闭菜单", this::hideMenu);
        
        menu.getChildren().addAll(menuTitle, commandBtn, saveBtn, loadBtn, 
                                settingsBtn, quitBtn, closeBtn);
        
        return menu;
    }    /**
     * 创建方向按钮
     */
    private Button createDirectionButton(String text, String command) {
        Button btn = new Button(text);
        btn.getStyleClass().add("direction-button");
        btn.setOnAction(e -> {
            sendCommand(command);
            playMoveAnimation();
            updateCharacterSprite(command);
            
            // 增强移动反馈
            Platform.runLater(() -> {
                String direction = command.replace("go ", "");
                addStatusEffect("移动", "🚶‍♂️", "rgba(70, 130, 180, 0.8)");
                appendMessage("🚶‍♂️ 尝试向" + getDirectionName(direction) + "移动...");
            });
        });
        return btn;
    }
    
    /**
     * 更新角色精灵朝向
     */
    private void updateCharacterSprite(String command) {
        if (characterSprite == null) return;
        
        String direction = command.replace("go ", "").toLowerCase();
        String spritePath = characterSprites.get("walk_" + direction);
        
        if (spritePath == null) {
            spritePath = characterSprites.get("idle");
        }
        
        try {
            Image spriteImage = new Image(getClass().getResourceAsStream(spritePath));
            Platform.runLater(() -> characterSprite.setImage(spriteImage));
        } catch (Exception e) {
            // 如果加载失败，保持当前精灵
        }
    }
    
    /**
     * 获取方向的中文名称
     */
    private String getDirectionName(String direction) {
        switch (direction.toLowerCase()) {
            case "north": return "北";
            case "south": return "南";
            case "east": return "东";
            case "west": return "西";
            case "up": return "上";
            case "down": return "下";
            default: return direction;
        }
    }
    
    /**
     * 创建游戏按钮
     */
    private Button createGameButton(String text, Runnable action) {
        Button btn = new Button(text);
        btn.getStyleClass().add("game-button");
        btn.setOnAction(e -> action.run());
        return btn;
    }
    
    /**
     * 创建菜单按钮
     */
    private Button createMenuButton(String text, Runnable action) {
        Button btn = new Button(text);
        btn.getStyleClass().add("menu-button");
        btn.setOnAction(e -> action.run());
        return btn;
    }
    
    /**
     * 切换菜单显示
     */
    private void toggleMenu() {
        if (menuVisible) {
            hideMenu();
        } else {
            showMenu();
        }
    }
    
    /**
     * 显示菜单
     */
    private void showMenu() {
        if (gameMenu == null) {
            gameMenu = createGameMenu();
        }
        
        if (!mainContainer.getChildren().contains(gameMenu)) {
            mainContainer.getChildren().add(gameMenu);
            StackPane.setAlignment(gameMenu, Pos.CENTER);
        }
        
        menuVisible = true;
        
        // 添加淡入动画
        FadeTransition fadeIn = new FadeTransition(Duration.millis(300), gameMenu);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
    }
    
    /**
     * 隐藏菜单
     */
    private void hideMenu() {
        if (gameMenu != null && mainContainer.getChildren().contains(gameMenu)) {
            FadeTransition fadeOut = new FadeTransition(Duration.millis(300), gameMenu);
            fadeOut.setFromValue(1);
            fadeOut.setToValue(0);
            fadeOut.setOnFinished(e -> mainContainer.getChildren().remove(gameMenu));
            fadeOut.play();
        }
        menuVisible = false;
    }
    
    /**
     * 打开命令输入对话框
     */
    private void openCommandDialog() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("输入命令");
        dialog.setHeaderText("请输入游戏命令：");
        dialog.setContentText("命令：");
        
        // 设置对话框样式
        dialog.getDialogPane().getStyleClass().add("pokemon-dialog");
        
        dialog.showAndWait().ifPresent(command -> {
            if (!command.trim().isEmpty()) {
                sendCommand(command.trim());
            }
        });
    }
    
    /**
     * 发送命令
     */
    private void sendCommand(String command) {
        commandQueue.offer(command);
        appendMessage("> " + command);
    }
    
    /**
     * 添加消息到显示区域
     */
    private void appendMessage(String message) {
        Platform.runLater(() -> {
            if (messageDisplay != null) {
                messageDisplay.appendText(message + "\n");
            }
        });
    }
    
    /**
     * 播放角色移动动画
     */
    private void playMoveAnimation() {
        if (characterSprite != null) {
            TranslateTransition moveTransition = new TranslateTransition(Duration.millis(200), characterSprite);
            moveTransition.setByX(10);
            moveTransition.setAutoReverse(true);
            moveTransition.setCycleCount(2);
            moveTransition.play();
        }
    }
    
    /**
     * 播放物品拾取动画
     */
    private void playItemPickupAnimation() {
        // 可以添加拾取物品的视觉效果
        if (roomItemsList != null) {
            ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(150), roomItemsList);
            scaleTransition.setFromX(1.0);
            scaleTransition.setFromY(1.0);
            scaleTransition.setToX(1.05);
            scaleTransition.setToY(1.05);
            scaleTransition.setAutoReverse(true);
            scaleTransition.setCycleCount(2);
            scaleTransition.play();
        }
    }
    
    /**
     * 播放物品丢弃动画
     */
    private void playItemDropAnimation() {
        if (inventoryList != null) {
            ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(150), inventoryList);
            scaleTransition.setFromX(1.0);
            scaleTransition.setFromY(1.0);
            scaleTransition.setToX(0.95);
            scaleTransition.setToY(0.95);
            scaleTransition.setAutoReverse(true);
            scaleTransition.setCycleCount(2);
            scaleTransition.play();
        }
    }
      /**
     * 播放房间过渡动画
     */
    private void playRoomTransitionAnimation(String newRoomName) {
        if (roomDisplay != null) {
            FadeTransition fadeOut = new FadeTransition(Duration.millis(300), roomDisplay);
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.3);
            
            fadeOut.setOnFinished(e -> {
                updateRoomBackground(newRoomName);
                if (roomNameLabel != null) {
                    roomNameLabel.setText(newRoomName);
                }
                
                FadeTransition fadeIn = new FadeTransition(Duration.millis(300), roomDisplay);
                fadeIn.setFromValue(0.3);
                fadeIn.setToValue(1.0);
                fadeIn.play();
            });
            
            fadeOut.play();
        }
    }
      /**
     * 更新房间背景
     */
    private void updateRoomBackground(String roomName) {
        if (roomBackgroundPane == null) return;
        
        String backgroundPath = roomBackgrounds.getOrDefault(
            roomName.toLowerCase(), 
            roomBackgrounds.get("default")
        );
          try {
            // 尝试使用文件路径加载背景图片
            if (backgroundPath.startsWith("file:")) {
                Image backgroundImage = new Image(backgroundPath);
                if (!backgroundImage.isError()) {
                    // 图片加载成功
                    roomBackgroundPane.setStyle(
                        "-fx-background-image: url('" + backgroundPath + "');" +
                        "-fx-background-size: cover;" +
                        "-fx-background-position: center;" +
                        "-fx-background-repeat: no-repeat;" +
                        "-fx-border-radius: 15px;" +
                        "-fx-background-radius: 15px;"
                    );
                    return;
                }
            } else {
                // 尝试使用资源路径加载
                java.io.InputStream imageStream = getClass().getResourceAsStream(backgroundPath);
                if (imageStream != null) {
                    Image backgroundImage = new Image(imageStream);
                    if (!backgroundImage.isError()) {
                        // 图片加载成功
                        roomBackgroundPane.setStyle(
                            "-fx-background-image: url('" + backgroundPath + "');" +
                            "-fx-background-size: cover;" +
                            "-fx-background-position: center;" +
                            "-fx-background-repeat: no-repeat;" +
                            "-fx-border-radius: 15px;" +
                            "-fx-background-radius: 15px;"
                        );
                        return;
                    }
                }
            }
        } catch (Exception e) {
            // 图片加载失败，使用颜色背景
        }
        
        // 根据房间类型使用不同的颜色背景
        String backgroundStyle = getRoomColorBackground(roomName.toLowerCase());
        roomBackgroundPane.setStyle(backgroundStyle);
    }
      /**
     * 根据房间名称获取颜色背景
     */
    private String getRoomColorBackground(String roomName) {
        String baseStyle = "-fx-border-radius: 15px; -fx-background-radius: 15px; -fx-border-color: #4169E1; -fx-border-width: 2px;";
        
        // 清理房间名称
        String cleanName = roomName.toLowerCase().trim();
        cleanName = cleanName.replaceAll("^in (a|the) ", "").replaceAll("^outside (a|the) ", "");
        
        if (cleanName.contains("office")) {
            return baseStyle + "-fx-background-color: linear-gradient(to bottom, #E6F3FF, #B3D9FF);";
                } else if (cleanName.contains("lab")) {
            return baseStyle + "-fx-background-color: linear-gradient(to bottom, #F0FFF0, #E0FFE0);";
        } else if (cleanName.contains("lecture") || cleanName.contains("theater")) {
            return baseStyle + "-fx-background-color: linear-gradient(to bottom, #FFF8E1, #FFE0B2);";
        } else if (cleanName.contains("pub") || cleanName.contains("tavern")) {
            return baseStyle + "-fx-background-color: linear-gradient(to bottom, #FFF3E0, #FFE0B2);";
        } else if (cleanName.contains("campus") || cleanName.contains("outside")) {
            return baseStyle + "-fx-background-color: linear-gradient(to bottom, #E8F5E8, #A5D6A7);";
        } else if (cleanName.contains("magic") || cleanName.contains("mysterious")) {
            return baseStyle + "-fx-background-color: linear-gradient(to bottom, #E1BEE7, #CE93D8);";
        } else {
            return baseStyle + "-fx-background-color: linear-gradient(to bottom, #87CEEB, #98FB98);";
        }
    }
    
    /**
     * 启动游戏定时器
     */
    private void startGameTimers() {
        // 时间更新定时器
        timeUpdateTimer = new Timeline(new KeyFrame(Duration.seconds(30), e -> updateGameTime()));
        timeUpdateTimer.setCycleCount(Timeline.INDEFINITE);
        timeUpdateTimer.play();
        
        // 天气变化定时器
        weatherAnimation = new Timeline(new KeyFrame(Duration.minutes(5), e -> changeWeather()));
        weatherAnimation.setCycleCount(Timeline.INDEFINITE);
        weatherAnimation.play();
    }
    
    /**
     * 停止游戏定时器
     */
    private void stopGameTimers() {
        if (timeUpdateTimer != null) {
            timeUpdateTimer.stop();
        }
        if (weatherAnimation != null) {
            weatherAnimation.stop();
        }
    }
    
    /**
     * 更新游戏时间
     */
    private void updateGameTime() {
        gameTime += 30; // 每30秒游戏时间增加30分钟
        if (gameTime >= 1440) { // 24小时 = 1440分钟
            gameTime = 0;
        }
        
        Platform.runLater(() -> {
            int hours = gameTime / 60;
            int minutes = gameTime % 60;
            timeLabel.setText(String.format("%02d:%02d", hours, minutes));
        });
    }
    
    /**
     * 改变天气
     */
    private void changeWeather() {
        String[] weathers = {"sunny", "cloudy", "rainy", "snowy", "stormy"};
        currentWeather = weathers[random.nextInt(weathers.length)];
        
        Platform.runLater(() -> {
            weatherLabel.setText(weatherEffects.get(currentWeather));
            updateRoomAtmosphere();
        });
    }
    
    /**
     * 更新房间氛围（根据天气）
     */
    private void updateRoomAtmosphere() {
        if (roomBackgroundPane != null) {
            String weatherFilter = "";
            switch (currentWeather) {
                case "rainy":
                    weatherFilter = "-fx-effect: dropshadow(gaussian, rgba(0, 0, 255, 0.3), 10, 0, 0, 0);";
                    break;
                case "stormy":
                    weatherFilter = "-fx-effect: dropshadow(gaussian, rgba(128, 0, 128, 0.4), 15, 0, 0, 0);";
                    break;
                case "snowy":
                    weatherFilter = "-fx-effect: dropshadow(gaussian, rgba(255, 255, 255, 0.5), 12, 0, 0, 0);";
                    break;
                default:
                    weatherFilter = "";
            }
            
            String currentStyle = roomBackgroundPane.getStyle();
            // 移除旧的天气效果并添加新的
            currentStyle = currentStyle.replaceAll("-fx-effect: [^;]*;", "");
            roomBackgroundPane.setStyle(currentStyle + weatherFilter);
        }
    }
    
    /**
     * 添加状态效果
     */
    private void addStatusEffect(String effectName, String icon, String color) {
        Platform.runLater(() -> {
            Label effect = new Label(icon + " " + effectName);
            effect.getStyleClass().add("status-effect");
            effect.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white;");
            statusEffects.getChildren().add(effect);
            
            // 5秒后自动移除效果
            Timeline removeEffect = new Timeline(new KeyFrame(Duration.seconds(5), e -> {
                statusEffects.getChildren().remove(effect);
            }));
            removeEffect.play();
        });
    }
    
    /**
     * 更新玩家经验
     */
    private void updatePlayerExp(double exp) {
        playerExp += exp;
        double expNeeded = playerLevel * 100.0; // 每级需要等级*100经验
        
        if (playerExp >= expNeeded) {
            playerLevel++;
            playerExp = 0;
            addStatusEffect("升级!", "⭐", "rgba(255, 215, 0, 0.9)");
            playLevelUpAnimation();
        }
        
        Platform.runLater(() -> {
            levelLabel.setText("Lv." + playerLevel);
            expBar.setProgress(playerExp / (playerLevel * 100.0));
        });
    }
    
    /**
     * 播放升级动画
     */
    private void playLevelUpAnimation() {
        if (playerAvatar != null) {
            ScaleTransition scaleUp = new ScaleTransition(Duration.millis(300), playerAvatar);
            scaleUp.setFromX(1.0);
            scaleUp.setFromY(1.0);
            scaleUp.setToX(1.3);
            scaleUp.setToY(1.3);
            
            ScaleTransition scaleDown = new ScaleTransition(Duration.millis(300), playerAvatar);
            scaleDown.setFromX(1.3);
            scaleDown.setFromY(1.3);
            scaleDown.setToX(1.0);
            scaleDown.setToY(1.0);
            
            SequentialTransition levelUpAnim = new SequentialTransition(scaleUp, scaleDown);
            levelUpAnim.play();
        }
    }
    
    // 实现GameView接口的方法
    
    @Override
    public void showWelcome() {
        Platform.runLater(() -> {
            appendMessage("🌟 欢迎来到World of Zuul冒险世界！");
            appendMessage("🎮 这是一个现代化的图形界面游戏");
            appendMessage("💡 提示：");
            appendMessage("  • 使用方向按钮进行移动");
            appendMessage("  • 双击物品进行拾取/丢弃");
            appendMessage("  • 按M键打开游戏菜单");
            appendMessage("  • 使用动作按钮进行游戏操作");
            appendMessage("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        });
    }
    
    @Override
    public String getCommand() {
        try {
            return commandQueue.take();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "quit";
        }
    }
    
    @Override
    public void showMessage(String message) {
        appendMessage(message);
    }
    
    @Override
    public void showGoodbye() {
        Platform.runLater(() -> {
            appendMessage("👋 感谢游玩！再见！");
            Platform.exit();
        });
    }
    
    @Override
    public void showHelp() {
        Platform.runLater(() -> {
            appendMessage("🆘 游戏帮助：");
            appendMessage("");
            appendMessage("🎮 界面操作：");
            appendMessage("  • 使用方向按钮（⬆⬇⬅➡🔼🔽）进行移动");
            appendMessage("  • 双击房间物品进行拾取");
            appendMessage("  • 双击背包物品进行丢弃");
            appendMessage("  • 点击动作按钮执行相应操作");
            appendMessage("");
            appendMessage("⌨️ 键盘快捷键：");
            appendMessage("  • M - 打开/关闭游戏菜单");
            appendMessage("  • ESC - 关闭菜单");
            appendMessage("");
            appendMessage("📝 传统命令（通过菜单输入）：");
            appendMessage("  • go [方向] - 向指定方向移动");
            appendMessage("  • take [物品] - 拾取物品");
            appendMessage("  • drop [物品] - 丢弃物品");
            appendMessage("  • use [物品] - 使用物品");
            appendMessage("  • look - 观察周围");
            appendMessage("  • inventory - 查看背包");
            appendMessage("  • back - 返回上一房间");
            appendMessage("  • help - 显示帮助");
            appendMessage("  • quit - 退出游戏");
            appendMessage("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        });
    }    @Override
    public void updateRoomView(String roomName, String description, Map<String, String> exits, List<String> items) {
        Platform.runLater(() -> {
            // 记录之前的房间名称
            String previousRoom = currentRoomName;
            
            // 播放房间过渡动画
            playRoomTransitionAnimation(roomName);
            currentRoomName = roomName;
            
            // 更新房间描述
            roomDescriptionArea.setText(description);
            
            // 更新小地图位置 - 这是关键修复
            updateCurrentPositionOnMap();
            
            // 更新房间物品列表
            roomItemsList.getItems().clear();
            if (items != null && !items.isEmpty()) {
                for (String item : items) {
                    roomItemsList.getItems().add("📦 " + item);
                }
            } else {
                roomItemsList.getItems().add("[房间内没有物品]");
            }
            
            // 更新可用方向按钮状态
            updateDirectionButtons(exits);
            
            // 显示房间信息
            if (!previousRoom.isEmpty() && !previousRoom.equals(roomName)) {
                appendMessage("🚪 从 " + previousRoom + " 进入了：" + roomName);
            } else {
                appendMessage("🏠 进入了：" + roomName);
            }
            
            if (exits != null && !exits.isEmpty()) {
                appendMessage("🚪 可用出口：" + String.join(", ", exits.keySet()));
            }
        });
    }
    
    @Override
    public void updatePlayerView(String playerName, List<String> inventory, double currentWeight, double maxWeight) {
        Platform.runLater(() -> {
            // 更新玩家名称
            playerNameLabel.setText(playerName);
            
            // 更新负重显示
            double weightRatio = maxWeight > 0 ? currentWeight / maxWeight : 0;
            weightBar.setProgress(weightRatio);
            weightLabel.setText(String.format("负重: %.1f/%.1f kg", currentWeight, maxWeight));
              // 根据负重改变颜色
            if (weightRatio > 0.9) {
                weightBar.getStyleClass().removeAll("weight-bar");
                weightBar.getStyleClass().addAll("weight-bar", "danger");
            } else {
                weightBar.getStyleClass().removeAll("danger");
            }
            
            // 更新背包列表
            inventoryList.getItems().clear();
            if (inventory != null && !inventory.isEmpty()) {
                inventoryList.getItems().addAll(inventory);
            } else {
                inventoryList.getItems().add("[背包为空]");
            }
        });
    }
    
    // 注意：这里删除了重复定义的方法，使用前面的实现
    
    /**
     * 更新方向按钮状态
     */
    private void updateDirectionButtons(Map<String, String> exits) {
        // 重置所有方向按钮
        directionButtons.getChildren().forEach(node -> {
            if (node instanceof Button) {
                node.setDisable(true);
                node.setOpacity(0.5);
            }
        });
        
        // 启用可用方向
        if (exits != null) {
            for (String direction : exits.keySet()) {
                Button dirBtn = findDirectionButton(direction);
                if (dirBtn != null) {
                    dirBtn.setDisable(false);
                    dirBtn.setOpacity(1.0);
                }
            }
        }
    }
    
    /**
     * 查找对应方向的按钮
     */
    private Button findDirectionButton(String direction) {
        for (javafx.scene.Node node : directionButtons.getChildren()) {
            if (node instanceof Button) {
                Button btn = (Button) node;
                if (btn.getOnAction() != null) {
                    // 这里可以通过按钮的用户数据或其他方式识别方向
                    // 简化处理，根据按钮位置推断
                    Integer rowIndex = GridPane.getRowIndex(btn);
                    Integer colIndex = GridPane.getColumnIndex(btn);
                    
                    if (rowIndex != null && colIndex != null) {
                        if (rowIndex == 0 && colIndex == 1 && direction.equals("north")) return btn;
                        if (rowIndex == 2 && colIndex == 1 && direction.equals("south")) return btn;
                        if (rowIndex == 1 && colIndex == 2 && direction.equals("east")) return btn;
                        if (rowIndex == 1 && colIndex == 0 && direction.equals("west")) return btn;
                        if (rowIndex == 0 && colIndex == 0 && direction.equals("up")) return btn;
                        if (rowIndex == 0 && colIndex == 2 && direction.equals("down")) return btn;
                    }
                }
            }
        }
        return null;
    }
    
    // 构造函数
    public ModernGameView(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }
    
    public ModernGameView() {
        // 默认构造函数，用于工厂模式创建
    }
    
    /**
     * 设置主舞台，并初始化界面
     * @param stage JavaFX舞台
     */
    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
        createModernUI();
    }
    
    /**
     * 启动现代化界面
     */
    public void start() {
        // 确保UI已经加载
        if (this.primaryStage == null || this.primaryStage.getScene() == null) {
            throw new IllegalStateException("UI未初始化，请先调用setPrimaryStage方法");
        }
        
        // 初始化游戏状态
        currentRoomName = ""; // 初始设为空，将在游戏开始后更新
        
        // 移除不必要的Explorer栏（如果存在）
        if (mainContainer.getTop() instanceof HBox) {
            HBox header = (HBox) mainContainer.getTop();
            if (header.getStyleClass().contains("explorer")) {
                mainContainer.setTop(createGameHeader()); // 使用我们自定义的游戏头部替代Explorer
            }
        }
        
        // 更新地图显示
        Platform.runLater(() -> {
            initializeMapGrid();
            updateCurrentPositionOnMap();
        });
        
        // 确保所有UI组件已正确初始化
        Platform.runLater(() -> {
            if (roomItemsList != null && roomItemsList.getItems() == null) {
                roomItemsList.getItems().add("[等待加载...]");
            }
            
            if (inventoryList != null && inventoryList.getItems() == null) {
                inventoryList.getItems().add("[背包为空]");
            }
        });
    }
    
    @Override
    public void initialize() {
        Platform.runLater(() -> {
            createModernUI();
            startGameTimers();
        });
    }
    
    @Override
    public void close() {
        stopGameTimers();
        Platform.exit();
    }
    
    /**
     * 执行观察动作的增强反馈
     */
    private void performLookAction() {
        Platform.runLater(() -> {
            // 房间闪烁效果，表示正在观察
            if (roomBackgroundPane != null) {
                FadeTransition lookEffect = new FadeTransition(Duration.millis(200), roomBackgroundPane);
                lookEffect.setFromValue(1.0);
                lookEffect.setToValue(0.7);
                lookEffect.setAutoReverse(true);
                lookEffect.setCycleCount(2);
                lookEffect.play();
            }
            
            // 添加观察状态效果
            addStatusEffect("观察中", "👁️", "rgba(70, 130, 180, 0.8)");
            
            // 提示消息
            appendMessage("🔍 正在仔细观察周围环境...");
        });
    }
    
    /**
     * 执行返回动作的增强反馈
     */
    private void performBackAction() {
        Platform.runLater(() -> {
            // 播放返回动画
            if (characterSprite != null) {
                RotateTransition backRotation = new RotateTransition(Duration.millis(300), characterSprite);
                backRotation.setFromAngle(0);
                backRotation.setToAngle(180);
                backRotation.setAutoReverse(true);
                backRotation.setCycleCount(2);
                backRotation.play();
            }
            
            // 添加返回状态效果
            addStatusEffect("返回", "🔄", "rgba(255, 140, 0, 0.8)");
            
            // 提示消息
            appendMessage("🚶‍♂️ 尝试返回上一个房间...");
        });
    }
    
    /**
     * 执行背包动作的增强反馈
     */
    private void performInventoryAction() {
        Platform.runLater(() -> {
            // 背包高亮效果
            if (inventoryList != null) {
                // 背包列表边框高亮
                String originalStyle = inventoryList.getStyle();
                inventoryList.setStyle(originalStyle + "-fx-border-color: #FFD700; -fx-border-width: 3px;");
                
                // 背包震动效果
                TranslateTransition shake = new TranslateTransition(Duration.millis(50), inventoryList);
                shake.setFromX(0);
                shake.setToX(5);
                shake.setAutoReverse(true);
                shake.setCycleCount(6);
                shake.play();
                
                // 2秒后恢复原样
                Timeline restoreStyle = new Timeline(new KeyFrame(Duration.seconds(2), e -> {
                    inventoryList.setStyle(originalStyle);
                }));
                restoreStyle.play();
            }
            
            // 添加背包状态效果
            addStatusEffect("查看背包", "🎒", "rgba(139, 69, 19, 0.8)");
            
            // 提示消息
            appendMessage("📦 正在检查背包物品...");
        });
    }
    
    /**
     * 执行帮助动作的增强反馈
     */
    private void performHelpAction() {
        Platform.runLater(() -> {
            // 消息区域高亮
            if (messageDisplay != null) {
                String originalStyle = messageDisplay.getStyle();
                messageDisplay.setStyle(originalStyle + "-fx-border-color: #00CED1; -fx-border-width: 2px;");
                
                // 2秒后恢复
                Timeline restoreStyle = new Timeline(new KeyFrame(Duration.seconds(2), e -> {
                    messageDisplay.setStyle(originalStyle);
                }));
                restoreStyle.play();
            }
            
            // 添加帮助状态效果
            addStatusEffect("获取帮助", "💡", "rgba(32, 178, 170, 0.8)");
            
            // 提示消息
            appendMessage("📚 显示游戏帮助信息...");
        });
    }
}
