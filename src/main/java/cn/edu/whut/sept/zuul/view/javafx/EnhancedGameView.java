package cn.edu.whut.sept.zuul.view.javafx;

import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.animation.ScaleTransition;
import javafx.util.Duration;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;

import java.util.List;
import java.util.Map;

/**
 * 增强版游戏界面视图
 * 提供优化的用户体验，更清晰的物品显示和小地图交互
 * 
 * @author 现代化重构团队
 * @version 2.1
 * @since 2025-06-06
 */
public class EnhancedGameView extends ModernGameView {
    
    public EnhancedGameView() {
        super();
    }
    
    public EnhancedGameView(Stage primaryStage) {
        super(primaryStage);
    }
      /**
     * 覆盖父类方法，实现优化版启动
     */
    @Override
    public void start() {
        // 确保UI已经加载
        if (super.primaryStage == null || super.primaryStage.getScene() == null) {
            throw new IllegalStateException("UI未初始化，请先调用setPrimaryStage方法");
        }
        
        // 初始化游戏状态
        super.currentRoomName = ""; // 初始设为空，将在游戏开始后更新
        
        // 移除不必要的Explorer栏（如果存在）
        if (super.mainContainer.getTop() instanceof HBox) {
            HBox header = (HBox) super.mainContainer.getTop();
            if (header.getStyleClass().contains("explorer")) {
                super.mainContainer.setTop(super.createGameHeader()); // 使用父类的游戏头部替代Explorer
            }
        }
        
        // 更新地图显示
        Platform.runLater(this::initializeEnhancedMapGrid);
        
        // 确保所有UI组件已正确初始化
        Platform.runLater(() -> {
            setupEnhancedItemsDisplay();
            setupBackgroundImageSupport();
        });
    }
    
    /**
     * 初始化增强版地图网格
     */
    private void initializeEnhancedMapGrid() {
        super.initializeMapGrid();
        // 添加地图标题和边框效果
        if (super.mapScrollPane != null) {
            super.mapScrollPane.setStyle("-fx-background: transparent; -fx-border-color: #6495ED; " +
                                        "-fx-border-width: 3px; -fx-border-radius: 10px; " +
                                        "-fx-effect: dropshadow(gaussian, rgba(0,0,128,0.3), 8, 0, 0, 4);");
        }
    }
    
    /**
     * 设置增强版物品显示
     */
    private void setupEnhancedItemsDisplay() {
        // 增强房间物品列表显示
        if (super.roomItemsList != null) {
            super.roomItemsList.setStyle("-fx-font-size: 14px; -fx-background-color: #f8f8ff; " + 
                                       "-fx-border-color: #4169E1; -fx-border-width: 2px; " +
                                       "-fx-border-radius: 8px; -fx-background-radius: 8px; " +
                                       "-fx-effect: dropshadow(gaussian, rgba(100,149,237,0.3), 10, 0, 0, 0);");
            
            // 增强背包物品列表显示
            if (super.inventoryList != null) {
                super.inventoryList.setStyle("-fx-font-size: 14px; -fx-background-color: #f8f8ff; " +
                                           "-fx-border-color: #4169E1; -fx-border-width: 2px; " +
                                           "-fx-border-radius: 8px; -fx-background-radius: 8px; " +
                                           "-fx-effect: dropshadow(gaussian, rgba(100,149,237,0.3), 10, 0, 0, 0);");
            }
        }
        
        // 确保物品列表有初始内容
        if (super.roomItemsList != null && (super.roomItemsList.getItems() == null || super.roomItemsList.getItems().isEmpty())) {
            super.roomItemsList.getItems().add("[等待加载房间物品...]");
        }
        
        if (super.inventoryList != null && (super.inventoryList.getItems() == null || super.inventoryList.getItems().isEmpty())) {
            super.inventoryList.getItems().add("[背包为空]");
        }
    }
      /**
     * 覆盖父类方法，提供增强的房间视图更新
     */
    @Override
    public void updateRoomView(String roomName, String description, Map<String, String> exits, List<String> items) {
        super.updateRoomView(roomName, description, exits, items);
        
        // 额外更新地图和当前位置，并设置自定义背景
        Platform.runLater(() -> {
            enhancedUpdateCurrentPositionOnMap();
            setRoomBackgroundImage(roomName); // 使用我们的自定义背景方法
        });
    }
      /**
     * 增强版更新地图上的当前位置标记
     * 只使用金色背景高亮当前房间，不添加玩家标记
     */    
    private void enhancedUpdateCurrentPositionOnMap() {
        if (super.mapGrid == null || super.currentRoomName == null || super.currentRoomName.isEmpty()) return;
        
        // 清除之前的当前位置标记（金色背景）
        for (javafx.scene.Node node : super.mapGrid.getChildren()) {
            if (node instanceof Label) {
                Label cell = (Label) node;
                String style = cell.getStyle();
                
                // 找到金色背景的单元格（当前位置）
                if (style != null && style.contains("#FFD700")) {
                    // 恢复普通房间样式
                    cell.setStyle("-fx-background-color: #E6F3FF; -fx-border-color: #4169E1; " +
                                "-fx-border-width: 2px; -fx-background-radius: 5px; -fx-border-radius: 5px; " +
                                "-fx-font-size: 10px;");
                }
            }
        }
        
        // 标记当前位置
        int[] currentPos = super.getRoomPosition(super.currentRoomName);
        if (currentPos != null) {
            Label currentCell = null;
            
            // 找到当前位置的单元格
            for (javafx.scene.Node node : super.mapGrid.getChildren()) {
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
            
            // 仅用金色背景高亮当前位置，不添加玩家标记"📍"
            if (currentCell != null) {
                // 设置醒目样式
                currentCell.setStyle("-fx-background-color: #FFD700; -fx-border-color: #FFA500; " +
                                    "-fx-border-width: 3px; -fx-background-radius: 5px; -fx-border-radius: 5px; " +
                                    "-fx-font-size: 10px; -fx-font-weight: bold;");
                
                // 播放位置更新动画
                ScaleTransition pulse = new ScaleTransition(Duration.millis(200), currentCell);
                pulse.setFromX(1.0);
                pulse.setFromY(1.0);
                pulse.setToX(1.2);
                pulse.setToY(1.2);
                pulse.setCycleCount(2);
                pulse.setAutoReverse(true);
                pulse.play();
                
                // 确保这个单元格可见（如果在滚动区域中）
                if (super.mapScrollPane != null) {
                    super.mapScrollPane.setVvalue((double)currentPos[0] / 4); // 假设地图是5x5的
                    super.mapScrollPane.setHvalue((double)currentPos[1] / 4);
                }
            }
        }
    }
    
    /**
     * 配置背景图片支持
     * 此方法为房间添加背景图片支持，图片存储在img/background目录下
     */
    private void setupBackgroundImageSupport() {
        // 确保房间背景容器已初始化
        if (super.roomBackgroundPane != null) {
            super.roomBackgroundPane.setPrefHeight(400); // 增加背景区域高度，为背景图片提供足够空间
            super.roomBackgroundPane.setMaxHeight(400);
        }
    }
      /**
     * 设置房间背景图片，使用本地图片而不是资源路径
     * 由于父类方法是private的，我们创建一个新方法
     */
    public void setRoomBackgroundImage(String roomName) {
        if (super.roomBackgroundPane == null) return;
        
        // 构建图片路径，基于项目根目录的img/background文件夹
        String imagePath = "file:img/background/" + roomName.toLowerCase() + ".jpg";
        // 添加备用图片路径，以防主图片不存在
        String fallbackPath = "file:img/background/lecture.jpg"; // 默认背景
        
        try {
            // 尝试加载图片
            Image backgroundImage = new Image(imagePath, true); // true表示后台加载
            
            // 检查图片加载是否成功
            if (backgroundImage.isError()) {
                // 如果主图片加载失败，尝试加载备用图片
                backgroundImage = new Image(fallbackPath, true);
                if (backgroundImage.isError()) {
                    // 如果备用图片也加载失败，不能调用父类的私有方法
                    // 我们设置一个渐变背景作为后备选择
                    setDefaultGradientBackground(roomName);
                    return;
                }
            }
            
            // 设置背景图片
            BackgroundImage background = new BackgroundImage(
                backgroundImage,
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                new BackgroundSize(100, 100, true, true, true, true)
            );
            
            super.roomBackgroundPane.setBackground(new Background(background));
            
        } catch (Exception e) {
            // 如果加载失败，使用渐变背景
            setDefaultGradientBackground(roomName);
        }
    }
      /**
     * 设置默认渐变背景，作为图片加载失败时的后备选择
     */
    private void setDefaultGradientBackground(String roomName) {
        // 为不同房间设置不同的渐变色，匹配您的背景图片资源
        String gradientStyle = "";
        
        switch (roomName.toLowerCase()) {
            case "lecture":
                gradientStyle = "-fx-background-color: linear-gradient(to bottom, #F0F8FF, #B0C4DE);";
                break;
            case "office":
                gradientStyle = "-fx-background-color: linear-gradient(to bottom, #FFFAF0, #D2B48C);";
                break;
            case "lab":
                gradientStyle = "-fx-background-color: linear-gradient(to bottom, #F0FFF0, #98FB98);";
                break;
            case "campus_hub":
                gradientStyle = "-fx-background-color: linear-gradient(to bottom, #F5F5F5, #A9A9A9);";
                break;
            case "entrance":
                gradientStyle = "-fx-background-color: linear-gradient(to bottom, #FFF8DC, #DEB887);";
                break;
            default:
                gradientStyle = "-fx-background-color: linear-gradient(to bottom, #E6E6FA, #9370DB);";
                break;
        }
        
        super.roomBackgroundPane.setStyle(gradientStyle);
    }
}
