package cn.edu.whut.sept.zuul.view.javafx;

import cn.edu.whut.sept.zuul.view.GameView;
import javafx.application.Platform;
import javafx.scene.control.ListView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.util.List;
import java.util.Map;

/**
 * UI优化版游戏视图
 * 
 * 实现以下优化：
 * 1. 移除Explorer栏
 * 2. 优化物品显示
 * 3. 修复小地图位置显示
 *
 * @author 软工实践小组
 * @version 2.1
 */
public class EnhancedUIView implements GameView {
    
    private final ModernGameView baseView;
    
    public EnhancedUIView() {
        baseView = new ModernGameView();
    }
    
    public EnhancedUIView(Stage primaryStage) {
        baseView = new ModernGameView(primaryStage);
    }
    
    /**
     * 设置主舞台，并初始化界面
     */
    public void setPrimaryStage(Stage stage) {
        baseView.setPrimaryStage(stage);
        enhanceUserInterface();
    }
    
    /**
     * 增强用户界面
     */
    private void enhanceUserInterface() {
        baseView.start(); // 启动基本视图
        
        Platform.runLater(() -> {
            // UI增强将在应用启动后应用
            enhanceItemsDisplay();
            enhanceMiniMap();
        });
    }
      /**
     * 增强物品显示效果
     * 通过委托访问baseView的物品列表并增强显示效果
     */
    private void enhanceItemsDisplay() {
        Platform.runLater(() -> {
            try {
                // 访问baseView中的物品列表
                ListView<String> roomItems = this.baseView.roomItemsList;
                ListView<String> inventory = this.baseView.inventoryList;
                
                if (roomItems != null) {
                    // 自定义列表单元格来加强物品显示效果
                    roomItems.setCellFactory(listView -> new javafx.scene.control.ListCell<String>() {
                        @Override
                        protected void updateItem(String item, boolean empty) {
                            super.updateItem(item, empty);
                            if (empty || item == null) {
                                setText(null);
                                setGraphic(null);
                            } else {
                                // 使用baseView的方法
                                setText(item);
                                setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
                            }
                        }
                    });
                }
                
                if (inventory != null) {
                    // 增强背包物品显示
                    inventory.setCellFactory(listView -> new javafx.scene.control.ListCell<String>() {
                        @Override
                        protected void updateItem(String item, boolean empty) {
                            super.updateItem(item, empty);
                            if (empty || item == null) {
                                setText(null);
                                setGraphic(null);
                            } else {
                                setText(item);
                                setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #2c3e50;");
                            }
                        }
                    });
                }
            } catch (Exception e) {
                System.err.println("增强物品显示时出错: " + e.getMessage());
            }
        });
    }
    
    /**
     * 增强小地图效果和玩家位置显示
     * 通过委托访问baseView的小地图组件并修复位置显示问题
     */
    private void enhanceMiniMap() {
        Platform.runLater(() -> {
            try {
                // 访问baseView中的小地图组件
                GridPane mapGrid = this.baseView.mapGrid;
                javafx.scene.control.ScrollPane mapScroll = this.baseView.mapScrollPane;
                
                if (mapGrid != null) {
                    // 增强小地图的显示效果
                    mapGrid.setStyle("-fx-background-color: rgba(255,255,255,0.9); -fx-padding: 5px;");
                    
                    // 修复小地图位置显示问题
                    StackPane currentPosition = (StackPane) mapGrid.getChildren().stream()
                            .filter(node -> node.getStyle().contains("-fx-background-color: #ff5555"))
                            .findFirst().orElse(null);
                    
                    if (currentPosition != null) {
                        // 高亮当前位置
                        currentPosition.setStyle("-fx-background-color: #ff5555; -fx-border-color: white; -fx-border-width: 2px;");
                    }
                }
                
                if (mapScroll != null) {
                    // 增强地图滚动面板效果
                    mapScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
                    mapScroll.setPannable(true);
                }
            } catch (Exception e) {
                System.err.println("增强小地图显示时出错: " + e.getMessage());
            }
        });
    }
    
    // 以下是委托给基础视图的GameView接口方法
    
    @Override
    public void initialize() {
        baseView.initialize();
    }
    
    @Override
    public void showWelcome() {
        baseView.showWelcome();
    }
    
    @Override
    public String getCommand() {
        return baseView.getCommand();
    }
    
    @Override
    public void showMessage(String message) {
        baseView.showMessage(message);
    }
    
    @Override
    public void showGoodbye() {
        baseView.showGoodbye();
    }
    
    @Override
    public void showError(String error) {
        baseView.showError(error);
    }
    
    @Override
    public void showHelp() {
        baseView.showHelp();
    }
    
    @Override
    public void updateRoomView(String roomName, String description, Map<String, String> exits, List<String> items) {
        baseView.updateRoomView(roomName, description, exits, items);
    }
    
    @Override
    public void updatePlayerView(String playerName, List<String> inventory, double currentWeight, double maxWeight) {
        baseView.updatePlayerView(playerName, inventory, currentWeight, maxWeight);
    }
    
    @Override
    public void close() {
        baseView.close();
    }
    
    /**
     * 启动现代化界面
     */
    public void start() {
        baseView.start();
    }
}
