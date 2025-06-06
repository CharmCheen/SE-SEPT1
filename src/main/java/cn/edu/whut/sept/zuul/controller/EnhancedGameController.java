package cn.edu.whut.sept.zuul.controller;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.FlowPane;
// 移除未使用的导入
import javafx.util.Duration;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * 增强版游戏界面控制器
 * 添加了观察机制和更直观的物品栏
 */
public class EnhancedGameController {
    
    @FXML private BorderPane mainContainer;
    
    // 玩家信息相关
    @FXML private ProgressBar weightProgressBar;
    @FXML private ProgressBar expProgressBar;
    @FXML private Label inventoryCountLabel;
      // 背包与物品相关
    @FXML private ListView<String> inventoryListView;
    @FXML private ListView<String> roomItemsListView;
    @FXML private VBox roomItemsContainer;
    @FXML private FlowPane roomItemsFlowPane;
    @FXML private Label roomItemsHiddenLabel;
    
    // 房间相关
    @FXML private Label roomNameLabel;
    @FXML private TextArea roomDescriptionArea;
    @FXML private ImageView roomBackgroundImage;
    
    // 小地图相关
    @FXML private GridPane miniMapGrid;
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
    
    // 当前房间是否已被观察
    private boolean roomObserved = false;
    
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
        
        // 初始化小地图
        setupMiniMap();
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
        lookButton.getStyleClass().add("look-button");
        lookButton.setOnAction(e -> handleLook());
        takeButton.setOnAction(e -> handleTake());
        dropButton.setOnAction(e -> handleDrop());
        useButton.setOnAction(e -> handleUse());
        helpButton.setOnAction(e -> handleCommand("help"));
        quitButton.setOnAction(e -> handleCommand("quit"));
        
        // 命令发送按钮
        sendButton.setOnAction(e -> handleSendCommand());
    }
      /**
     * 处理观察房间动作
     */
    private void handleLook() {
        addMessage("你仔细观察了房间...");
        
        // 播放观察动画
        playObservationAnimation();
        
        // 设置房间为已观察状态
        roomObserved = true;
        
        // 显示物品列表
        showRoomItems();
        
        // 触发按钮动画效果
        animateLookButton();
        
        // 根据当前房间名称添加一些观察到的详细信息
        String roomName = roomNameLabel.getText();
        String details;
        
        if (roomName.contains("森林")) {
            details = "你仔细观察四周，注意到树丛中隐藏着一些物品。空气中有花香，远处似乎有水声。";
        } else if (roomName.contains("北")) {
            details = "你在北边的房间里发现了一些被遗弃的物品。墙上的画作讲述着古老的传说。";
        } else if (roomName.contains("南")) {
            details = "南边的房间里有些温暖，你注意到角落里放着一些可能有用的物品。";
        } else if (roomName.contains("东")) {
            details = "东边房间的光线很好，照亮了房间里散落的物品。有些看起来相当值得收集。";
        } else if (roomName.contains("西")) {
            details = "西边房间较为昏暗，你眯着眼睛看到了几件物品藏在阴影中。";
        } else {
            details = "你注意到房间角落有一些物品。仔细观察后，你发现它们可能对你的冒险有所帮助。";
        }
        
        addMessage(details);
    }
    
    /**
     * 播放观察按钮动画效果
     */
    private void animateLookButton() {
        // 创建缩放动画
        ScaleTransition scaleUp = new ScaleTransition(Duration.millis(300), lookButton);
        scaleUp.setToX(1.1);
        scaleUp.setToY(1.1);
        
        ScaleTransition scaleDown = new ScaleTransition(Duration.millis(300), lookButton);
        scaleDown.setToX(1.0);
        scaleDown.setToY(1.0);
        
        // 播放动画序列
        scaleUp.setOnFinished(e -> scaleDown.play());
        scaleUp.play();
    }
    
    /**
     * 播放观察房间的动画效果
     */
    private void playObservationAnimation() {
        // 创建一个覆盖层用于动画效果
        StackPane overlay = new StackPane();
        overlay.getStyleClass().add("observed-transition");
        overlay.setOpacity(0);
        
        // 添加到房间背景上方
        StackPane roomBackground = (StackPane) roomBackgroundImage.getParent();
        roomBackground.getChildren().add(overlay);
        
        // 创建淡入淡出动画
        FadeTransition fadeIn = new FadeTransition(Duration.millis(500), overlay);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(0.8);
        
        FadeTransition fadeOut = new FadeTransition(Duration.millis(500), overlay);
        fadeOut.setFromValue(0.8);
        fadeOut.setToValue(0);
        fadeOut.setDelay(Duration.millis(300));
        
        // 播放动画序列
        fadeIn.setOnFinished(e -> fadeOut.play());
        fadeIn.play();
        
        // 完成后移除覆盖层
        fadeOut.setOnFinished(e -> roomBackground.getChildren().remove(overlay));
    }    /**
     * 显示房间物品
     */
    private void showRoomItems() {
        // 创建淡出效果
        FadeTransition fadeOut = new FadeTransition(Duration.millis(300), roomItemsContainer);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.3);
        
        // 创建淡入效果
        FadeTransition fadeIn = new FadeTransition(Duration.millis(500), roomItemsContainer);
        fadeIn.setFromValue(0.3);
        fadeIn.setToValue(1.0);
        
        // 设置动画回调
        fadeOut.setOnFinished(e -> {
            // 移除隐藏状态的样式
            roomItemsContainer.getStyleClass().remove("room-items-hidden");
            
            // 添加已观察样式
            roomItemsContainer.getStyleClass().add("room-items-revealed");
            
            // 隐藏提示文本
            roomItemsHiddenLabel.setVisible(false);
            
            // 启用拾取按钮
            takeButton.setDisable(false);
            
            // 清除旧的物品按钮
            roomItemsFlowPane.getChildren().clear();
            
            // 获取根据房间类型确定的物品列表
            List<String> roomItems = getRoomItemsByLocation();
            
            // 清除旧的物品列表
            roomItemsListView.getItems().clear();
            roomItemsListView.getItems().addAll(roomItems);            // 为每个物品创建一个按钮
            for (String item : roomItems) {
                // 创建未知状态的物品按钮（显示问号）
                Button itemButton = createItemButton(item, false);
                
                // 设置点击事件 - 显示物品弹窗
                itemButton.setOnAction(event -> {
                    showItemPopup(item, false);
                    
                    // 当用户点击查看物品后，刷新该按钮为已知状态
                    int index = roomItems.indexOf(item);
                    if (index >= 0 && index < roomItemsFlowPane.getChildren().size()) {
                        Button updatedButton = createItemButton(item, true);
                        updatedButton.setOnAction(clickEvent -> showItemPopup(item, false));
                        roomItemsFlowPane.getChildren().set(index, updatedButton);
                    }
                });
                
                // 添加到流布局容器
                roomItemsFlowPane.getChildren().add(itemButton);
            }
            
            // 启动淡入动画
            fadeIn.play();
        });
        
        // 开始动画序列
        fadeOut.play();
    }
    
    /**
     * 根据所在房间获取相应的物品列表
     */
    private List<String> getRoomItemsByLocation() {
        String roomName = roomNameLabel.getText();
        List<String> items = new ArrayList<>();
        
        if (roomName.contains("森林")) {
            items.addAll(Arrays.asList("神秘果实", "树枝", "古老的护身符", "小精灵球"));
        } else if (roomName.contains("北")) {
            items.addAll(Arrays.asList("古老的书籍", "地图碎片", "治疗药剂"));
        } else if (roomName.contains("南")) {
            items.addAll(Arrays.asList("火石", "宝箱", "坚硬的壳"));
        } else if (roomName.contains("东")) {
            items.addAll(Arrays.asList("雷电石", "技能卷轴", "进化石"));
        } else if (roomName.contains("西")) {
            items.addAll(Arrays.asList("水石", "神秘石头", "隐形眼镜"));
        } else {
            // 默认中央房间
            items.addAll(Arrays.asList("宝箱", "神秘石头", "古老的书籍", "魔法饼干"));
        }
        
        return items;
    }
      /**
     * 创建物品按钮
     * @param text 显示的文本或物品类型
     * @param isKnown 是否已知物品类型
     * @return 带有适当样式的按钮
     */
    private Button createItemButton(String text, boolean isKnown) {
        Button button = new Button();
        button.getStyleClass().add("item-entity-button");
        
        if (isKnown) {
            // 根据物品类型设置不同的图标和样式
            button.setText("");
            
            // 根据物品名称决定物品类型和图标
            String itemType = getItemType(text);
            button.getStyleClass().add("item-" + itemType);
            
            // 添加提示文本
            button.setTooltip(new Tooltip(text));
        } else {
            // 未知物品显示问号
            button.setText("?");
            button.getStyleClass().add("item-unknown");
        }
        
        return button;
    }
    
    /**
     * 根据物品名称确定物品类型
     */
    private String getItemType(String itemName) {
        itemName = itemName.toLowerCase();
        if (itemName.contains("剑") || itemName.contains("刀") || itemName.contains("匕首") ||
            itemName.contains("sword") || itemName.contains("knife") || itemName.contains("dagger")) {
            return "weapon";
        } else if (itemName.contains("药水") || itemName.contains("药剂") || itemName.contains("potion") ||
                  itemName.contains("药") || itemName.contains("elixir")) {
            return "potion";
        } else if (itemName.contains("钥匙") || itemName.contains("key")) {
            return "key";
        } else if (itemName.contains("书") || itemName.contains("卷轴") || itemName.contains("book") || 
                  itemName.contains("scroll") || itemName.contains("笔记") || itemName.contains("note")) {
            return "book";
        } else if (itemName.contains("金币") || itemName.contains("硬币") || itemName.contains("coin") ||
                  itemName.contains("宝石") || itemName.contains("金") || itemName.contains("钻石")) {
            return "treasure";
        } else if (itemName.contains("饼干") || itemName.contains("cookie") || itemName.contains("食物") ||
                  itemName.contains("food") || itemName.contains("面包") || itemName.contains("bread")) {
            return "food";
        } else if (itemName.contains("地图") || itemName.contains("map")) {
            return "map";
        } else {
            return "misc";
        }
    }
      /**
     * 显示物品弹窗
     */
    private void showItemPopup(String itemName, boolean isInventoryItem) {
        // 创建弹窗主容器
        VBox popupContent = new VBox();
        popupContent.getStyleClass().add("item-popup");
        popupContent.setMaxWidth(450); // 限制最大宽度，让弹窗更美观
        popupContent.setMinWidth(350); // 设置最小宽度确保内容显示完整
        
        // 创建标题区域（带图标）
        HBox titleBox = new HBox(10);
        titleBox.setAlignment(javafx.geometry.Pos.CENTER);
        titleBox.getStyleClass().add("popup-title-box");
        
        // 添加物品图标（根据物品类型选择不同图标）
        Label iconLabel = new Label();
        iconLabel.getStyleClass().add("item-icon");
        
        if (itemName.contains("魔法")) {
            iconLabel.setText("✨"); // 魔法物品使用星光图标
        } else if (itemName.contains("饼干")) {
            iconLabel.setText("🍪"); // 饼干图标
        } else if (itemName.contains("球")) {
            iconLabel.setText("⚪"); // 精灵球
        } else if (itemName.contains("果实")) {
            iconLabel.setText("🍎"); // 果实图标
        } else if (itemName.contains("石头")) {
            iconLabel.setText("💎"); // 石头图标
        } else if (itemName.contains("药")) {
            iconLabel.setText("💊"); // 药物图标
        } else {
            iconLabel.setText("📦"); // 默认物品图标
        }
        
        // 创建标题
        Label titleLabel = new Label(itemName);
        titleLabel.getStyleClass().add("popup-title");
        
        titleBox.getChildren().addAll(iconLabel, titleLabel);
          // 获取物品描述
        String description = getItemDescription(itemName);
        
        // 创建描述容器，使用更好的布局
        VBox detailsBox = new VBox(8);
        detailsBox.getStyleClass().add("popup-details");
        
        // 分割描述文本，为不同部分应用样式
        String[] parts = description.split("\n\n");
        
        // 主要描述
        Label mainDescLabel = new Label(parts[0]);
        mainDescLabel.getStyleClass().add("popup-main-desc");
        mainDescLabel.setWrapText(true);
        
        // 添加主要描述
        detailsBox.getChildren().add(mainDescLabel);
        
        // 如果有额外部分（重量、价值等），单独处理
        if (parts.length > 1) {
            // 创建属性网格
            GridPane attributeGrid = new GridPane();
            attributeGrid.getStyleClass().add("item-attributes-grid");
            attributeGrid.setHgap(10);
            attributeGrid.setVgap(5);
            
            // 解析并添加属性
            String[] attributes = parts[1].split("\n");
            for (int i = 0; i < attributes.length; i++) {
                String attr = attributes[i];
                if (attr.contains(":")) {
                    String[] keyValue = attr.split(":", 2);
                    
                    // 添加属性名称
                    Label keyLabel = new Label(keyValue[0] + ":");
                    keyLabel.getStyleClass().add("attribute-key");
                    attributeGrid.add(keyLabel, 0, i);
                    
                    // 添加属性值（应用相应的样式）
                    Label valueLabel = new Label(keyValue[1].trim());
                    if (keyValue[0].contains("价值")) {
                        valueLabel.getStyleClass().add("attribute-value-gold");
                    } else if (keyValue[0].contains("重量")) {
                        valueLabel.getStyleClass().add("attribute-value-weight");
                    } else {
                        valueLabel.getStyleClass().add("attribute-value");
                    }
                    attributeGrid.add(valueLabel, 1, i);
                } else {
                    // 对于没有冒号的行，跨列显示
                    Label fullLineLabel = new Label(attr);
                    GridPane.setColumnSpan(fullLineLabel, 2);
                    attributeGrid.add(fullLineLabel, 0, i);
                }
            }
            
            detailsBox.getChildren().add(attributeGrid);
        }
        
        // 如果有第三部分（特殊属性），单独添加
        if (parts.length > 2) {
            Label specialLabel = new Label(parts[2]);
            specialLabel.getStyleClass().add("special-attribute");
            specialLabel.setWrapText(true);
            detailsBox.getChildren().add(specialLabel);
        }
        
        // 创建分隔线
        Separator separator = new Separator();
        separator.getStyleClass().add("popup-separator");
        
        // 创建按钮容器
        HBox buttonBox = new HBox();
        buttonBox.getStyleClass().add("popup-buttons");
        
        // 创建按钮 - 根据物品位置显示不同按钮
        if (isInventoryItem) {
            Button useButton = new Button("使用物品");
            useButton.getStyleClass().add("use-button");
            useButton.setOnAction(event -> {
                // 关闭弹窗
                mainContainer.getChildren().remove(mainContainer.getChildren().size() - 1);
                
                // 使用物品
                handleCommand("use " + itemName);
            });
            
            Button dropButton = new Button("丢弃物品");
            dropButton.getStyleClass().add("drop-button");
            dropButton.setOnAction(event -> {
                // 关闭弹窗
                mainContainer.getChildren().remove(mainContainer.getChildren().size() - 1);
                
                // 丢弃物品
                handleDrop();
            });
            
            Button cancelButton = new Button("关闭");
            cancelButton.getStyleClass().add("cancel-button");
            cancelButton.setOnAction(event -> {
                // 关闭弹窗
                mainContainer.getChildren().remove(mainContainer.getChildren().size() - 1);
            });
            
            buttonBox.getChildren().addAll(useButton, dropButton, cancelButton);
        } else {
            Button pickupButton = new Button("拾取物品");
            pickupButton.getStyleClass().add("pickup-button");
            pickupButton.setOnAction(event -> {
                // 关闭弹窗
                mainContainer.getChildren().remove(mainContainer.getChildren().size() - 1);
                
                // 拾取物品
                handleTake(itemName);
            });
            
            Button examineButton = new Button("仔细检查");
            examineButton.getStyleClass().add("examine-button");
            examineButton.setOnAction(event -> {
                // 关闭弹窗
                mainContainer.getChildren().remove(mainContainer.getChildren().size() - 1);
                
                // 发送检查命令
                addMessage("你仔细检查了" + itemName + "，但没有发现新的线索。");
            });
            
            Button cancelButton = new Button("关闭");
            cancelButton.getStyleClass().add("cancel-button");
            cancelButton.setOnAction(event -> {
                // 关闭弹窗
                mainContainer.getChildren().remove(mainContainer.getChildren().size() - 1);
            });
            
            buttonBox.getChildren().addAll(pickupButton, examineButton, cancelButton);
        }
        
        // 组装弹窗
        popupContent.getChildren().addAll(titleBox, detailsBox, separator, buttonBox);
        
        // 创建半透明覆盖层
        StackPane overlay = new StackPane();
        overlay.getStyleClass().add("popup-overlay");
        overlay.getChildren().add(popupContent);
        
        // 显示弹窗
        mainContainer.getChildren().add(overlay);
        
        // 设置弹窗位置居中
        StackPane.setAlignment(popupContent, javafx.geometry.Pos.CENTER);
    }
    
    /**
     * 获取物品详细描述
     */
    private String getItemDescription(String itemName) {
        String description;
        
        switch (itemName) {
            case "小精灵球":
                description = "用于捕捉小精灵的特殊球。按下中央按钮可以将小精灵收入其中。\n\n重量: 0.5kg\n价值: 300金币\n\n可以重复使用，捕获率取决于目标小精灵的状态。";
                break;
            case "伤药":
                description = "治疗受伤的小精灵，可以恢复20点生命值。\n\n重量: 0.2kg\n价值: 150金币\n\n使用后消失。可以在战斗中使用。";
                break;
            case "魔法饼干":
                description = "散发奇特光芒的饼干，食用后可以增加背包容量！\n\n重量: 0.1kg\n价值: 500金币\n\n稀有物品。使用后增加5个背包容量并提高下一次行动的成功率。";
                break;
            case "宝箱":
                description = "一个锁着的宝箱，需要钥匙才能打开。表面有精致的雕刻。\n\n重量: 10.0kg\n价值: 1000金币\n\n需要钥匙或开锁工具。可能包含珍贵物品。";
                break;
            case "神秘石头":
                description = "表面有奇怪纹路的石头，摸起来温暖。在特定地点可能会有奇特反应。\n\n重量: 2.0kg\n价值: 750金币\n\n可能与某些谜题有关。";
                break;
            default:
                description = "这是一个看起来很有趣的物品，也许可以拾取它看看有什么用途。\n\n重量: 1.0kg\n价值: 100金币";
        }
        
        return description;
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
            if (!roomObserved) {
                addMessage("你需要先观察房间，才能看清物品。");
                return;
            }
            
            String selectedItem = roomItemsListView.getSelectionModel().getSelectedItem();
            if (selectedItem != null) {
                if (event.getClickCount() == 2) {
                    // 双击拾取物品
                    handleTake(selectedItem);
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
        updateRoomInfo("神秘森林入口", "你站在一片神秘的森林入口。四周是茂密的树木，空气中弥漫着神秘的气息。");
        
        // 添加欢迎信息
        addMessage("欢迎来到 World of Zuul Pokemon 版！\n输入 'help' 获取帮助，或点击'观察房间'来发现周围的物品。");
        
        // 设置初始玩家状态
        weightProgressBar.setProgress(0.1);
        expProgressBar.setProgress(0.0);
        
        // 设置示例物品和物品计数
        inventoryListView.getItems().addAll("小精灵球", "伤药", "魔法饼干");
        updateInventoryCount(3, 20);
        
        // 初始状态下房间物品是隐藏的
        roomObserved = false;
        roomItemsContainer.getStyleClass().add("room-items-hidden");
        takeButton.setDisable(true);
    }
      /**
     * 设置小地图
     */
    private void setupMiniMap() {
        // 清除现有内容
        miniMapGrid.getChildren().clear();
        
        // 设置小地图背景
        miniMapGrid.setStyle("-fx-background-color: rgba(230, 240, 255, 0.7); -fx-grid-lines-visible: true;");
        miniMapGrid.setHgap(8);
        miniMapGrid.setVgap(8);
        
        // 创建初始房间网格 - 3x3 的房间布局
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                // 创建房间容器
                StackPane roomPane = new StackPane();
                roomPane.getStyleClass().add("map-room");
                
                // 如果是中央房间，设置为当前房间样式
                if (row == 1 && col == 1) {
                    roomPane.getStyleClass().add("map-current-room");
                    
                    // 添加房间标签
                    Label roomLabel = new Label("起始大厅");
                    roomLabel.getStyleClass().add("map-room-label");
                    roomPane.getChildren().add(roomLabel);
                } else {
                    // 根据位置设置不同的房间名称
                    String roomName = getRoomNameByLocation(row, col);
                    Label roomLabel = new Label(roomName);
                    roomLabel.getStyleClass().add("map-room-label");
                    roomPane.getChildren().add(roomLabel);
                }
                
                // 设置到网格中
                GridPane.setRowIndex(roomPane, row);
                GridPane.setColumnIndex(roomPane, col);
                miniMapGrid.getChildren().add(roomPane);
            }
        }
        
        // 添加房间之间的连接和方向指示
        addRoomConnections(1, 1); // 连接中央房间与其他房间
        addDirectionArrows(1, 1); // 为中央房间添加方向指示
        
        // 设置小地图可视化参数
        miniMapGrid.setPadding(new javafx.geometry.Insets(10));
    }
    
    /**
     * 根据位置获取房间名称
     */
    private String getRoomNameByLocation(int row, int col) {
        if (row == 0 && col == 0) return "宝库";
        if (row == 0 && col == 1) return "北方走廊";
        if (row == 0 && col == 2) return "实验室";
        if (row == 1 && col == 0) return "西侧大厅";
        if (row == 1 && col == 1) return "起始大厅";
        if (row == 1 && col == 2) return "东侧大厅";
        if (row == 2 && col == 0) return "图书室";
        if (row == 2 && col == 1) return "南方走廊";
        if (row == 2 && col == 2) return "储藏室";
        return "未知房间";
    }
      /**
     * 更新物品计数
     */
    private void updateInventoryCount(int current, int max) {
        inventoryCountLabel.setText(current + "/" + max);
        
        // 根据物品数量设置不同的样式和警告
        if (current >= max) {
            inventoryCountLabel.getStyleClass().add("warning");
            inventoryCountLabel.setText(current + "/" + max + " (已满!)");
            addMessage("警告：你的背包已经满了！无法再拾取更多物品。");
        } else if (current >= max - 3) {
            inventoryCountLabel.getStyleClass().add("warning");
            inventoryCountLabel.setText(current + "/" + max + " (即将满)");
            
            if (current == max - 1) {
                addMessage("警告：你的背包几乎已满！只能再拾取1个物品。");
            } else {
                addMessage("警告：你的背包快满了！还能拾取" + (max - current) + "个物品。");
            }
        } else {
            inventoryCountLabel.getStyleClass().remove("warning");
        }
        
        // 更新背包重量也反映在进度条上
        double weightPercentage = (double) current / max;
        weightProgressBar.setProgress(weightPercentage);
        
        // 根据背包重量调整进度条颜色
        String weightBarStyle;
        if (weightPercentage > 0.8) {
            weightBarStyle = "-fx-accent: #FF4500;"; // 接近满时显示红色
        } else if (weightPercentage > 0.6) {
            weightBarStyle = "-fx-accent: #FFA500;"; // 较重时显示橙色
        } else {
            weightBarStyle = "-fx-accent: #32CD32;"; // 正常时显示绿色
        }
        weightProgressBar.setStyle(weightBarStyle);
    }
      /**
     * 处理移动命令
     */
    private void handleMove(String direction) {
        addMessage("正在向" + getDirectionName(direction) + "方向移动...");
        
        // 移动前先准备过渡动画
        FadeTransition fadeOut = new FadeTransition(Duration.millis(200), roomItemsContainer);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.3);
        
        fadeOut.setOnFinished(e -> {
            // 重置房间观察状态
            roomObserved = false;
            
            // 重置房间物品容器的样式
            roomItemsContainer.getStyleClass().remove("room-items-revealed");
            roomItemsContainer.getStyleClass().add("room-items-hidden");
            roomItemsHiddenLabel.setVisible(true);
            takeButton.setDisable(true);
            roomItemsListView.getItems().clear();
            
            // 这里应该调用游戏模型中的移动逻辑
            // 示例实现
            String result = "你到达了" + getDirectionName(direction) + "方向的新房间";
            addMessage(result);
            
            // 根据方向生成房间名称和描述
            String roomName;
            String roomDesc;
            
            switch (direction.toLowerCase()) {
                case "north":
                    roomName = "神秘的北方大厅";
                    roomDesc = "这是一个宽敞的大厅，墙上挂着古老的绘画。空气中有淡淡的花香，地面上似乎有些什么东西。";
                    break;
                case "south":
                    roomName = "温暖的南方庭院";
                    roomDesc = "阳光照射在这个温暖的庭院里。有几个花盆整齐地排列着，庭院的一角有一张石椅。";
                    break;
                case "east":
                    roomName = "明亮的东方商店";
                    roomDesc = "这是一个充满光线的房间，看起来像是一个废弃的商店。柜台和架子上可能还有一些物品。";
                    break;
                case "west":
                    roomName = "昏暗的西方书房";
                    roomDesc = "这个房间光线昏暗，书架排列在墙边，地上散落着一些书籍和卷轴。";
                    break;
                default:
                    roomName = "中央大厅";
                    roomDesc = "这是地下城的中央大厅，四周通往不同的区域。地面上铺着华丽的地毯，墙上的火把照亮了整个空间。";
            }
            
            // 更新房间信息
            updateRoomInfo(roomName, roomDesc);
            
            // 更新小地图
            updatePlayerPositionOnMap(direction);
            
            // 房间变化后恢复物品容器的透明度
            FadeTransition fadeIn = new FadeTransition(Duration.millis(200), roomItemsContainer);
            fadeIn.setFromValue(0.3);
            fadeIn.setToValue(1.0);
            fadeIn.play();
        });
        
        // 开始动画
        fadeOut.play();
    }    /**
     * 更新玩家在小地图上的位置
     */
    private void updatePlayerPositionOnMap(String direction) {
        // 清除所有房间的当前位置标记和玩家标记
        for (int i = 0; i < miniMapGrid.getChildren().size(); i++) {
            if (miniMapGrid.getChildren().get(i) instanceof StackPane) {
                StackPane roomPane = (StackPane) miniMapGrid.getChildren().get(i);
                
                // 移除当前房间样式
                roomPane.getStyleClass().remove("map-current-room");
                
                // 移除玩家标记
                roomPane.getChildren().removeIf(node -> node.getStyleClass().contains("player-marker"));
            }
        }
        
        // 确定新的当前房间位置
        int currentRow = 1; // 默认在中间
        int currentCol = 1;
        
        // 根据方向更新位置
        if ("north".equals(direction)) {
            currentRow = 0;
        } else if ("south".equals(direction)) {
            currentRow = 2;
        } else if ("east".equals(direction)) {
            currentCol = 2;
        } else if ("west".equals(direction)) {
            currentCol = 0;
        }
        
        // 确保地图网格是完整的
        ensureMapGridComplete();
        
        // 找到新位置的房间节点并更新样式
        for (int i = 0; i < miniMapGrid.getChildren().size(); i++) {
            if (miniMapGrid.getChildren().get(i) instanceof StackPane) {
                StackPane roomPane = (StackPane) miniMapGrid.getChildren().get(i);
                
                Integer roomRow = GridPane.getRowIndex(roomPane);
                Integer roomCol = GridPane.getColumnIndex(roomPane);
                
                if (roomRow != null && roomCol != null && roomRow == currentRow && roomCol == currentCol) {
                    // 设置当前房间样式
                    roomPane.getStyleClass().add("map-current-room");
                    
                    // 更新房间名称显示
                    Label roomLabel = null;
                    for (javafx.scene.Node child : roomPane.getChildren()) {
                        if (child instanceof Label) {
                            roomLabel = (Label) child;
                            break;
                        }
                    }
                    
                    // 如果没有房间标签，则创建一个
                    if (roomLabel == null) {
                        roomLabel = new Label();
                        roomPane.getChildren().add(roomLabel);
                    }
                    
                    // 根据方向设置房间名称
                    String roomName;
                    if (roomRow == 0 && roomCol == 1) {
                        roomName = "北方大厅";
                    } else if (roomRow == 2 && roomCol == 1) {
                        roomName = "南方庭院";
                    } else if (roomRow == 1 && roomCol == 2) {
                        roomName = "东方商店";
                    } else if (roomRow == 1 && roomCol == 0) {
                        roomName = "西方书房";
                    } else {
                        roomName = "中央大厅";
                    }
                    roomLabel.setText(roomName);
                    
                    // 添加玩家标记
                    javafx.scene.shape.Circle playerMarker = new javafx.scene.shape.Circle(10);
                    playerMarker.getStyleClass().add("player-marker");
                    roomPane.getChildren().add(playerMarker);
                    
                    // 添加箭头指向可行方向
                    addDirectionArrows(currentRow, currentCol);
                    
                    // 确保地图滚动至当前房间可见
                    ScrollPane mapScrollPane = (ScrollPane) miniMapGrid.getParent().getParent();
                    miniMapGrid.layout();
                    double viewportWidth = mapScrollPane.getViewportBounds().getWidth();
                    double viewportHeight = mapScrollPane.getViewportBounds().getHeight();
                    double contentWidth = miniMapGrid.getBoundsInLocal().getWidth();
                    double contentHeight = miniMapGrid.getBoundsInLocal().getHeight();
                    
                    // 计算应该滚动的位置，使当前房间居中
                    double hScrollPos = (roomCol / 2.0) * contentWidth - (viewportWidth / 2);
                    double vScrollPos = (roomRow / 2.0) * contentHeight - (viewportHeight / 2);
                    
                    // 设置滚动位置
                    if (contentWidth > viewportWidth) {
                        mapScrollPane.setHvalue(hScrollPos / (contentWidth - viewportWidth));
                    }
                    if (contentHeight > viewportHeight) {
                        mapScrollPane.setVvalue(vScrollPos / (contentHeight - viewportHeight));
                    }
                    
                    break;
                }
            }
        }
    }
    
    /**
     * 确保地图网格是完整的，所有房间都显示出来
     */
    private void ensureMapGridComplete() {
        // 检查所有可能的位置并创建缺失的房间
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                // 跳过不需要的角落位置
                if ((row == 0 && col == 0) || (row == 0 && col == 2) || 
                    (row == 2 && col == 0) || (row == 2 && col == 2)) {
                    continue;
                }
                
                boolean roomExists = false;
                
                // 检查此位置是否已存在房间
                for (javafx.scene.Node node : miniMapGrid.getChildren()) {
                    if (node instanceof StackPane) {
                        Integer nodeRow = GridPane.getRowIndex(node);
                        Integer nodeCol = GridPane.getColumnIndex(node);
                        
                        if (nodeRow != null && nodeCol != null && nodeRow == row && nodeCol == col) {
                            roomExists = true;
                            break;
                        }
                    }
                }
                
                // 如果不存在则创建新房间
                if (!roomExists) {
                    StackPane newRoom = new StackPane();
                    newRoom.getStyleClass().add("map-room");
                    
                    // 设置房间位置
                    GridPane.setRowIndex(newRoom, row);
                    GridPane.setColumnIndex(newRoom, col);
                    
                    // 添加房间标签
                    String roomName;
                    if (row == 0 && col == 1) {
                        roomName = "北方大厅";
                    } else if (row == 2 && col == 1) {
                        roomName = "南方庭院";
                    } else if (row == 1 && col == 2) {
                        roomName = "东方商店";
                    } else if (row == 1 && col == 0) {
                        roomName = "西方书房";
                    } else {
                        roomName = "中央大厅";
                    }
                    Label roomLabel = new Label(roomName);
                    newRoom.getChildren().add(roomLabel);
                    
                    // 添加到网格
                    miniMapGrid.getChildren().add(newRoom);
                }
            }
        }
        
        // 添加连接路径
        clearAndAddPaths();
    }
    
    /**
     * 清除并添加房间间的连接路径
     */
    private void clearAndAddPaths() {
        // 删除所有旧的路径线
        miniMapGrid.getChildren().removeIf(node -> node instanceof javafx.scene.shape.Line);
        
        // 添加连接路径 - 水平路径
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 2; col++) {
                // 只添加中间行的连接
                if (row != 1) {
                    continue;
                }
                
                // 创建从(row,col)到(row,col+1)的连接
                javafx.scene.shape.Line path = new javafx.scene.shape.Line();
                path.setStartX(0);
                path.setStartY(0);
                path.setEndX(20);
                path.setEndY(0);
                path.getStyleClass().add("map-path");
                
                // 设置在网格中的位置和跨越性
                GridPane.setRowIndex(path, row);
                GridPane.setColumnIndex(path, col);
                GridPane.setHalignment(path, javafx.geometry.HPos.RIGHT);
                
                miniMapGrid.getChildren().add(path);
            }
        }
        
        // 添加垂直路径
        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 3; col++) {
                // 只添加中间列的连接
                if (col != 1) {
                    continue;
                }
                
                // 创建从(row,col)到(row+1,col)的连接
                javafx.scene.shape.Line path = new javafx.scene.shape.Line();
                path.setStartX(0);
                path.setStartY(0);
                path.setEndX(0);
                path.setEndY(20);
                path.getStyleClass().add("map-path");
                
                // 设置在网格中的位置和跨越性
                GridPane.setRowIndex(path, row);
                GridPane.setColumnIndex(path, col);
                GridPane.setValignment(path, javafx.geometry.VPos.BOTTOM);
                
                miniMapGrid.getChildren().add(path);
            }
        }
    }
      /**
     * 添加房间之间的连接线
     */
    private void addRoomConnections(int currentRow, int currentCol) {
        // 移除现有连接线
        miniMapGrid.getChildren().removeIf(node -> 
            node instanceof javafx.scene.shape.Line);
        
        // 添加水平连接线
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 2; col++) {
                javafx.scene.shape.Line horizontalLine = new javafx.scene.shape.Line();
                horizontalLine.setStartX(0);
                horizontalLine.setStartY(0);
                horizontalLine.setEndX(30);
                horizontalLine.setEndY(0);
                horizontalLine.getStyleClass().add("map-path");
                
                // 如果是当前房间的连接，使用不同样式
                if ((row == currentRow && col == currentCol) || 
                    (row == currentRow && col == currentCol - 1)) {
                    horizontalLine.getStyleClass().add("current-path");
                    horizontalLine.setStrokeWidth(3);
                }
                
                GridPane.setColumnIndex(horizontalLine, col);
                GridPane.setRowIndex(horizontalLine, row);
                GridPane.setColumnSpan(horizontalLine, 1);
                GridPane.setHalignment(horizontalLine, javafx.geometry.HPos.RIGHT);
                
                miniMapGrid.getChildren().add(horizontalLine);
            }
        }
        
        // 添加垂直连接线
        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 3; col++) {
                javafx.scene.shape.Line verticalLine = new javafx.scene.shape.Line();
                verticalLine.setStartX(0);
                verticalLine.setStartY(0);
                verticalLine.setEndX(0);
                verticalLine.setEndY(30);
                verticalLine.getStyleClass().add("map-path");
                
                // 如果是当前房间的连接，使用不同样式
                if ((row == currentRow && col == currentCol) || 
                    (row == currentRow - 1 && col == currentCol)) {
                    verticalLine.getStyleClass().add("current-path");
                    verticalLine.setStrokeWidth(3);
                }
                
                GridPane.setColumnIndex(verticalLine, col);
                GridPane.setRowIndex(verticalLine, row);
                GridPane.setRowSpan(verticalLine, 1);
                GridPane.setValignment(verticalLine, javafx.geometry.VPos.BOTTOM);
                
                miniMapGrid.getChildren().add(verticalLine);
            }
        }
    }
      /**
     * 在小地图上添加方向箭头指示器
     * 
     * @param row 地图上的行位置
     * @param col 地图上的列位置
     */
    private void addDirectionArrows(int row, int col) {
        // 清除之前的箭头指示器
        for (javafx.scene.Node node : miniMapGrid.getChildren()) {
            if (node instanceof Label && ((Label) node).getText().matches(".*[↑↓←→].*")) {
                ((Label) node).setText("");
            }
        }
        
        // 为相邻单元格添加箭头指示器
        // 北方箭头
        if (row > 0) {
            Label northCell = getMapCellAt(row - 1, col);
            if (northCell != null) {
                String currentText = northCell.getText();
                if (currentText.isEmpty()) {
                    northCell.setText("↑");
                } else if (!currentText.contains("↑")) {
                    northCell.setText(currentText + "\n↑");
                }
                northCell.getStyleClass().add("direction-indicator");
            }
        }
        
        // 南方箭头
        if (row < 4) {  // 假设地图是5x5网格
            Label southCell = getMapCellAt(row + 1, col);
            if (southCell != null) {
                String currentText = southCell.getText();
                if (currentText.isEmpty()) {
                    southCell.setText("↓");
                } else if (!currentText.contains("↓")) {
                    southCell.setText(currentText + "\n↓");
                }
                southCell.getStyleClass().add("direction-indicator");
            }
        }
        
        // 东方箭头
        if (col < 4) {
            Label eastCell = getMapCellAt(row, col + 1);
            if (eastCell != null) {
                String currentText = eastCell.getText();
                if (currentText.isEmpty()) {
                    eastCell.setText("→");
                } else if (!currentText.contains("→")) {
                    eastCell.setText(currentText + "\n→");
                }
                eastCell.getStyleClass().add("direction-indicator");
            }
        }
        
        // 西方箭头
        if (col > 0) {
            Label westCell = getMapCellAt(row, col - 1);
            if (westCell != null) {
                String currentText = westCell.getText();
                if (currentText.isEmpty()) {
                    westCell.setText("←");
                } else if (!currentText.contains("←")) {
                    westCell.setText(currentText + "\n←");
                }
                westCell.getStyleClass().add("direction-indicator");
            }
        }
    }
    
    /**
     * 获取地图网格中指定位置的单元格标签
     */
    private Label getMapCellAt(int row, int col) {
        for (javafx.scene.Node node : miniMapGrid.getChildren()) {
            Integer nodeRow = GridPane.getRowIndex(node);
            Integer nodeCol = GridPane.getColumnIndex(node);
            
            if (nodeRow != null && nodeCol != null && 
                nodeRow == row && nodeCol == col &&
                node instanceof Label) {
                return (Label) node;
            }
        }
        return null;
    }
    
    /**
     * 显示物品详情
     */
    private void showItemDetails(String itemName, boolean isInventoryItem) {
        String location = isInventoryItem ? "背包" : "房间";
        addMessage("查看" + location + "中的物品: " + itemName);
        
        // 设置详情字体样式和颜色
        String nameStyle = "\u001B[1;36m"; // 蓝绿色粗体
        String typeStyle = "\u001B[1;33m"; // 黄色粗体
        String descStyle = "\u001B[0;37m"; // 普通白色
        String valueStyle = "\u001B[1;32m"; // 绿色粗体
        String warningStyle = "\u001B[1;31m"; // 红色粗体
        String resetStyle = "\u001B[0m";    // 重置样式
        
        // 开始构建详情字符串
        String details = nameStyle + "物品名称: " + resetStyle + itemName + "\n";
        String type = "";
        String desc = "";
        String weight = "";
        String value = "";
        String special = "";
        
        // 根据物品名称设置不同的详情
        switch (itemName) {
            case "小精灵球":
                type = "工具";
                desc = "用于捕捉小精灵的特殊球。按下中央按钮可以将小精灵收入其中。";
                weight = "0.5";
                value = "300";
                special = "可以重复使用，捕获率取决于目标小精灵的状态。";
                break;
            case "伤药":
                type = "消耗品";
                desc = "治疗受伤的小精灵，可以恢复20点生命值。";
                weight = "0.2";
                value = "150";
                special = "使用后消失。可以在战斗中使用。";
                break;
            case "魔法饼干":
                type = "消耗品";
                desc = "散发奇特光芒的饼干，食用后会临时提高能力。";
                weight = "0.1";
                value = "500";
                special = warningStyle + "稀有物品。" + resetStyle + "使用后增加经验值并提高下一次行动的成功率。";
                break;
            case "宝箱":
                type = "容器";
                desc = "一个锁着的宝箱，似乎需要钥匙才能打开。表面有精致的雕刻。";
                weight = "10.0";
                value = "1000";
                special = warningStyle + "需要钥匙或开锁工具。" + resetStyle + "可能包含珍贵物品。";
                break;
            case "神秘石头":
                type = "道具";
                desc = "表面有奇怪纹路的石头，摸起来温暖。在特定地点可能会有奇特反应。";
                weight = "2.0";
                value = "750";
                special = "可能与某些谜题有关。";
                break;
            case "古老的书籍":
                type = "知识";
                desc = "一本年代久远的书籍，内页记录了许多古代的秘密和知识。";
                weight = "1.5";
                value = "850";
                special = "阅读后可能获得有用的信息或能力加成。";
                break;
            case "水晶球":
                type = "魔法道具";
                desc = "透明的水晶球，内部偶尔会闪烁奇异的光芒，似乎能预知未来。";
                weight = "3.0";
                value = "1200";
                special = warningStyle + "稀有物品。" + resetStyle + "在特定地点使用可以揭示隐藏的路径或物品。";
                break;
            case "神秘果实":
                type = "食物";
                desc = "森林中生长的奇特果实，散发着甜美的香气。";
                weight = "0.3";
                value = "200";
                special = "食用后恢复少量体力，有小概率提供临时能力加成。";
                break;
            default:
                type = "杂项";
                desc = "这是一个普通物品，可能在冒险中派上用场。";
                weight = "1.0";
                value = "100";
        }
        
        // 构建完整的详情字符串
        details += typeStyle + "物品类型: " + resetStyle + type + "\n";
        details += descStyle + "描述: " + desc + "\n";
        details += "重量: " + weight + "kg\n";
        details += valueStyle + "价值: " + value + " 金币\n";
        
        if (!special.isEmpty()) {
            details += "特殊属性: " + special;
        }
        
        // 添加物品位置信息
        if (isInventoryItem) {
            details += "\n" + descStyle + "状态: 已在背包中";
        } else {
            details += "\n" + descStyle + "状态: 可拾取";
        }
        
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
      /**
     * 显示背包容量增加的视觉效果
     */
    @SuppressWarnings("unused")
    private void showCapacityIncreaseEffect(int oldCapacity) {
        // 创建容量增加的提示标签
        Label capacityIncreaseLabel = new Label("+" + (maxInventoryCapacity - oldCapacity));
        capacityIncreaseLabel.getStyleClass().add("capacity-increase-indicator");
        
        // 定位到背包计数器附近
        StackPane capacityIndicator = new StackPane();
        capacityIndicator.getChildren().add(capacityIncreaseLabel);
        capacityIndicator.setLayoutX(inventoryCountLabel.getLayoutX() + 50);
        capacityIndicator.setLayoutY(inventoryCountLabel.getLayoutY());
        
        // 添加到主容器
        mainContainer.getChildren().add(capacityIndicator);
        
        // 创建动画效果
        FadeTransition fadeIn = new FadeTransition(Duration.millis(200), capacityIncreaseLabel);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);
        
        ScaleTransition scaleUp = new ScaleTransition(Duration.millis(500), capacityIncreaseLabel);
        scaleUp.setFromX(0.5);
        scaleUp.setFromY(0.5);
        scaleUp.setToX(1.5);
        scaleUp.setToY(1.5);
        
        FadeTransition fadeOut = new FadeTransition(Duration.millis(500), capacityIncreaseLabel);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        fadeOut.setDelay(Duration.millis(1000));
        
        // 进行动画序列
        fadeIn.play();
        scaleUp.play();
        fadeOut.play();
        
        // 动画完成后移除指示器
        fadeOut.setOnFinished(e -> mainContainer.getChildren().remove(capacityIndicator));
        
        // 同时，使背包计数器也闪烁一下
        FadeTransition countFade = new FadeTransition(Duration.millis(300), inventoryCountLabel);
        countFade.setFromValue(1.0);
        countFade.setToValue(0.7);
        countFade.setCycleCount(4);
        countFade.setAutoReverse(true);
        countFade.play();
    }
    
    /**
     * 处理拾取物品事件
     */
    private void handleTake() {
        String selectedItem = roomItemsListView.getSelectionModel().getSelectedItem();
        if (selectedItem != null) {
            handleTake(selectedItem);
        } else {
            addMessage("请先选择要拾取的物品。");
        }
    }
    
    /**
     * 处理拾取特定物品
     */
    private void handleTake(String itemName) {
        if (itemName == null || itemName.isEmpty()) {
            addMessage("请先选择要拾取的物品。");
            return;
        }
        
        // 播放拾取动画
        playItemPickupAnimation();
        
        // 模拟移除房间物品并添加到背包
        if (roomItemsListView.getItems().remove(itemName)) {
            inventoryListView.getItems().add(itemName);
            addMessage("你拾取了：" + itemName);
            
            // 更新背包容量指示器
            updateInventoryCounter();
            
            // 更新负重条
            updateWeightBar();
        } else {
            addMessage("无法拾取：" + itemName);
        }
    }
    
    /**
     * 播放物品拾取动画
     */
    private void playItemPickupAnimation() {
        ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(150), roomItemsListView);
        scaleTransition.setFromX(1.0);
        scaleTransition.setFromY(1.0);
        scaleTransition.setToX(1.05);
        scaleTransition.setToY(1.05);
        scaleTransition.setAutoReverse(true);
        scaleTransition.setCycleCount(2);
        scaleTransition.play();
    }
    
    /**
     * 更新背包物品计数器
     */
    private void updateInventoryCounter() {
        int itemCount = inventoryListView.getItems().size();
        inventoryCountLabel.setText(itemCount + "/" + maxInventoryCapacity);
    }
    
    /**
     * 更新负重条
     */
    private void updateWeightBar() {
        int itemCount = inventoryListView.getItems().size();
        double progress = (double) itemCount / maxInventoryCapacity;
        weightProgressBar.setProgress(progress);
    }
    
    // 最大背包容量
    private final int maxInventoryCapacity = 10;
    
    /**
     * 处理丢弃物品事件
     */
    private void handleDrop() {
        String selectedItem = inventoryListView.getSelectionModel().getSelectedItem();
        if (selectedItem != null) {
            // 播放丢弃动画
            playItemDropAnimation();
            
            // 模拟从背包移除物品并添加到房间
            if (inventoryListView.getItems().remove(selectedItem)) {
                roomItemsListView.getItems().add(selectedItem);
                addMessage("你丢弃了：" + selectedItem);
                
                // 更新背包容量指示器
                updateInventoryCounter();
                
                // 更新负重条
                updateWeightBar();
            } else {
                addMessage("无法丢弃：" + selectedItem);
            }
        } else {
            addMessage("请先选择要丢弃的物品。");
        }
    }
    
    /**
     * 播放物品丢弃动画
     */
    private void playItemDropAnimation() {
        ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(150), inventoryListView);
        scaleTransition.setFromX(1.0);
        scaleTransition.setFromY(1.0);
        scaleTransition.setToX(0.95);
        scaleTransition.setToY(0.95);
        scaleTransition.setAutoReverse(true);
        scaleTransition.setCycleCount(2);
        scaleTransition.play();
    }
    
    /**
     * 处理使用物品事件
     */
    private void handleUse() {
        String selectedItem = inventoryListView.getSelectionModel().getSelectedItem();
        if (selectedItem != null) {
            // 播放使用物品动画
            playItemUseAnimation(selectedItem);
            
            // 根据物品类型执行不同效果
            handleItemEffect(selectedItem);
            
            addMessage("你使用了：" + selectedItem);
        } else {
            addMessage("请先选择要使用的物品。");
        }
    }
    
    /**
     * 播放物品使用动画
     */
    private void playItemUseAnimation(String itemName) {
        // 简单的动画效果
        ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(150), inventoryListView);
        scaleTransition.setFromX(1.0);
        scaleTransition.setFromY(1.0);
        scaleTransition.setToX(1.05);
        scaleTransition.setToY(1.05);
        scaleTransition.setAutoReverse(true);
        scaleTransition.setCycleCount(2);
        scaleTransition.play();
    }
    
    /**
     * 根据物品类型处理使用效果
     */
    private void handleItemEffect(String itemName) {
        // 模拟不同物品的使用效果
        if (itemName.toLowerCase().contains("钥匙")) {
            addMessage("你使用钥匙打开了一扇门。");
        } else if (itemName.toLowerCase().contains("药水") || itemName.toLowerCase().contains("potion")) {
            addMessage("你喝下了药水，感觉体力恢复了。");
            // 从背包中移除已使用的药水
            inventoryListView.getItems().remove(itemName);
            updateInventoryCounter();
            updateWeightBar();
        } else if (itemName.toLowerCase().contains("地图") || itemName.toLowerCase().contains("map")) {
            addMessage("你查看了地图，发现了新的区域。");
            // 更新地图可见性
            updateMapVisibility(true);
        } else {
            addMessage("你尝试使用了" + itemName + "，但似乎没有明显效果。");
        }
    }
    
    /**
     * 更新地图可见性
     */
    private void updateMapVisibility(boolean fullyVisible) {
        // 更新小地图的可见性
        if (fullyVisible) {
            // 显示完整地图
            mapContainer.getStyleClass().add("map-fully-visible");
        }
    }
    
    /**
     * 处理命令
     */
    private void handleCommand(String command) {
        if (command == null || command.trim().isEmpty()) {
            addMessage("请输入有效的命令。");
            return;
        }
        
        // 添加命令到消息区域
        addMessage("> " + command);
        
        // 处理不同命令
        String lowerCommand = command.toLowerCase().trim();
        
        if (lowerCommand.equals("help")) {
            showHelpMessage();
        } else if (lowerCommand.equals("quit") || lowerCommand.equals("exit")) {
            handleQuitRequest();
        } else if (lowerCommand.startsWith("go ")) {
            handleMove(lowerCommand.substring(3).trim());
        } else if (lowerCommand.equals("look")) {
            handleLook();
        } else if (lowerCommand.startsWith("take ")) {
            handleTake(lowerCommand.substring(5).trim());
        } else if (lowerCommand.startsWith("drop ")) {
            String itemToDrop = lowerCommand.substring(5).trim();
            handleDropItem(itemToDrop);
        } else if (lowerCommand.startsWith("use ")) {
            String itemToUse = lowerCommand.substring(4).trim();
            handleUseItem(itemToUse);
        } else {
            addMessage("我不明白你的意思。尝试输入'help'获取帮助。");
        }
    }
    
    /**
     * 处理特定物品的丢弃
     */
    private void handleDropItem(String itemName) {
        boolean found = false;
        for (String item : inventoryListView.getItems()) {
            if (item.equalsIgnoreCase(itemName)) {
                inventoryListView.getItems().remove(item);
                roomItemsListView.getItems().add(item);
                addMessage("你丢弃了：" + item);
                
                // 更新背包容量指示器
                updateInventoryCounter();
                
                // 更新负重条
                updateWeightBar();
                
                found = true;
                break;
            }
        }
        
        if (!found) {
            addMessage("你没有携带这个物品：" + itemName);
        }
    }
    
    /**
     * 处理特定物品的使用
     */
    private void handleUseItem(String itemName) {
        boolean found = false;
        for (String item : inventoryListView.getItems()) {
            if (item.equalsIgnoreCase(itemName)) {
                handleItemEffect(item);
                found = true;
                break;
            }
        }
        
        if (!found) {
            addMessage("你没有携带这个物品：" + itemName);
        }
    }
    
    /**
     * 处理发送命令事件
     */
    private void handleSendCommand() {
        String command = commandField.getText().trim();
        if (!command.isEmpty()) {
            handleCommand(command);
            commandField.clear();
            commandField.requestFocus();
        }
    }
    
    /**
     * 显示帮助信息
     */
    private void showHelpMessage() {
        String helpText = """
            === 游戏帮助 ===
            可用命令:
            - go [方向]: 向指定方向移动(north/south/east/west)
            - look: 仔细观察当前房间
            - take [物品]: 拾取指定物品
            - drop [物品]: 丢弃指定物品
            - use [物品]: 使用指定物品
            - help: 显示帮助信息
            - quit: 退出游戏
            
            提示: 你也可以使用界面上的按钮来执行常用操作。
            """;
        addMessage(helpText);
    }
    
    /**
     * 处理退出请求
     */
    private void handleQuitRequest() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("退出游戏");
        alert.setHeaderText("你确定要退出游戏吗?");
        alert.setContentText("所有未保存的进度将会丢失。");
        
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // 退出游戏
                System.exit(0);
            }
        });
    }
      /**
     * 检查指定方向是否可以移动
     */
    @SuppressWarnings("unused")
    private boolean checkMoveDirection(String direction) {
        // 这里应该是游戏世界中的路径检查逻辑
        // 简化版本：所有标准方向都可以移动
        switch (direction.toLowerCase()) {
            case "north":
            case "south":
            case "east":
            case "west":
                return true;
            default:
                return false;
        }
    }
      /**
     * 更新移动后的房间信息
     */
    @SuppressWarnings("unused")
    private void updateRoomAfterMove(String direction) {
        // 根据移动方向更新房间信息
        String roomName;
        String roomDesc;
        
        switch (direction.toLowerCase()) {
            case "north":
                roomName = "神秘的北方大厅";
                roomDesc = "这是一个宽敞的大厅，墙上挂着古老的绘画。空气中有淡淡的花香，地面上似乎有些什么东西。";
                break;
            case "south":
                roomName = "温暖的南方庭院";
                roomDesc = "阳光照射在这个温暖的庭院里。有几个花盆整齐地排列着，庭院的一角有一张石椅。";
                break;
            case "east":
                roomName = "明亮的东方商店";
                roomDesc = "这是一个充满光线的房间，看起来像是一个废弃的商店。柜台和架子上可能还有一些物品。";
                break;
            case "west":
                roomName = "昏暗的西方书房";
                roomDesc = "这个房间光线昏暗，书架排列在墙边，地上散落着一些书籍和卷轴。";
                break;
            default:
                roomName = "中央大厅";
                roomDesc = "这是地下城的中央大厅，四周通往不同的区域。地面上铺着华丽的地毯，墙上的火把照亮了整个空间。";
        }
        
        // 更新房间信息
        updateRoomInfo(roomName, roomDesc);
        
        // 更新小地图
        updatePlayerPositionOnMap(direction);
    }
}
