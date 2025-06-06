package cn.edu.whut.sept.zuul.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.BorderPane;

/**
 * 优化后的游戏界面控制器
 * 负责处理优化布局的交互逻辑
 */
public class OptimizedGameController {
    
    @FXML private BorderPane mainContainer;
    
    // 玩家信息相关
    @FXML private ProgressBar weightProgressBar;
    @FXML private ProgressBar expProgressBar;
    
    // 背包与物品相关
    @FXML private ListView<String> inventoryListView;
    @FXML private ListView<String> roomItemsListView;
    
    // 房间相关
    @FXML private Label roomNameLabel;
    @FXML private TextArea roomDescriptionArea;
    @FXML private ImageView roomBackgroundImage;
    
    // 地图相关
    @FXML private StackPane mapContainer;
    
    // 方向按钮
    @FXML private Button northButton;
    @FXML private Button southButton;
    @FXML private Button eastButton;
    @FXML private Button westButton;
    
    // 动作按钮
    @FXML private Button takeButton;
    @FXML private Button dropButton;
    @FXML private Button useButton;
    @FXML private Button lookButton;
    @FXML private Button helpButton;
    @FXML private Button quitButton;
    
    // 命令输入
    @FXML private TextField commandField;
    @FXML private Button sendButton;
    
    // 消息显示
    @FXML private TextArea messageArea;
    
    /**
     * 初始化控制器
     */
    @FXML
    public void initialize() {
        // 设置按钮事件处理
        setupButtonHandlers();
        
        // 设置物品列表的点击事件
        setupListViewEvents();
        
        // 初始化游戏状态
        initGameState();
    }
    
    /**
     * 设置按钮事件处理
     */
    private void setupButtonHandlers() {
        // 方向按钮
        northButton.setOnAction(e -> handleMove("north"));
        southButton.setOnAction(e -> handleMove("south"));
        eastButton.setOnAction(e -> handleMove("east"));
        westButton.setOnAction(e -> handleMove("west"));
        
        // 动作按钮
        takeButton.setOnAction(e -> handleCommand("take"));
        dropButton.setOnAction(e -> handleCommand("drop"));
        useButton.setOnAction(e -> handleCommand("use"));
        lookButton.setOnAction(e -> handleCommand("look"));
        helpButton.setOnAction(e -> handleCommand("help"));
        quitButton.setOnAction(e -> handleCommand("quit"));
        
        // 命令发送按钮
        sendButton.setOnAction(e -> handleSendCommand());
    }
    
    /**
     * 设置列表视图的事件
     */
    private void setupListViewEvents() {
        // 背包列表单击显示详情，双击使用物品
        inventoryListView.setOnMouseClicked(event -> {
            String selectedItem = inventoryListView.getSelectionModel().getSelectedItem();
            if (selectedItem != null) {
                if (event.getClickCount() == 2) {
                    // 双击使用物品
                    handleCommand("use " + selectedItem);
                } else {
                    // 单击显示物品详情
                    showItemDetails(selectedItem, true);
                }
            }
        });
        
        // 房间物品列表单击显示详情，双击拾取物品
        roomItemsListView.setOnMouseClicked(event -> {
            String selectedItem = roomItemsListView.getSelectionModel().getSelectedItem();
            if (selectedItem != null) {
                if (event.getClickCount() == 2) {
                    // 双击拾取物品
                    handleCommand("take " + selectedItem);
                } else {
                    // 单击显示物品详情
                    showItemDetails(selectedItem, false);
                }
            }
        });
    }
    
    /**
     * 初始化游戏状态
     */
    private void initGameState() {
        // 设置初始房间信息
        updateRoomInfo("起始房间", "这是游戏的起始房间，你可以开始探索这个世界。");
        
        // 添加欢迎信息
        addMessage("欢迎来到 World of Zuul Pokemon 版！\n输入 'help' 获取帮助。");
        
        // 设置初始玩家状态
        weightProgressBar.setProgress(0.0);
        expProgressBar.setProgress(0.0);
        
        // 设置示例物品
        inventoryListView.getItems().addAll("小精灵球", "伤药", "魔法饼干");
        roomItemsListView.getItems().addAll("宝箱", "神秘石头");
    }
    
    /**
     * 处理移动命令
     */
    private void handleMove(String direction) {
        addMessage("正在向" + getDirectionName(direction) + "方向移动...");
        
        // 这里应该调用游戏模型中的移动逻辑
        // 示例实现
        String result = "你移动到了" + getDirectionName(direction) + "方向的新房间";
        addMessage(result);
        
        // 更新房间信息 - 示例
        updateRoomInfo(
            getDirectionName(direction) + "方房间", 
            "这是位于" + getDirectionName(direction) + "方向的房间。"
        );
    }
    
    /**
     * 处理命令
     */
    private void handleCommand(String command) {
        addMessage("> " + command);
        
        // 这里应该调用游戏模型来处理命令
        // 示例实现
        String result = "执行命令: " + command;
        addMessage(result);
    }
    
    /**
     * 处理发送命令
     */
    private void handleSendCommand() {
        String command = commandField.getText().trim();
        if (!command.isEmpty()) {
            handleCommand(command);
            commandField.clear();
        }
    }
    
    /**
     * 显示物品详情
     */
    private void showItemDetails(String itemName, boolean isInventoryItem) {
        String location = isInventoryItem ? "背包" : "房间";
        addMessage("查看" + location + "中的物品: " + itemName);
        
        // 这里应该从游戏模型中获取物品详情
        // 示例实现
        String details = "物品名称: " + itemName + "\n";
        details += "描述: 这是一个示例物品描述\n";
        details += "重量: 2.5kg";
        
        addMessage(details);
    }
    
    /**
     * 更新房间信息
     */
    private void updateRoomInfo(String name, String description) {
        roomNameLabel.setText(name);
        roomDescriptionArea.setText(description);
        
        // 这里可以更新房间背景图片
        // 示例：roomBackgroundImage.setImage(new Image(...));
    }
    
    /**
     * 添加消息到消息区域
     */
    private void addMessage(String message) {
        messageArea.appendText(message + "\n\n");
        // 自动滚动到底部
        messageArea.setScrollTop(Double.MAX_VALUE);
    }
    
    /**
     * 获取方向名称
     */
    private String getDirectionName(String direction) {
        switch (direction.toLowerCase()) {
            case "north": return "北";
            case "south": return "南";
            case "east": return "东";
            case "west": return "西";
            default: return direction;
        }
    }
}
