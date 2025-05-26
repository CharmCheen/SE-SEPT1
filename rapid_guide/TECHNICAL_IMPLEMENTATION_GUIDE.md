# World of Zuul - 技术实现与UML类关系指南

## 🏗️ 核心架构设计

### MVC + 命令模式架构图
```
┌─────────────────────────────────────────────────────────┐
│                    系统总体架构                          │
├─────────────────────────────────────────────────────────┤
│  ┌─────────────┐    ┌─────────────┐    ┌─────────────┐  │
│  │    View     │───▶│ Controller  │───▶│   Model     │  │
│  │  (Display)  │    │ (Commands)  │    │ (Entities)  │  │
│  │             │    │             │    │             │  │
│  │- Console    │    │- Parser     │    │- Player     │  │
│  │- JavaFX     │    │- Commands   │    │- Room       │  │
│  │             │    │- Router     │    │- Item       │  │
│  └─────────────┘    └─────────────┘    └─────────────┘  │
│         ▲                   │                   ▲       │
│         │                   │                   │       │
│         │            ┌─────────────┐           │       │
│         └────────────│   Service   │───────────┘       │
│                      │   Layer     │                   │
│                      │             │                   │
│                      │- GameService│                   │
│                      │- PlayerSvc  │                   │
│                      │- RoomSvc    │                   │
│                      └─────────────┘                   │
└─────────────────────────────────────────────────────────┘
```

---

## 🎯 核心实体关系详解

### Player-Room-Item三元关系

#### 关系图
```
┌─────────────────────────────────────────────────────────┐
│                 Player-Room-Item关系                     │
├─────────────────────────────────────────────────────────┤
│                                                         │
│     Player                Room                Item      │
│  ┌─────────────┐     ┌─────────────┐     ┌─────────────┐│
│  │- name       │     │- description│     │- name       ││
│  │- currentRoom│◆───▶│- exits      │     │- description││
│  │- inventory  │     │- items      │◆───▶│- weight     ││
│  │- maxWeight  │     │- name       │     │- consumable ││
│  │- history    │     │             │     │             ││
│  └─────────────┘     └─────────────┘     └─────────────┘│
│         │                   ▲                   ▲       │
│         │                   │                   │       │
│         │  List<Item>       │                   │       │
│         └──────────────────────────────────────┘       │
│                                                         │
│  关联说明:                                               │
│  • Player ◆→ Room : 强聚合，玩家必须在某个房间            │
│  • Player ◆→ List<Item> : 强聚合，背包管理物品           │
│  • Room ◆→ List<Item> : 强聚合，房间容器存储物品         │
│  • Player → Stack<Room> : 关联，历史移动轨迹            │
└─────────────────────────────────────────────────────────┘
```

#### 实现代码
```java
// Player.java - 玩家类实现
public class Player {
    private String name;
    private Room currentRoom;                    // 强聚合：当前位置
    private List<Item> inventory;                // 强聚合：背包物品
    private Stack<Room> history;                 // 关联：移动历史
    private double maxWeight;
    private double currentWeight;
    
    public Player(String name, Room startRoom) {
        this.name = name;
        this.currentRoom = startRoom;
        this.inventory = new ArrayList<>();
        this.history = new Stack<>();
        this.maxWeight = 10.0;
        this.currentWeight = 0.0;
    }
    
    // 移动到新房间，维护历史栈
    public boolean move(String direction) {
        Room nextRoom = currentRoom.getExit(direction);
        if (nextRoom != null) {
            history.push(currentRoom);           // 记录移动历史
            currentRoom = nextRoom;              // 更新当前位置
            return true;
        }
        return false;
    }
    
    // 添加物品到背包，检查重量限制
    public boolean addItem(Item item) {
        if (currentWeight + item.getWeight() <= maxWeight) {
            inventory.add(item);
            currentWeight += item.getWeight();
            return true;
        }
        return false;  // 重量超限
    }
    
    // 从背包移除物品
    public boolean removeItem(Item item) {
        if (inventory.remove(item)) {
            currentWeight -= item.getWeight();
            return true;
        }
        return false;
    }
    
    // 回到上一个房间
    public boolean goBack() {
        if (!history.isEmpty()) {
            currentRoom = history.pop();
            return true;
        }
        return false;  // 无历史记录
    }
}

// Room.java - 房间类实现  
public class Room {
    private String description;
    private String name;
    private Map<String, Room> exits;             // 关联：到其他房间的出口
    private List<Item> items;                    // 强聚合：房间内物品
    
    public Room(String description) {
        this.description = description;
        this.name = extractNameFromDescription(description);
        this.exits = new HashMap<>();
        this.items = new ArrayList<>();
    }
    
    // 设置出口，建立房间连接关系
    public void setExit(String direction, Room neighbor) {
        exits.put(direction, neighbor);
    }
    
    // 获取指定方向的出口房间
    public Room getExit(String direction) {
        return exits.get(direction);
    }
    
    // 添加物品到房间
    public void addItem(Item item) {
        items.add(item);
    }
    
    // 从房间移除物品
    public boolean removeItem(Item item) {
        return items.remove(item);
    }
    
    // 根据名称查找物品
    public Item getItem(String itemName) {
        return items.stream()
                   .filter(item -> item.getName().equalsIgnoreCase(itemName))
                   .findFirst()
                   .orElse(null);
    }
}

// Item.java - 物品基类
public class Item {
    protected String name;
    protected String description;
    protected double weight;
    protected boolean consumable;
    
    public Item(String name, String description, double weight) {
        this.name = name;
        this.description = description;
        this.weight = weight;
        this.consumable = false;
    }
    
    // 物品使用方法（多态基础）
    public void use(Player player) {
        // 基础实现：什么都不做
    }
    
    // Getters and Setters
    public String getName() { return name; }
    public String getDescription() { return description; }
    public double getWeight() { return weight; }
    public boolean isConsumable() { return consumable; }
}
```

### 继承关系实现

#### TransportRoom 传送房间
```java
// TransportRoom.java - 特殊房间：随机传送
public class TransportRoom extends Room {
    private List<Room> destinations;             // 可传送的目标房间
    private Random random;
    
    public TransportRoom(String description) {
        super(description);
        this.destinations = new ArrayList<>();
        this.random = new Random();
    }
    
    public void addDestination(Room room) {
        if (room != null && !destinations.contains(room)) {
            destinations.add(room);
        }
    }
    
    // 重写移动方法，实现随机传送
    @Override
    public Room getExit(String direction) {
        Room normalExit = super.getExit(direction);
        if (normalExit != null) {
            return normalExit;  // 正常出口
        }
        
        // 如果没有正常出口，尝试随机传送
        if (!destinations.isEmpty()) {
            int index = random.nextInt(destinations.size());
            return destinations.get(index);
        }
        
        return null;
    }
    
    // 获取传送描述
    @Override
    public String getLongDescription() {
        String base = super.getLongDescription();
        if (!destinations.isEmpty()) {
            base += "\nYou feel a strange magical energy here...";
        }
        return base;
    }
}
```

#### MagicCookie 魔法饼干
```java
// MagicCookie.java - 特殊物品：增加负重能力
public class MagicCookie extends Item {
    private double weightBonus;                  // 重量增加量
    private boolean isConsumed;                  // 是否已消耗
    
    public MagicCookie() {
        super("magic-cookie", "A delicious cookie that makes you stronger", 0.1);
        this.weightBonus = 5.0;
        this.isConsumed = false;
        this.consumable = true;
    }
    
    // 重写使用方法，实现能力提升
    @Override
    public void use(Player player) {
        if (!isConsumed) {
            player.increaseMaxWeight(weightBonus);
            isConsumed = true;
            System.out.println("You eat the magic cookie and feel much stronger!");
            System.out.println("Your carrying capacity has increased by " + weightBonus + " kg.");
        } else {
            System.out.println("The magic cookie has already been eaten.");
        }
    }
    
    public boolean isConsumed() {
        return isConsumed;
    }
}
```

---

## 🎮 命令系统架构

### 命令模式实现

#### 核心接口和类
```java
// ICommand.java - 命令接口
public interface ICommand {
    void execute(String parameter);
    String getKeyword();
    String getDescription();
}

// CommandWords.java - 命令词汇管理
public class CommandWords {
    private Map<String, ICommand> commands;
    
    public CommandWords() {
        commands = new HashMap<>();
        initializeCommands();
    }
    
    private void initializeCommands() {
        addCommand(new GoCommand());
        addCommand(new LookCommand());
        addCommand(new HelpCommand());
        addCommand(new QuitCommand());
        addCommand(new TakeCommand());
        addCommand(new DropCommand());
        addCommand(new InventoryCommand());
        addCommand(new BackCommand());
        addCommand(new EatCommand());
    }
    
    public void addCommand(ICommand command) {
        commands.put(command.getKeyword(), command);
    }
    
    public ICommand getCommand(String keyword) {
        return commands.get(keyword);
    }
    
    public boolean isCommand(String keyword) {
        return commands.containsKey(keyword);
    }
    
    public String getAllCommands() {
        return String.join(" ", commands.keySet());
    }
}

// Parser.java - 命令解析器
public class Parser {
    private CommandWords commands;
    private Scanner reader;
    
    public Parser(CommandWords commands) {
        this.commands = commands;
        this.reader = new Scanner(System.in);
    }
    
    public Command getCommand() {
        String inputLine = reader.nextLine().trim();
        String[] words = inputLine.split("\\s+");
        
        String commandWord = words[0];
        String parameter = words.length > 1 ? 
                          String.join(" ", Arrays.copyOfRange(words, 1, words.length)) : 
                          null;
        
        ICommand command = commands.getCommand(commandWord);
        return new Command(command, parameter);
    }
}

// Command.java - 命令封装类
public class Command {
    private ICommand command;
    private String parameter;
    
    public Command(ICommand command, String parameter) {
        this.command = command;
        this.parameter = parameter;
    }
    
    public void execute() {
        if (command != null) {
            command.execute(parameter);
        } else {
            System.out.println("Unknown command. Type 'help' for help.");
        }
    }
    
    public boolean isValid() {
        return command != null;
    }
}
```

#### 具体命令实现示例
```java
// GoCommand.java - 移动命令
public class GoCommand implements ICommand {
    private GameService gameService;
    
    public GoCommand() {
        this.gameService = GameService.getInstance();
    }
    
    @Override
    public void execute(String direction) {
        if (direction == null || direction.isEmpty()) {
            System.out.println("Go where?");
            return;
        }
        
        Player player = gameService.getPlayer();
        if (player.move(direction)) {
            Room currentRoom = player.getCurrentRoom();
            System.out.println(currentRoom.getLongDescription());
            
            // 检查是否是传送房间
            if (currentRoom instanceof TransportRoom) {
                System.out.println("You feel a strange magical energy...");
            }
        } else {
            System.out.println("There is no door to " + direction + ".");
        }
    }
    
    @Override
    public String getKeyword() {
        return "go";
    }
    
    @Override
    public String getDescription() {
        return "move in specified direction";
    }
}

// TakeCommand.java - 拾取命令
public class TakeCommand implements ICommand {
    private GameService gameService;
    
    public TakeCommand() {
        this.gameService = GameService.getInstance();
    }
    
    @Override
    public void execute(String itemName) {
        if (itemName == null || itemName.isEmpty()) {
            System.out.println("Take what?");
            return;
        }
        
        Player player = gameService.getPlayer();
        Room currentRoom = player.getCurrentRoom();
        Item item = currentRoom.getItem(itemName);
        
        if (item == null) {
            System.out.println("There is no " + itemName + " here.");
            return;
        }
        
        if (player.addItem(item)) {
            currentRoom.removeItem(item);
            System.out.println("You take the " + itemName + ".");
        } else {
            System.out.println("You can't carry any more weight!");
        }
    }
    
    @Override
    public String getKeyword() {
        return "take";
    }
    
    @Override
    public String getDescription() {
        return "pick up an item";
    }
}

// EatCommand.java - 使用物品命令
public class EatCommand implements ICommand {
    private GameService gameService;
    
    public EatCommand() {
        this.gameService = GameService.getInstance();
    }
    
    @Override
    public void execute(String itemName) {
        if (itemName == null || itemName.isEmpty()) {
            System.out.println("Eat what?");
            return;
        }
        
        Player player = gameService.getPlayer();
        Item item = player.getInventoryItem(itemName);
        
        if (item == null) {
            System.out.println("You don't have a " + itemName + ".");
            return;
        }
        
        if (item.isConsumable()) {
            item.use(player);  // 多态调用
            if (item instanceof MagicCookie && ((MagicCookie) item).isConsumed()) {
                player.removeItem(item);  // 消耗性物品从背包移除
            }
        } else {
            System.out.println("You can't eat the " + itemName + ".");
        }
    }
    
    @Override
    public String getKeyword() {
        return "eat";
    }
    
    @Override
    public String getDescription() {
        return "eat/use an item";
    }
}
```

---

## 🖥️ 视图层架构

### GameView接口设计
```java
// GameView.java - 视图接口
public interface GameView {
    void initialize();
    void showWelcome();
    void showMessage(String message);
    void showError(String message);
    void updateRoomView(String roomName, String description, 
                       Map<String, String> exits, List<String> items);
    void updatePlayerView(String playerName, List<String> inventory, 
                         double currentWeight, double maxWeight);
    String getCommand();
    void showHelp();
    void showGoodbye();
    void close();
}
```

### ConsoleView实现
```java
// ConsoleView.java - 控制台视图
public class ConsoleView implements GameView {
    private Scanner reader;
    
    public ConsoleView() {
        reader = new Scanner(System.in);
    }
    
    @Override
    public void initialize() {
        // 控制台初始化
        System.out.println("=".repeat(50));
        System.out.println("    WORLD OF ZUUL - Console Version");
        System.out.println("=".repeat(50));
    }
    
    @Override
    public void updateRoomView(String roomName, String description, 
                              Map<String, String> exits, List<String> items) {
        System.out.println("\n" + "=".repeat(30));
        System.out.println("Location: " + roomName);
        System.out.println(description);
        
        if (!exits.isEmpty()) {
            System.out.println("\nExits: " + String.join(", ", exits.keySet()));
        }
        
        if (!items.isEmpty()) {
            System.out.println("Items here: " + String.join(", ", items));
        }
        System.out.println("=".repeat(30));
    }
    
    @Override
    public void updatePlayerView(String playerName, List<String> inventory, 
                                double currentWeight, double maxWeight) {
        System.out.println("\n[" + playerName + "] Inventory (" + 
                          String.format("%.1f", currentWeight) + "/" + 
                          String.format("%.1f", maxWeight) + " kg):");
        if (inventory.isEmpty()) {
            System.out.println("  (empty)");
        } else {
            inventory.forEach(item -> System.out.println("  - " + item));
        }
    }
    
    @Override
    public String getCommand() {
        System.out.print("\n> ");
        return reader.nextLine().trim();
    }
}
```

### JavaFX视图实现框架
```java
// JavaFXView.java - JavaFX图形界面
public class JavaFXView implements GameView {
    private Scene scene;
    private VBox mainLayout;
    private Label roomNameLabel;
    private TextArea roomDescArea;
    private HBox exitsPanel;
    private ListView<String> roomItemsList;
    private ListView<String> inventoryList;
    private TextArea outputArea;
    private TextField commandInput;
    
    @Override
    public void initialize() {
        createComponents();
        setupLayout();
        setupStyles();
        createScene();
    }
    
    private void createComponents() {
        // 房间信息组件
        roomNameLabel = new Label();
        roomDescArea = new TextArea();
        roomDescArea.setEditable(false);
        
        // 出口按钮面板
        exitsPanel = new HBox(10);
        
        // 物品列表
        roomItemsList = new ListView<>();
        inventoryList = new ListView<>();
        
        // 输出和输入
        outputArea = new TextArea();
        outputArea.setEditable(false);
        commandInput = new TextField();
    }
    
    private void setupLayout() {
        mainLayout = new VBox(10);
        
        // 顶部：房间信息
        VBox roomInfo = new VBox(5);
        roomInfo.getChildren().addAll(roomNameLabel, roomDescArea, exitsPanel);
        
        // 中部：物品和背包
        HBox itemsSection = new HBox(10);
        VBox roomItems = new VBox(5);
        roomItems.getChildren().addAll(new Label("Items in Room:"), roomItemsList);
        VBox playerItems = new VBox(5);
        playerItems.getChildren().addAll(new Label("Inventory:"), inventoryList);
        itemsSection.getChildren().addAll(roomItems, playerItems);
        
        // 底部：输出和输入
        VBox gameOutput = new VBox(5);
        gameOutput.getChildren().addAll(new Label("Game Output:"), outputArea, commandInput);
        
        mainLayout.getChildren().addAll(roomInfo, itemsSection, gameOutput);
    }
    
    @Override
    public void updateRoomView(String roomName, String description, 
                              Map<String, String> exits, List<String> items) {
        Platform.runLater(() -> {
            roomNameLabel.setText("Location: " + roomName);
            roomDescArea.setText(description);
            
            // 更新出口按钮
            exitsPanel.getChildren().clear();
            for (String direction : exits.keySet()) {
                Button exitButton = new Button(direction);
                exitButton.setOnAction(e -> executeCommand("go " + direction));
                exitsPanel.getChildren().add(exitButton);
            }
            
            // 更新房间物品列表
            roomItemsList.getItems().clear();
            roomItemsList.getItems().addAll(items);
        });
    }
    
    private void executeCommand(String command) {
        // 通过回调或事件系统执行命令
        showMessage("> " + command);
        // 实际命令执行逻辑
    }
}
```

---

## 🔧 服务层设计

### GameService - 游戏状态管理
```java
// GameService.java - 游戏服务单例
public class GameService {
    private static GameService instance;
    private Player player;
    private Map<String, Room> rooms;
    private CommandWords commands;
    private boolean gameFinished;
    
    private GameService() {
        initialize();
    }
    
    public static GameService getInstance() {
        if (instance == null) {
            instance = new GameService();
        }
        return instance;
    }
    
    private void initialize() {
        createRooms();
        createPlayer();
        commands = new CommandWords();
        gameFinished = false;
    }
    
    private void createRooms() {
        rooms = new HashMap<>();
        
        // 创建普通房间
        Room outside = new Room("outside the main entrance of the university");
        Room theater = new Room("in a lecture theater");
        Room pub = new Room("in the campus pub");
        Room lab = new Room("in a computing lab");
        Room office = new Room("in the computing admin office");
        
        // 创建特殊房间
        TransportRoom transportRoom = new TransportRoom("in a mysterious transport chamber");
        transportRoom.addDestination(outside);
        transportRoom.addDestination(pub);
        transportRoom.addDestination(lab);
        
        // 设置房间连接
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);
        
        theater.setExit("west", outside);
        
        pub.setExit("east", outside);
        pub.setExit("north", transportRoom);
        
        lab.setExit("north", outside);
        lab.setExit("east", office);
        
        office.setExit("west", lab);
        
        // 添加物品到房间
        lab.addItem(new Item("computer", "A high-end gaming computer", 15.0));
        pub.addItem(new Item("beer", "A cold beer", 0.5));
        pub.addItem(new MagicCookie());
        
        // 保存房间引用
        rooms.put("outside", outside);
        rooms.put("theater", theater);
        rooms.put("pub", pub);
        rooms.put("lab", lab);
        rooms.put("office", office);
        rooms.put("transport", transportRoom);
    }
    
    private void createPlayer() {
        player = new Player("Adventurer", rooms.get("outside"));
    }
    
    public void processCommand(String inputLine) {
        Parser parser = new Parser(commands);
        // 解析和执行命令的逻辑
    }
}
```

---

## 📈 开发优先级和依赖关系

### 依赖关系图
```
开发顺序和依赖关系:

第1-2天: 基础实体类
┌─────────────┐
│   Item      │ (无依赖)
└─────────────┘
       ↓
┌─────────────┐
│   Room      │ (依赖 Item)
└─────────────┘
       ↓
┌─────────────┐
│   Player    │ (依赖 Room, Item)
└─────────────┘

第3-4天: 命令系统
┌─────────────┐    ┌─────────────┐
│ ICommand    │    │CommandWords │
└─────────────┘    └─────────────┘
       ↓                   ↓
┌─────────────┐    ┌─────────────┐
│ Basic Cmds  │    │   Parser    │
└─────────────┘    └─────────────┘

第5-6天: 物品交互
┌─────────────┐
│Take/Drop    │ (依赖 Player, Room, Item)
│Inventory    │
└─────────────┘

第7天: 高级功能
┌─────────────┐    ┌─────────────┐
│TransportRoom│    │MagicCookie  │
└─────────────┘    └─────────────┘
       ↓                   ↓
┌─────────────┐    ┌─────────────┐
│BackCommand  │    │EatCommand   │
└─────────────┘    └─────────────┘

第8-10天: JavaFX界面
┌─────────────┐
│ GameView    │ (接口)
└─────────────┘
       ↓
┌─────────────┐
│ JavaFXView  │ (依赖完整业务逻辑)
└─────────────┘
```

### 关键技术要点

**1. 多态的应用**
- `Item.use()` 方法在 `MagicCookie` 中重写
- `Room.getExit()` 方法在 `TransportRoom` 中重写
- `ICommand.execute()` 在各命令类中实现

**2. 集合框架的使用**
- `Map<String, Room>` 存储房间出口
- `List<Item>` 管理物品集合
- `Stack<Room>` 实现移动历史

**3. 设计模式应用**
- **命令模式**: 统一命令处理接口
- **单例模式**: GameService 游戏状态管理
- **策略模式**: 不同视图实现相同接口

这个架构设计确保了代码的可扩展性、可维护性，同时支持快速迭代开发的需求。
