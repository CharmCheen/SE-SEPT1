# 命令系统技术文档

## 1. 命令系统设计概述

命令系统是"World of Zuul"游戏的核心交互组件，负责解析、执行用户输入的命令并反馈结果。本文档详细描述了命令系统的设计原理、实现细节和扩展方法。

### 1.1 设计目标

1. **解耦与灵活性**：将命令处理逻辑与游戏核心逻辑分离
2. **可扩展性**：便于添加新命令，不需要修改现有代码
3. **代码重用**：减少重复代码，提取共同功能
4. **标准化接口**：统一命令的行为和调用方式
5. **单一职责**：每个命令类只负责一种特定命令的执行

### 1.2 设计模式应用

1. **命令模式**：将命令封装为对象，支持命令的参数化
2. **工厂模式**：通过工厂类集中创建和管理命令对象
3. **单例模式**：确保命令管理器和工厂只有一个实例
4. **模板方法模式**：在抽象基类中定义通用功能

## 2. 核心接口与类设计

### 2.1 命令接口(ICommand)

所有命令的基础接口，定义了命令必须实现的方法：

```java
public interface ICommand {
    boolean execute(Game game);
    String getSecondWord();
    boolean hasSecondWord();
    void setSecondWord(String secondWord);
}
```

- `execute(Game game)`：执行命令的核心方法，返回游戏是否结束
- `getSecondWord()/setSecondWord()`：处理命令参数
- `hasSecondWord()`：检查命令是否有参数

### 2.2 抽象命令基类(AbstractCommand)

实现`ICommand`接口的抽象基类，提供通用功能：

```java
public abstract class AbstractCommand implements ICommand {
    private String secondWord;
    
    @Override
    public String getSecondWord() {
        return secondWord;
    }
    
    @Override
    public boolean hasSecondWord() {
        return secondWord != null;
    }
    
    @Override
    public void setSecondWord(String secondWord) {
        this.secondWord = secondWord;
    }
}
```

### 2.3 命令工厂(CommandFactory)

负责创建和管理命令对象的工厂类：

```java
public class CommandFactory {
    private static CommandFactory instance;
    private Map<String, Class<? extends ICommand>> commandMap;
    
    private CommandFactory() {
        commandMap = new HashMap<>();
        // 注册默认命令
        registerCommand("go", GoCommand.class);
        registerCommand("help", HelpCommand.class);
        registerCommand("quit", QuitCommand.class);
        // 注册扩展命令
        registerCommand("look", LookCommand.class);
        registerCommand("back", BackCommand.class);
        registerCommand("take", TakeCommand.class);
        registerCommand("drop", DropCommand.class);
        registerCommand("items", ItemsCommand.class);
        registerCommand("eat", EatCommand.class);
    }
    
    public static CommandFactory getInstance() {
        if (instance == null) {
            instance = new CommandFactory();
        }
        return instance;
    }
    
    public void registerCommand(String commandName, 
                               Class<? extends ICommand> commandClass) {
        commandMap.put(commandName, commandClass);
    }
    
    public ICommand createCommand(String commandName) {
        Class<? extends ICommand> commandClass = commandMap.get(commandName);
        if (commandClass == null) {
            return null;
        }
        
        try {
            // 特殊处理HelpCommand，它需要CommandWords参数
            if (commandClass == HelpCommand.class) {
                return new HelpCommand(CommandWords.getInstance());
            }
            
            // 创建其他命令的实例
            return commandClass.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    public Set<String> getCommandNames() {
        return commandMap.keySet();
    }
}
```

### 2.4 命令词管理(CommandWords)

管理可用命令的单例类：

```java
public class CommandWords {
    private static CommandWords instance;
    private HashMap<String, ICommand> commands;
    private CommandFactory commandFactory;
    
    private CommandWords() {
        commands = new HashMap<>();
        commandFactory = CommandFactory.getInstance();
    }
    
    public static CommandWords getInstance() {
        if (instance == null) {
            instance = new CommandWords();
        }
        return instance;
    }
    
    public ICommand get(String word) {
        ICommand command = commands.get(word);
        if (command == null) {
            command = commandFactory.createCommand(word);
            if (command != null) {
                commands.put(word, command);
            }
        }
        return command;
    }
    
    public void showAll() {
        for (String commandName : commandFactory.getCommandNames()) {
            System.out.print(commandName + "  ");
        }
        System.out.println();
    }
}
```

## 3. 具体命令实现

### 3.1 GoCommand (移动命令)

允许玩家在房间之间移动：

```java
public class GoCommand extends AbstractCommand {
    @Override
    public boolean execute(Game game) {
        if (!hasSecondWord()) {
            System.out.println("Go where?");
            return false;
        }

        String direction = getSecondWord();
        Room currentRoom = game.getCurrentRoom();
        Room nextRoom = currentRoom.getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        } else {
            game.setCurrentRoom(nextRoom);
            System.out.println(nextRoom.getLongDescription());
        }
        return false;
    }
}
```

### 3.2 HelpCommand (帮助命令)

显示游戏帮助信息和可用命令：

```java
public class HelpCommand extends AbstractCommand {
    private CommandWords commandWords;
    
    public HelpCommand(CommandWords words) {
        this.commandWords = words;
    }
    
    @Override
    public boolean execute(Game game) {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        commandWords.showAll();
        return false;
    }
}
```

### 3.3 QuitCommand (退出命令)

退出游戏：

```java
public class QuitCommand extends AbstractCommand {
    @Override
    public boolean execute(Game game) {
        if (hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        return true;  // 返回true表示游戏结束
    }
}
```

### 3.4 LookCommand (查看命令)

查看当前房间的详细信息：

```java
public class LookCommand extends AbstractCommand {
    @Override
    public boolean execute(Game game) {
        if (hasSecondWord()) {
            System.out.println("Just type 'look' to look around the room.");
            return false;
        }
        
        Room currentRoom = game.getCurrentRoom();
        System.out.println("You take a good look around.");
        System.out.println(currentRoom.getLongDescription());
        
        return false;
    }
}
```

### 3.5 BackCommand (返回命令)

返回上一个访问的房间：

```java
public class BackCommand extends AbstractCommand {
    @Override
    public boolean execute(Game game) {
        if (hasSecondWord()) {
            System.out.println("Back command cannot have a second word.");
            return false;
        }
        
        boolean success = game.goBack();
        
        if (success) {
            System.out.println("You went back to the previous room.");
            System.out.println(game.getCurrentRoom().getLongDescription());
        } else {
            System.out.println("You can't go back from here!");
        }
        
        return false;
    }
}
```

### 3.6 TakeCommand (拾取命令)

从房间拾取物品到背包：

```java
public class TakeCommand extends AbstractCommand {
    @Override
    public boolean execute(Game game) {
        if (!hasSecondWord()) {
            System.out.println("Take what?");
            return false;
        }

        String itemName = getSecondWord();
        Room currentRoom = game.getCurrentRoom();
        Player player = game.getPlayer();
        
        Item item = currentRoom.getItem(itemName);
        
        if (item == null) {
            System.out.println("There is no " + itemName + " here!");
        } else {
            if (player.canCarry(item)) {
                player.addItem(item);
                currentRoom.removeItem(itemName);
                System.out.println("You picked up: " + item.getDescription());
            } else {
                System.out.println("This item is too heavy for you to carry!");
            }
        }
        
        return false;
    }
}
```

### 3.7 DropCommand (放下命令)

从背包放下物品到房间：

```java
public class DropCommand extends AbstractCommand {
    @Override
    public boolean execute(Game game) {
        if (!hasSecondWord()) {
            System.out.println("Drop what?");
            return false;
        }

        String itemName = getSecondWord();
        Room currentRoom = game.getCurrentRoom();
        Player player = game.getPlayer();
        
        Item item = player.removeItem(itemName);
        
        if (item == null) {
            System.out.println("You don't have a " + itemName + "!");
        } else {
            currentRoom.addItem(item);
            System.out.println("You dropped: " + item.getDescription());
        }
        
        return false;
    }
}
```

### 3.8 ItemsCommand (物品命令)

显示玩家背包中的物品：

```java
public class ItemsCommand extends AbstractCommand {
    @Override
    public boolean execute(Game game) {
        if (hasSecondWord()) {
            System.out.println("Just type 'items' to see your inventory.");
            return false;
        }
        
        Player player = game.getPlayer();
        System.out.println(player.getInventoryDescription());
        
        return false;
    }
}
```

### 3.9 EatCommand (食用命令)

使用或消费物品：

```java
public class EatCommand extends AbstractCommand {
    @Override
    public boolean execute(Game game) {
        if (!hasSecondWord()) {
            System.out.println("Eat what?");
            return false;
        }
        
        String itemName = getSecondWord();
        Player player = game.getPlayer();
        
        if (itemName.equals("cookie")) {
            Item cookie = player.removeItem("cookie");
            if (cookie == null) {
                System.out.println("You don't have a cookie to eat!");
            } else {
                System.out.println("You ate the magic cookie. Your carrying capacity increases!");
                player.increaseMaxWeight(10); // 增加10个单位的负重能力
                System.out.println("Max weight now: " + player.getMaxWeight() + "kg");
            }
        } else {
            System.out.println("You can't eat that!");
        }
        
        return false;
    }
}
```

## 4. 历史记录功能

为支持`back`命令，在`Game`类中添加了历史记录功能：

```java
// Game类中的相关代码
private Stack<Room> history = new Stack<>();

public void setCurrentRoom(Room room) {
    if (currentRoom != null) {
        history.push(currentRoom);  // 记录当前房间
    }
    currentRoom = room;
}

public boolean goBack() {
    if (history.isEmpty()) {
        return false;  // 无历史记录
    }
    currentRoom = history.pop();  // 恢复上一个房间
    return true;
}
```

## 5. 命令解析流程

游戏中的命令解析流程如下：

1. 玩家输入命令（如"go east"）
2. `Parser`类解析输入，提取命令名称和参数
3. 通过`CommandWords`获取相应的命令对象
4. 如果命令存在，设置命令参数并执行
5. 命令执行逻辑处理，返回游戏是否应该结束

```java
// Parser类的getCommand方法
public ICommand getCommand() {
    String inputLine;
    String word1 = null;
    String word2 = null;

    System.out.print("> ");
    inputLine = reader.nextLine();

    Scanner tokenizer = new Scanner(inputLine);
    if(tokenizer.hasNext()) {
        word1 = tokenizer.next();
        if(tokenizer.hasNext()) {
            word2 = tokenizer.next();
        }
    }
    tokenizer.close();

    ICommand command = commands.get(word1);
    if(command != null) {
        command.setSecondWord(word2);
    }
    return command;
}
```

## 6. 如何添加新命令

添加新命令只需三个步骤，无需修改现有代码：

### 步骤1：创建新的命令类

继承AbstractCommand并实现execute方法：

```java
public class NewCommand extends AbstractCommand {
    @Override
    public boolean execute(Game game) {
        // 命令执行逻辑
        return false; // 返回true表示游戏结束，false表示继续
    }
}
```

### 步骤2：在CommandFactory中注册命令

在CommandFactory构造函数中添加：

```java
registerCommand("newcommand", NewCommand.class);
```

### 步骤3：编写单元测试

为新命令编写单元测试：

```java
@Test
public void testNewCommand() {
    NewCommand command = new NewCommand();
    command.setSecondWord("test");
    
    Game gameMock = Mockito.mock(Game.class);
    boolean result = command.execute(gameMock);
    
    // 断言确认命令行为正确
    assertFalse(result);
    // 其他断言...
}
```

## 7. 命令系统优势与可扩展性

新的命令系统带来了多项优势：

### 7.1 高扩展性

- 添加新命令只需三步，不需要修改现有代码
- 符合开闭原则，对扩展开放，对修改关闭
- 支持运行时动态注册新命令

### 7.2 代码组织清晰

- 每个命令的逻辑独立封装
- 职责明确，易于理解和维护
- 代码结构层次分明

### 7.3 可测试性提高

- 命令逻辑与游戏状态分离
- 便于编写单元测试，模拟游戏环境
- 测试覆盖率容易提高

### 7.4 一致性和标准化

- 所有命令遵循统一接口
- 命令处理流程标准化
- 用户体验一致性高

### 7.5 灵活性提升

- 命令可以动态注册和移除
- 支持运行时命令配置
- 便于实现命令别名和帮助系统

## 8. 后续扩展方向

基于当前命令系统，后续可以考虑的扩展方向：

### 8.1 命令参数增强

- 支持多个参数的命令
- 参数验证和类型转换
- 复杂命令语法解析

### 8.2 命令组合

- 实现命令组合模式
- 支持宏命令（多个命令组合）
- 命令序列执行

### 8.3 命令权限控制

- 不同玩家角色可用的命令不同
- 根据游戏进度解锁命令
- 命令使用条件限制

### 8.4 命令别名系统

- 支持命令简写和自定义别名
- 例如"g"作为"go"的别名
- 个性化命令配置

### 8.5 多语言支持

- 命令提示信息的国际化
- 支持不同语言的命令名称
- 语言资源文件配置
