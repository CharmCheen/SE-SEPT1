# World of Zuul 技术实现指南

## 📋 技术架构概览

### 核心技术栈
- **Java 8**: 基础开发语言
- **Maven**: 项目构建和依赖管理
- **JUnit 5**: 单元测试框架
- **JavaFX**: 图形用户界面
- **设计模式**: MVC, Command, Factory, Singleton

### 项目结构
```
src/main/java/cn/edu/whut/sept/zuul/
├── model/
│   ├── entity/          # 实体类 (已完成)
│   │   ├── Player.java
│   │   ├── Room.java
│   │   └── Item.java
│   └── service/         # 服务层 (已完成)
│       ├── GameService.java
│       ├── PlayerService.java
│       └── RoomService.java
├── view/               # 视图层
│   ├── GameView.java   # 视图接口 (已完成)
│   ├── ConsoleView.java # 控制台视图 (已完成)
│   └── JavaFXView.java # JavaFX视图 (待实现)
├── controller/         # 控制层
│   ├── CommandController.java (已完成)
│   ├── Parser.java     # 命令解析器 (已完成)
│   ├── CommandFactory.java # 命令工厂 (已完成)
│   └── commands/       # 命令实现
│       ├── ICommand.java # 命令接口 (已完成)
│       ├── AbstractCommand.java (已完成)
│       ├── GoCommand.java (已完成)
│       ├── TakeCommand.java (已完成)
│       ├── InventoryCommand.java (已完成)
│       ├── HelpCommand.java (需完善)
│       ├── QuitCommand.java (需完善)
│       ├── LookCommand.java (需完善)
│       ├── BackCommand.java (待实现)
│       ├── DropCommand.java (待实现)
│       └── EatCommand.java (待实现)
└── Main.java          # 主入口 (已完成)
```

## 🔧 第1-2天：基础命令系统完善

### HelpCommand 实现

**目标**: 显示所有可用命令和详细说明

```java
package cn.edu.whut.sept.zuul.controller.commands;

import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.view.GameView;

/**
 * 帮助命令，显示所有可用命令和使用说明
 */
public class HelpCommand extends AbstractCommand {
    
    @Override
    public boolean execute(GameService gameService, GameView view) {
        if (hasSecondWord()) {
            // 如果有第二个词，显示特定命令的帮助
            showSpecificHelp(getSecondWord(), view);
        } else {
            // 显示所有命令的概览
            showGeneralHelp(view);
        }
        return false;
    }
    
    /**
     * 显示通用帮助信息
     */
    private void showGeneralHelp(GameView view) {
        view.showMessage("=== World of Zuul - Help ===");
        view.showMessage("You are lost in a mysterious world. Find your way around!");
        view.showMessage("");
        view.showMessage("Available commands:");
        view.showMessage("  go <direction>     - Move to another room (e.g., 'go north')");
        view.showMessage("  look              - Look around the current room");
        view.showMessage("  take <item>       - Pick up an item (e.g., 'take key')");
        view.showMessage("  drop <item>       - Drop an item from your inventory");
        view.showMessage("  inventory         - Show items in your inventory");
        view.showMessage("  back              - Go back to the previous room");
        view.showMessage("  eat <item>        - Consume an item (if edible)");
        view.showMessage("  help [command]    - Show this help or help for specific command");
        view.showMessage("  quit              - Exit the game");
        view.showMessage("");
        view.showMessage("Type 'help <command>' for detailed information about a command.");
        view.showMessage("Example: 'help go' will show details about the go command.");
    }
    
    /**
     * 显示特定命令的详细帮助
     */
    private void showSpecificHelp(String command, GameView view) {
        switch (command.toLowerCase()) {
            case "go":
                view.showMessage("GO command - Move between rooms");
                view.showMessage("Usage: go <direction>");
                view.showMessage("Directions: north, south, east, west, up, down");
                view.showMessage("Example: 'go north' moves you to the north room");
                break;
            case "look":
                view.showMessage("LOOK command - Examine your surroundings");
                view.showMessage("Usage: look");
                view.showMessage("Shows current room description, exits, and items");
                break;
            case "take":
                view.showMessage("TAKE command - Pick up items");
                view.showMessage("Usage: take <item>");
                view.showMessage("Adds item to inventory if weight limit allows");
                view.showMessage("Example: 'take sword' picks up the sword");
                break;
            case "drop":
                view.showMessage("DROP command - Drop items from inventory");
                view.showMessage("Usage: drop <item>");
                view.showMessage("Removes item from inventory and places in current room");
                break;
            case "inventory":
                view.showMessage("INVENTORY command - Show your items");
                view.showMessage("Usage: inventory");
                view.showMessage("Displays all items you're carrying and total weight");
                break;
            case "back":
                view.showMessage("BACK command - Return to previous room");
                view.showMessage("Usage: back");
                view.showMessage("Returns you to the last room you visited");
                break;
            case "eat":
                view.showMessage("EAT command - Consume items");
                view.showMessage("Usage: eat <item>");
                view.showMessage("Some items have special effects when consumed");
                break;
            default:
                view.showMessage("Unknown command: " + command);
                view.showMessage("Type 'help' to see all available commands.");
        }
    }
}
```

### QuitCommand 实现

**目标**: 提供安全的游戏退出功能

```java
package cn.edu.whut.sept.zuul.controller.commands;

import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.view.GameView;

/**
 * 退出命令，安全退出游戏
 */
public class QuitCommand extends AbstractCommand {
    
    @Override
    public boolean execute(GameService gameService, GameView view) {
        if (hasSecondWord()) {
            view.showMessage("Quit what? Just type 'quit' to exit the game.");
            return false;
        }
        
        view.showMessage("Thank you for playing World of Zuul!");
        view.showMessage("Your adventure ends here...");
        view.showGoodbye();
        
        // 返回true表示游戏应该结束
        return true;
    }
}
```

### LookCommand 完善

**目标**: 显示当前房间的详细信息

```java
package cn.edu.whut.sept.zuul.controller.commands;

import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.view.GameView;

/**
 * 查看命令，显示当前房间的详细信息
 */
public class LookCommand extends AbstractCommand {
    
    @Override
    public boolean execute(GameService gameService, GameView view) {
        if (hasSecondWord()) {
            // 如果有第二个词，可以查看特定物品
            lookAtItem(getSecondWord(), gameService, view);
        } else {
            // 查看整个房间
            lookAroundRoom(gameService, view);
        }
        return false;
    }
    
    /**
     * 查看房间的详细信息
     */
    private void lookAroundRoom(GameService gameService, GameView view) {
        // 显示房间的详细描述
        String roomDescription = gameService.getCurrentRoomDescription();
        view.showMessage(roomDescription);
        
        // 显示房间中的物品
        java.util.List<String> items = gameService.getCurrentRoomItems();
        if (!items.isEmpty()) {
            view.showMessage("\nItems in this room:");
            for (String item : items) {
                view.showMessage("  - " + item);
            }
        } else {
            view.showMessage("\nThis room appears to be empty.");
        }
        
        // 显示可用的出口
        java.util.Map<String, String> exits = gameService.getCurrentRoomExits();
        if (!exits.isEmpty()) {
            view.showMessage("\nExits:");
            for (String direction : exits.keySet()) {
                view.showMessage("  " + direction + " -> " + exits.get(direction));
            }
        }
    }
    
    /**
     * 查看特定物品的详细信息
     */
    private void lookAtItem(String itemName, GameService gameService, GameView view) {
        // 首先检查房间中是否有这个物品
        java.util.List<String> roomItems = gameService.getCurrentRoomItems();
        java.util.List<String> playerItems = gameService.getPlayerItems();
        
        boolean foundInRoom = roomItems.stream()
            .anyMatch(item -> item.toLowerCase().contains(itemName.toLowerCase()));
        boolean foundInInventory = playerItems.stream()
            .anyMatch(item -> item.toLowerCase().contains(itemName.toLowerCase()));
        
        if (foundInRoom || foundInInventory) {
            String itemDescription = gameService.getItemDescription(itemName);
            if (itemDescription != null) {
                view.showMessage("Looking at " + itemName + ":");
                view.showMessage(itemDescription);
            } else {
                view.showMessage("You see nothing special about the " + itemName + ".");
            }
        } else {
            view.showMessage("You don't see any '" + itemName + "' here.");
        }
    }
}
```

### 统一错误处理机制

**目标**: 在AbstractCommand中添加输入验证模板方法

```java
package cn.edu.whut.sept.zuul.controller.commands;

import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.view.GameView;

/**
 * 抽象命令类，提供ICommand接口的基本实现和通用功能
 */
public abstract class AbstractCommand implements ICommand {
    private String secondWord;
    
    public AbstractCommand() {
        secondWord = null;
    }
    
    @Override
    public final boolean execute(GameService gameService, GameView view) {
        try {
            // 执行前置验证
            if (!preExecuteValidation(gameService, view)) {
                return false;
            }
            
            // 执行具体命令逻辑
            return executeCommand(gameService, view);
            
        } catch (Exception e) {
            // 统一异常处理
            handleExecutionError(e, view);
            return false;
        }
    }
    
    /**
     * 子类需要实现的具体命令执行逻辑
     */
    protected abstract boolean executeCommand(GameService gameService, GameView view);
    
    /**
     * 执行前的验证，子类可以覆盖
     */
    protected boolean preExecuteValidation(GameService gameService, GameView view) {
        // 默认无特殊验证
        return true;
    }
    
    /**
     * 统一的错误处理
     */
    protected void handleExecutionError(Exception e, GameView view) {
        view.showError("Command execution failed: " + e.getMessage());
        // 可以添加日志记录
        System.err.println("Command error: " + e.getMessage());
        e.printStackTrace();
    }
    
    @Override
    public String getSecondWord() {
        return secondWord;
    }
    
    @Override
    public boolean hasSecondWord() {
        return secondWord != null && !secondWord.trim().isEmpty();
    }
    
    @Override
    public void setSecondWord(String secondWord) {
        this.secondWord = secondWord;
    }
    
    /**
     * 验证是否需要第二个参数
     */
    protected boolean requiresSecondWord(GameView view, String message) {
        if (!hasSecondWord()) {
            view.showMessage(message);
            return false;
        }
        return true;
    }
    
    /**
     * 验证不应该有第二个参数
     */
    protected boolean forbidsSecondWord(GameView view, String message) {
        if (hasSecondWord()) {
            view.showMessage(message);
            return false;
        }
        return true;
    }
}
```

## 🔧 第3天：历史导航系统

### Player类历史栈扩展

**目标**: 在Player类中添加房间历史管理

```java
// 在Player.java中添加以下代码

private Stack<Room> roomHistory = new Stack<>();
private static final int MAX_HISTORY_SIZE = 10;

/**
 * 添加房间到历史记录
 */
public void pushRoomHistory(Room room) {
    if (room == null) return;
    
    // 如果历史栈满了，移除最旧的记录
    if (roomHistory.size() >= MAX_HISTORY_SIZE) {
        roomHistory.remove(0);
    }
    
    // 避免重复记录相同房间
    if (roomHistory.isEmpty() || !roomHistory.peek().equals(room)) {
        roomHistory.push(room);
    }
}

/**
 * 从历史记录中获取上一个房间
 */
public Room popRoomHistory() {
    if (roomHistory.isEmpty()) {
        return null;
    }
    return roomHistory.pop();
}

/**
 * 查看历史记录中的上一个房间（不移除）
 */
public Room peekPreviousRoom() {
    if (roomHistory.isEmpty()) {
        return null;
    }
    return roomHistory.peek();
}

/**
 * 获取历史记录大小
 */
public int getHistorySize() {
    return roomHistory.size();
}

/**
 * 清空历史记录
 */
public void clearHistory() {
    roomHistory.clear();
}

/**
 * 获取历史路径描述
 */
public String getHistoryPath() {
    if (roomHistory.isEmpty()) {
        return "No travel history.";
    }
    
    StringBuilder path = new StringBuilder("Travel history: ");
    for (int i = 0; i < roomHistory.size(); i++) {
        if (i > 0) path.append(" -> ");
        path.append(roomHistory.get(i).getName());
    }
    return path.toString();
}
```

### BackCommand 实现

**目标**: 实现返回上一个房间的功能

```java
package cn.edu.whut.sept.zuul.controller.commands;

import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.view.GameView;

/**
 * 返回命令，返回到上一个访问的房间
 */
public class BackCommand extends AbstractCommand {
    
    @Override
    protected boolean executeCommand(GameService gameService, GameView view) {
        // 检查是否有历史记录
        if (gameService.getPlayerHistorySize() == 0) {
            view.showMessage("You have nowhere to go back to!");
            return false;
        }
        
        // 获取当前房间，准备添加到历史记录
        String currentRoomName = gameService.getCurrentRoomName();
        
        // 尝试返回上一个房间
        boolean success = gameService.goBack();
        
        if (success) {
            view.showMessage("You go back to the previous room.");
            view.showMessage(gameService.getCurrentRoomDescription());
            
            // 显示历史路径（可选）
            String historyPath = gameService.getPlayerHistoryPath();
            if (!historyPath.equals("No travel history.")) {
                view.showMessage("(" + historyPath + ")");
            }
        } else {
            view.showMessage("Unable to go back. The path seems to be blocked.");
        }
        
        return false;
    }
    
    @Override
    protected boolean preExecuteValidation(GameService gameService, GameView view) {
        return forbidsSecondWord(view, "Back command doesn't take any parameters. Just type 'back'.");
    }
}
```

### GameService 历史导航方法

**目标**: 在GameService中添加历史导航支持

```java
// 在GameServiceImpl.java中添加以下方法

/**
 * 返回上一个房间
 */
public boolean goBack() {
    Room previousRoom = player.popRoomHistory();
    if (previousRoom == null) {
        return false;
    }
    
    // 当前房间不需要加入历史，因为我们是在"撤销"移动
    Room currentRoom = player.getCurrentRoom();
    player.setCurrentRoom(previousRoom);
    
    return true;
}

/**
 * 移动到指定方向的房间（增强版，支持历史记录）
 */
@Override
public boolean goRoom(String direction) {
    Room currentRoom = player.getCurrentRoom();
    Room nextRoom = currentRoom.getExit(direction);
    
    if (nextRoom == null) {
        return false;
    }
    
    // 将当前房间添加到历史记录
    player.pushRoomHistory(currentRoom);
    
    // 移动到新房间
    player.setCurrentRoom(nextRoom);
    
    return true;
}

/**
 * 获取玩家历史记录大小
 */
public int getPlayerHistorySize() {
    return player.getHistorySize();
}

/**
 * 获取玩家历史路径描述
 */
public String getPlayerHistoryPath() {
    return player.getHistoryPath();
}

/**
 * 清空玩家历史记录
 */
public void clearPlayerHistory() {
    player.clearHistory();
}
```

## 🔧 第4-5天：物品交互系统

### DropCommand 实现

**目标**: 实现从背包丢弃物品到房间的功能

```java
package cn.edu.whut.sept.zuul.controller.commands;

import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.view.GameView;

/**
 * 丢弃命令，从背包中丢弃物品到当前房间
 */
public class DropCommand extends AbstractCommand {
    
    @Override
    protected boolean executeCommand(GameService gameService, GameView view) {
        String itemName = getSecondWord();
        String result = gameService.dropItem(itemName);
        view.showMessage(result);
        return false;
    }
    
    @Override
    protected boolean preExecuteValidation(GameService gameService, GameView view) {
        return requiresSecondWord(view, "Drop what? Please specify an item to drop.");
    }
}
```

### GameService 物品管理方法完善

**目标**: 在GameService中完善物品交互方法

```java
// 在GameServiceImpl.java中添加以下方法

/**
 * 丢弃物品到当前房间
 */
public String dropItem(String itemName) {
    if (itemName == null || itemName.trim().isEmpty()) {
        return "Please specify an item to drop.";
    }
    
    // 检查玩家是否有这个物品
    Item item = player.getItem(itemName);
    if (item == null) {
        return "You don't have a '" + itemName + "' to drop.";
    }
    
    // 检查房间是否可以容纳更多物品
    Room currentRoom = player.getCurrentRoom();
    if (currentRoom.getItemCount() >= Room.MAX_ITEMS_PER_ROOM) {
        return "This room is too cluttered to drop more items.";
    }
    
    // 执行丢弃操作
    player.removeItem(itemName);
    currentRoom.addItem(item);
    
    return "You dropped: " + item.getDescription();
}

/**
 * 获取物品的详细描述
 */
public String getItemDescription(String itemName) {
    // 首先检查当前房间
    Room currentRoom = player.getCurrentRoom();
    Item item = currentRoom.getItem(itemName);
    
    if (item == null) {
        // 检查玩家背包
        item = player.getItem(itemName);
    }
    
    if (item != null) {
        return item.getDetailedDescription();
    }
    
    return null;
}

/**
 * 获取玩家当前负重信息
 */
public String getPlayerWeightInfo() {
    return String.format("Weight: %d/%d kg", 
                        player.getCurrentWeight(), 
                        player.getMaxWeight());
}

/**
 * 检查玩家是否可以携带指定物品
 */
public boolean canPlayerCarry(String itemName) {
    Room currentRoom = player.getCurrentRoom();
    Item item = currentRoom.getItem(itemName);
    
    return item != null && player.canCarry(item);
}
```

### Room类扩展 - 物品容量限制

**目标**: 在Room类中添加物品容量管理

```java
// 在Room.java中添加以下代码

public static final int MAX_ITEMS_PER_ROOM = 20; // 每个房间最多容纳物品数量

/**
 * 获取房间中物品数量
 */
public int getItemCount() {
    return items.size();
}

/**
 * 检查房间是否还能容纳更多物品
 */
public boolean canAddItem() {
    return items.size() < MAX_ITEMS_PER_ROOM;
}

/**
 * 安全地添加物品到房间
 */
public boolean addItemSafely(Item item) {
    if (item == null) {
        return false;
    }
    
    if (!canAddItem()) {
        return false;
    }
    
    addItem(item);
    return true;
}

/**
 * 获取房间物品的总重量
 */
public int getTotalItemWeight() {
    return items.values().stream()
                .mapToInt(Item::getWeight)
                .sum();
}
```

### Item类扩展 - 详细描述

**目标**: 在Item类中添加更丰富的描述信息

```java
// 在Item.java中添加以下方法

private String detailedDescription; // 添加详细描述字段

/**
 * 获取物品的详细描述
 */
public String getDetailedDescription() {
    if (detailedDescription != null && !detailedDescription.isEmpty()) {
        return detailedDescription;
    }
    
    // 生成默认的详细描述
    StringBuilder desc = new StringBuilder();
    desc.append(description);
    desc.append(" (Weight: ").append(weight).append("kg)");
    
    // 添加特殊属性描述
    if (weight > 20) {
        desc.append(" This item looks quite heavy.");
    } else if (weight < 1) {
        desc.append(" This item is very light.");
    }
    
    return desc.toString();
}

/**
 * 设置详细描述
 */
public void setDetailedDescription(String detailedDescription) {
    this.detailedDescription = detailedDescription;
}

/**
 * 检查物品是否是特殊物品
 */
public boolean isSpecialItem() {
    return name.toLowerCase().contains("magic") || 
           name.toLowerCase().contains("cookie") ||
           name.toLowerCase().contains("potion");
}
```

## 🔧 第6天：特殊物品功能

### EatCommand 实现

**目标**: 实现消费特殊物品的功能

```java
package cn.edu.whut.sept.zuul.controller.commands;

import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.view.GameView;

/**
 * 消费命令，用于食用或使用特殊物品
 */
public class EatCommand extends AbstractCommand {
    
    @Override
    protected boolean executeCommand(GameService gameService, GameView view) {
        String itemName = getSecondWord();
        String result = gameService.consumeItem(itemName);
        view.showMessage(result);
        return false;
    }
    
    @Override
    protected boolean preExecuteValidation(GameService gameService, GameView view) {
        return requiresSecondWord(view, "Eat what? Please specify an item to consume.");
    }
}
```

### GameService 特殊物品处理

**目标**: 在GameService中实现特殊物品的消费逻辑

```java
// 在GameServiceImpl.java中添加以下方法

/**
 * 消费物品（如食用魔法饼干）
 */
public String consumeItem(String itemName) {
    if (itemName == null || itemName.trim().isEmpty()) {
        return "Please specify an item to consume.";
    }
    
    // 检查玩家是否有这个物品
    Item item = player.getItem(itemName);
    if (item == null) {
        return "You don't have a '" + itemName + "' to consume.";
    }
    
    // 根据物品类型执行不同的消费逻辑
    return processItemConsumption(item, itemName);
}

/**
 * 处理物品消费的具体逻辑
 */
private String processItemConsumption(Item item, String itemName) {
    String itemNameLower = itemName.toLowerCase();
    
    if (itemNameLower.contains("cookie") && itemNameLower.contains("magic")) {
        return consumeMagicCookie(item, itemName);
    } else if (itemNameLower.contains("potion")) {
        return consumePotion(item, itemName);
    } else if (itemNameLower.contains("food") || itemNameLower.contains("bread")) {
        return consumeFood(item, itemName);
    } else {
        return "You can't eat that! The " + itemName + " is not edible.";
    }
}

/**
 * 消费魔法饼干
 */
private String consumeMagicCookie(Item item, String itemName) {
    // 移除物品
    player.removeItem(itemName);
    
    // 增加负重能力
    int oldMaxWeight = player.getMaxWeight();
    player.increaseMaxWeight(10);
    int newMaxWeight = player.getMaxWeight();
    
    StringBuilder result = new StringBuilder();
    result.append("You ate the magic cookie! ");
    result.append("You feel stronger and can carry more items.\n");
    result.append("Max carrying capacity increased from ")
          .append(oldMaxWeight).append("kg to ")
          .append(newMaxWeight).append("kg.");
    
    return result.toString();
}

/**
 * 消费药水
 */
private String consumePotion(Item item, String itemName) {
    player.removeItem(itemName);
    
    if (itemName.toLowerCase().contains("health")) {
        return "You drank the health potion. You feel refreshed and energized!";
    } else if (itemName.toLowerCase().contains("strength")) {
        player.increaseMaxWeight(5);
        return "You drank the strength potion. Your carrying capacity increased slightly!";
    } else {
        return "You drank the mysterious potion. Nothing seems to happen...";
    }
}

/**
 * 消费普通食物
 */
private String consumeFood(Item item, String itemName) {
    player.removeItem(itemName);
    return "You ate the " + itemName + ". It was quite tasty!";
}
```

### Player类增强 - 属性动态更新

**目标**: 在Player类中添加属性动态更新功能

```java
// 在Player.java中添加以下方法

/**
 * 增加最大负重能力
 */
public void increaseMaxWeight(int amount) {
    if (amount > 0) {
        this.maxWeight += amount;
    }
}

/**
 * 减少最大负重能力（如果需要）
 */
public void decreaseMaxWeight(int amount) {
    if (amount > 0 && this.maxWeight - amount >= this.currentWeight) {
        this.maxWeight -= amount;
    }
}

/**
 * 获取负重使用率（百分比）
 */
public double getWeightUsagePercentage() {
    return maxWeight > 0 ? (double) currentWeight / maxWeight * 100 : 0;
}

/**
 * 检查负重是否接近上限
 */
public boolean isNearWeightLimit() {
    return getWeightUsagePercentage() > 80;
}

/**
 * 获取负重状态描述
 */
public String getWeightStatus() {
    double usage = getWeightUsagePercentage();
    if (usage > 95) {
        return "extremely encumbered";
    } else if (usage > 80) {
        return "heavily loaded";
    } else if (usage > 60) {
        return "moderately loaded";
    } else if (usage > 30) {
        return "lightly loaded";
    } else {
        return "unencumbered";
    }
}
```

## 🔧 第7天：游戏世界初始化

### GameWorld 初始化类

**目标**: 创建完整的游戏世界配置

```java
package cn.edu.whut.sept.zuul.model.world;

import cn.edu.whut.sept.zuul.model.entity.Room;
import cn.edu.whut.sept.zuul.model.entity.Item;
import cn.edu.whut.sept.zuul.model.entity.Player;

/**
 * 游戏世界初始化器
 */
public class GameWorldInitializer {
    
    /**
     * 创建并初始化游戏世界
     */
    public static Player createGameWorld() {
        // 创建房间
        Room[] rooms = createRooms();
        
        // 建立房间连接
        establishRoomConnections(rooms);
        
        // 在房间中放置物品
        distributeItems(rooms);
        
        // 创建玩家并设置初始位置
        Player player = new Player("Adventurer");
        player.setCurrentRoom(rooms[0]); // 从第一个房间开始
        
        return player;
    }
    
    /**
     * 创建所有房间
     */
    private static Room[] createRooms() {
        Room[] rooms = new Room[8];
        
        rooms[0] = new Room("Entrance Hall", 
            "You are in a grand entrance hall with marble floors and high ceilings. " +
            "Ancient paintings line the walls, and a chandelier hangs overhead.");
        
        rooms[1] = new Room("Library", 
            "You are in a vast library filled with countless books. " +
            "Dust motes dance in the sunlight streaming through tall windows. " +
            "The air smells of old paper and leather bindings.");
        
        rooms[2] = new Room("Kitchen", 
            "You are in a medieval kitchen with a large stone hearth. " +
            "Copper pots hang from hooks, and dried herbs dangle from the rafters. " +
            "A faint aroma of bread still lingers in the air.");
        
        rooms[3] = new Room("Garden", 
            "You are in a beautiful garden with colorful flowers and fruit trees. " +
            "A stone path winds between rose bushes, and a fountain bubbles merrily " +
            "in the center.");
        
        rooms[4] = new Room("Tower Room", 
            "You are in a high tower room with windows on all sides. " +
            "The view is spectacular, showing the entire surrounding countryside. " +
            "A telescope points toward the stars.");
        
        rooms[5] = new Room("Dungeon", 
            "You are in a dark, damp dungeon. Water drips from the stone ceiling, " +
            "and the air is thick with moisture. Chains hang from the walls, " +
            "and you hear the scurrying of unseen creatures.");
        
        rooms[6] = new Room("Treasure Chamber", 
            "You are in a glittering treasure chamber. Gold coins and precious " +
            "gems are scattered across the floor. Ancient artifacts rest on " +
            "stone pedestals, and the walls shimmer with embedded jewels.");
        
        rooms[7] = new Room("Secret Study", 
            "You are in a hidden study filled with alchemical equipment. " +
            "Strange symbols cover the walls, and bubbling potions sit on " +
            "various tables. The air tingles with magical energy.");
        
        return rooms;
    }
    
    /**
     * 建立房间之间的连接
     */
    private static void establishRoomConnections(Room[] rooms) {
        // Entrance Hall connections
        rooms[0].setExit("north", rooms[1]);  // to Library
        rooms[0].setExit("east", rooms[2]);   // to Kitchen
        rooms[0].setExit("west", rooms[3]);   // to Garden
        rooms[0].setExit("down", rooms[5]);   // to Dungeon
        
        // Library connections
        rooms[1].setExit("south", rooms[0]);  // back to Entrance
        rooms[1].setExit("up", rooms[4]);     // to Tower Room
        rooms[1].setExit("east", rooms[7]);   // to Secret Study
        
        // Kitchen connections
        rooms[2].setExit("west", rooms[0]);   // back to Entrance
        rooms[2].setExit("north", rooms[7]);  // to Secret Study
        
        // Garden connections
        rooms[3].setExit("east", rooms[0]);   // back to Entrance
        rooms[3].setExit("north", rooms[6]);  // to Treasure Chamber
        
        // Tower Room connections
        rooms[4].setExit("down", rooms[1]);   // back to Library
        
        // Dungeon connections
        rooms[5].setExit("up", rooms[0]);     // back to Entrance
        rooms[5].setExit("north", rooms[6]);  // to Treasure Chamber
        
        // Treasure Chamber connections
        rooms[6].setExit("south", rooms[3]);  // to Garden
        rooms[6].setExit("south", rooms[5]);  // to Dungeon
        
        // Secret Study connections
        rooms[7].setExit("west", rooms[1]);   // to Library
        rooms[7].setExit("south", rooms[2]);  // to Kitchen
    }
    
    /**
     * 在房间中分布物品
     */
    private static void distributeItems(Room[] rooms) {
        // Entrance Hall items
        rooms[0].addItem(new Item("torch", "A burning torch that provides light", 2));
        rooms[0].addItem(new Item("map", "A detailed map of the castle", 1));
        
        // Library items
        rooms[1].addItem(new Item("book", "An ancient tome of forgotten knowledge", 3));
        rooms[1].addItem(new Item("quill", "A pristine writing quill", 1));
        rooms[1].addItem(new Item("scroll", "A mysterious scroll with strange symbols", 1));
        
        // Kitchen items
        rooms[2].addItem(new Item("bread", "A fresh loaf of bread", 2));
        rooms[2].addItem(new Item("knife", "A sharp kitchen knife", 1));
        rooms[2].addItem(createMagicCookie());
        
        // Garden items
        rooms[3].addItem(new Item("flower", "A beautiful red rose", 1));
        rooms[3].addItem(new Item("shovel", "A sturdy gardening shovel", 4));
        rooms[3].addItem(new Item("apple", "A ripe, red apple", 1));
        
        // Tower Room items
        rooms[4].addItem(new Item("telescope", "A powerful telescope for stargazing", 15));
        rooms[4].addItem(new Item("compass", "A golden compass that always points north", 2));
        
        // Dungeon items
        rooms[5].addItem(new Item("chain", "Heavy iron chains", 8));
        rooms[5].addItem(new Item("key", "An old, rusty key", 1));
        
        // Treasure Chamber items
        rooms[6].addItem(new Item("gold", "A pile of gold coins", 5));
        rooms[6].addItem(new Item("crown", "A jeweled crown fit for a king", 3));
        rooms[6].addItem(new Item("diamond", "A sparkling diamond", 1));
        
        // Secret Study items
        rooms[7].addItem(new Item("potion", "A mysterious healing potion", 2));
        rooms[7].addItem(new Item("wand", "A magical wand crackling with energy", 2));
        rooms[7].addItem(new Item("crystal", "A glowing magical crystal", 3));
    }
    
    /**
     * 创建特殊的魔法饼干
     */
    private static Item createMagicCookie() {
        Item cookie = new Item("magic cookie", "A magical cookie that glows with inner light", 1);
        cookie.setDetailedDescription(
            "This extraordinary cookie seems to pulse with magical energy. " +
            "Strange runes are etched into its surface, and it feels warm to the touch. " +
            "Legend says it can enhance one's physical capabilities."
        );
        return cookie;
    }
}
```

### GameService 初始化集成

**目标**: 在GameService中集成世界初始化

```java
// 在GameServiceImpl.java构造函数中添加

public GameServiceImpl() {
    // 使用世界初始化器创建游戏世界
    this.player = GameWorldInitializer.createGameWorld();
    
    // 初始化其他服务
    this.playerService = new PlayerServiceImpl();
    this.roomService = new RoomServiceImpl();
    
    // 输出游戏开始信息
    System.out.println("Game world initialized successfully!");
    System.out.println("Player starting in: " + player.getCurrentRoom().getName());
}
```

## 🔧 第8-10天：JavaFX 实现

### JavaFXView 基础实现

**目标**: 创建完整的JavaFX图形界面

```java
package cn.edu.whut.sept.zuul.view;

import cn.edu.whut.sept.zuul.model.service.GameService;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * JavaFX图形用户界面实现
 */
public class JavaFXView implements GameView {
    
    private Stage primaryStage;
    private TextArea roomDisplay;
    private TextArea messageDisplay;
    private ListView<String> roomItemsList;
    private ListView<String> playerItemsList;
    private TextField commandInput;
    private Label statusLabel;
    private Label weightLabel;
    
    private Consumer<String> commandCallback;
    
    public JavaFXView(Stage primaryStage) {
        this.primaryStage = primaryStage;
        initializeUI();
    }
    
    /**
     * 初始化用户界面
     */
    private void initializeUI() {
        primaryStage.setTitle("World of Zuul - Adventure Game");
        
        // 创建主布局
        BorderPane mainLayout = new BorderPane();
        
        // 顶部 - 房间信息显示
        VBox topSection = createTopSection();
        mainLayout.setTop(topSection);
        
        // 中部 - 主要游戏区域
        HBox centerSection = createCenterSection();
        mainLayout.setCenter(centerSection);
        
        // 底部 - 命令输入和状态
        VBox bottomSection = createBottomSection();
        mainLayout.setBottom(bottomSection);
        
        // 创建场景
        Scene scene = new Scene(mainLayout, 1000, 700);
        scene.getStylesheets().add(getClass().getResource("/styles/game.css").toExternalForm());
        
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);
    }
    
    /**
     * 创建顶部区域 - 房间信息
     */
    private VBox createTopSection() {
        VBox topSection = new VBox(10);
        topSection.setPadding(new Insets(10));
        topSection.setStyle("-fx-background-color: #f0f8ff;");
        
        Label roomTitle = new Label("Current Room");
        roomTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        roomDisplay = new TextArea();
        roomDisplay.setEditable(false);
        roomDisplay.setPrefRowCount(4);
        roomDisplay.setStyle("-fx-background-color: white; -fx-border-color: #ccc;");
        
        topSection.getChildren().addAll(roomTitle, roomDisplay);
        return topSection;
    }
    
    /**
     * 创建中部区域 - 游戏主界面
     */
    private HBox createCenterSection() {
        HBox centerSection = new HBox(15);
        centerSection.setPadding(new Insets(10));
        
        // 左侧 - 房间物品
        VBox roomItemsSection = createRoomItemsSection();
        
        // 中间 - 消息显示
        VBox messageSection = createMessageSection();
        
        // 右侧 - 玩家背包
        VBox inventorySection = createInventorySection();
        
        centerSection.getChildren().addAll(roomItemsSection, messageSection, inventorySection);
        HBox.setHgrow(messageSection, Priority.ALWAYS);
        
        return centerSection;
    }
    
    /**
     * 创建房间物品区域
     */
    private VBox createRoomItemsSection() {
        VBox section = new VBox(10);
        section.setPrefWidth(200);
        
        Label title = new Label("Items in Room");
        title.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        
        roomItemsList = new ListView<>();
        roomItemsList.setPrefHeight(200);
        roomItemsList.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                String selectedItem = roomItemsList.getSelectionModel().getSelectedItem();
                if (selectedItem != null) {
                    executeCommand("take " + selectedItem);
                }
            }
        });
        
        Button takeButton = new Button("Take Selected");
        takeButton.setOnAction(e -> {
            String selected = roomItemsList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                executeCommand("take " + selected);
            }
        });
        
        Button lookButton = new Button("Look at Selected");
        lookButton.setOnAction(e -> {
            String selected = roomItemsList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                executeCommand("look " + selected);
            }
        });
        
        section.getChildren().addAll(title, roomItemsList, takeButton, lookButton);
        return section;
    }
    
    /**
     * 创建消息显示区域
     */
    private VBox createMessageSection() {
        VBox section = new VBox(10);
        
        Label title = new Label("Game Messages");
        title.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        
        messageDisplay = new TextArea();
        messageDisplay.setEditable(false);
        messageDisplay.setPrefRowCount(15);
        messageDisplay.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 12px;");
        
        section.getChildren().addAll(title, messageDisplay);
        VBox.setVgrow(messageDisplay, Priority.ALWAYS);
        return section;
    }
    
    /**
     * 创建背包区域
     */
    private VBox createInventorySection() {
        VBox section = new VBox(10);
        section.setPrefWidth(200);
        
        Label title = new Label("Your Inventory");
        title.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        
        playerItemsList = new ListView<>();
        playerItemsList.setPrefHeight(200);
        playerItemsList.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                String selectedItem = playerItemsList.getSelectionModel().getSelectedItem();
                if (selectedItem != null) {
                    executeCommand("drop " + selectedItem);
                }
            }
        });
        
        Button dropButton = new Button("Drop Selected");
        dropButton.setOnAction(e -> {
            String selected = playerItemsList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                executeCommand("drop " + selected);
            }
        });
        
        Button useButton = new Button("Use/Eat Selected");
        useButton.setOnAction(e -> {
            String selected = playerItemsList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                executeCommand("eat " + selected);
            }
        });
        
        weightLabel = new Label("Weight: 0/50 kg");
        weightLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #666;");
        
        section.getChildren().addAll(title, playerItemsList, dropButton, useButton, weightLabel);
        return section;
    }
    
    /**
     * 创建底部区域 - 命令输入
     */
    private VBox createBottomSection() {
        VBox section = new VBox(10);
        section.setPadding(new Insets(10));
        section.setStyle("-fx-background-color: #f8f8f8;");
        
        // 快捷按钮区域
        HBox buttonArea = createQuickButtonArea();
        
        // 命令输入区域
        HBox commandArea = createCommandInputArea();
        
        // 状态栏
        statusLabel = new Label("Ready to play!");
        statusLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #666;");
        
        section.getChildren().addAll(buttonArea, commandArea, statusLabel);
        return section;
    }
    
    /**
     * 创建快捷按钮区域
     */
    private HBox createQuickButtonArea() {
        HBox buttonArea = new HBox(10);
        buttonArea.setAlignment(Pos.CENTER);
        
        Button northButton = new Button("North");
        Button southButton = new Button("South");
        Button eastButton = new Button("East");
        Button westButton = new Button("West");
        Button lookButton = new Button("Look");
        Button backButton = new Button("Back");
        Button inventoryButton = new Button("Inventory");
        Button helpButton = new Button("Help");
        
        northButton.setOnAction(e -> executeCommand("go north"));
        southButton.setOnAction(e -> executeCommand("go south"));
        eastButton.setOnAction(e -> executeCommand("go east"));
        westButton.setOnAction(e -> executeCommand("go west"));
        lookButton.setOnAction(e -> executeCommand("look"));
        backButton.setOnAction(e -> executeCommand("back"));
        inventoryButton.setOnAction(e -> executeCommand("inventory"));
        helpButton.setOnAction(e -> executeCommand("help"));
        
        buttonArea.getChildren().addAll(
            northButton, southButton, eastButton, westButton,
            new Separator(), lookButton, backButton, inventoryButton, helpButton
        );
        
        return buttonArea;
    }
    
    /**
     * 创建命令输入区域
     */
    private HBox createCommandInputArea() {
        HBox commandArea = new HBox(10);
        commandArea.setAlignment(Pos.CENTER);
        
        Label commandLabel = new Label("Command:");
        commandLabel.setStyle("-fx-font-weight: bold;");
        
        commandInput = new TextField();
        commandInput.setPrefWidth(300);
        commandInput.setPromptText("Enter command here...");
        commandInput.setOnAction(e -> {
            String command = commandInput.getText().trim();
            if (!command.isEmpty()) {
                executeCommand(command);
                commandInput.clear();
            }
        });
        
        Button executeButton = new Button("Execute");
        executeButton.setOnAction(e -> {
            String command = commandInput.getText().trim();
            if (!command.isEmpty()) {
                executeCommand(command);
                commandInput.clear();
            }
        });
        
        commandArea.getChildren().addAll(commandLabel, commandInput, executeButton);
        HBox.setHgrow(commandInput, Priority.ALWAYS);
        
        return commandArea;
    }
    
    /**
     * 执行命令
     */
    private void executeCommand(String command) {
        if (commandCallback != null) {
            Platform.runLater(() -> commandCallback.accept(command));
        }
    }
    
    /**
     * 设置命令回调
     */
    public void setCommandCallback(Consumer<String> callback) {
        this.commandCallback = callback;
    }
    
    // 实现GameView接口方法
    
    @Override
    public void initialize() {
        Platform.runLater(() -> {
            primaryStage.show();
            commandInput.requestFocus();
        });
    }
    
    @Override
    public void showWelcome() {
        Platform.runLater(() -> {
            showMessage("=== Welcome to World of Zuul ===");
            showMessage("You are lost in a mysterious castle. Explore and find your way!");
            showMessage("Use commands or click buttons to interact with the game.");
            showMessage("Double-click items to take/drop them quickly.");
            showMessage("");
        });
    }
    
    @Override
    public void showMessage(String message) {
        Platform.runLater(() -> {
            messageDisplay.appendText(message + "\n");
            messageDisplay.setScrollTop(Double.MAX_VALUE);
        });
    }
    
    @Override
    public void showError(String message) {
        Platform.runLater(() -> {
            messageDisplay.appendText("[ERROR] " + message + "\n");
            messageDisplay.setScrollTop(Double.MAX_VALUE);
        });
    }
    
    @Override
    public void showGoodbye() {
        Platform.runLater(() -> {
            showMessage("=== Thank you for playing! ===");
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Game Over");
            alert.setHeaderText("Thanks for playing!");
            alert.setContentText("The game has ended. You can close this window.");
            alert.showAndWait();
        });
    }
    
    @Override
    public String getCommand() {
        // JavaFX模式下不使用此方法，命令通过GUI输入
        return "";
    }
    
    @Override
    public void updateRoomView(String roomName, String description, 
                              Map<String, String> exits, List<String> items) {
        Platform.runLater(() -> {
            StringBuilder roomInfo = new StringBuilder();
            roomInfo.append("=== ").append(roomName).append(" ===\n");
            roomInfo.append(description).append("\n\n");
            
            if (!exits.isEmpty()) {
                roomInfo.append("Exits: ");
                exits.keySet().forEach(direction -> 
                    roomInfo.append(direction).append(" "));
                roomInfo.append("\n");
            }
            
            roomDisplay.setText(roomInfo.toString());
            
            // 更新房间物品列表
            roomItemsList.getItems().clear();
            roomItemsList.getItems().addAll(items);
        });
    }
    
    @Override
    public void updatePlayerView(String playerName, List<String> items, 
                                int currentWeight, int maxWeight) {
        Platform.runLater(() -> {
            // 更新背包物品列表
            playerItemsList.getItems().clear();
            playerItemsList.getItems().addAll(items);
            
            // 更新重量显示
            weightLabel.setText(String.format("Weight: %d/%d kg", currentWeight, maxWeight));
            
            // 根据重量情况改变颜色
            double weightRatio = (double) currentWeight / maxWeight;
            if (weightRatio > 0.9) {
                weightLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: red; -fx-font-weight: bold;");
            } else if (weightRatio > 0.7) {
                weightLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: orange;");
            } else {
                weightLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: green;");
            }
            
            // 更新状态栏
            statusLabel.setText(String.format("Playing as %s | %s", 
                playerName, getWeightStatusText(weightRatio)));
        });
    }
    
    /**
     * 获取重量状态文本
     */
    private String getWeightStatusText(double ratio) {
        if (ratio > 0.9) return "Extremely Heavy";
        if (ratio > 0.7) return "Heavy Load";
        if (ratio > 0.5) return "Moderate Load";
        if (ratio > 0.3) return "Light Load";
        return "Unencumbered";
    }
}
```

### CSS样式文件

**目标**: 创建美观的界面样式

```css
/* src/main/resources/styles/game.css */

.root {
    -fx-font-family: "Segoe UI", Arial, sans-serif;
    -fx-base: #f4f4f4;
}

.button {
    -fx-background-radius: 5px;
    -fx-border-radius: 5px;
    -fx-padding: 5px 10px;
    -fx-font-size: 12px;
}

.button:hover {
    -fx-background-color: #e0e0e0;
}

.button:pressed {
    -fx-background-color: #d0d0d0;
}

.text-area {
    -fx-background-radius: 5px;
    -fx-border-radius: 5px;
    -fx-border-color: #ccc;
    -fx-border-width: 1px;
}

.list-view {
    -fx-background-radius: 5px;
    -fx-border-radius: 5px;
    -fx-border-color: #ccc;
    -fx-border-width: 1px;
}

.text-field {
    -fx-background-radius: 5px;
    -fx-border-radius: 5px;
    -fx-border-color: #ccc;
    -fx-border-width: 1px;
    -fx-padding: 5px;
}

.label {
    -fx-text-fill: #333;
}

.separator {
    -fx-background-color: #ccc;
}
```

这个详细的技术实现指南为3人团队提供了完整的代码实现方案，确保每个成员都能按照统一的标准和架构进行开发，最终交付高质量的World of Zuul项目。
