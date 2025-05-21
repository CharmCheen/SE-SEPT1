package cn.edu.whut.sept.zuul;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * 命令工厂类，负责创建和管理游戏命令
 */
public class CommandFactory {
    private static CommandFactory instance;
    private Map<String, Class<? extends ICommand>> commandMap;
    
    /**
     * 私有构造函数，初始化命令映射
     */    private CommandFactory() {
        commandMap = new HashMap<>();
        registerCommand("go", GoCommand.class);
        registerCommand("help", HelpCommand.class);
        registerCommand("quit", QuitCommand.class);
        registerCommand("look", LookCommand.class);
        registerCommand("back", BackCommand.class);
        // 在这里可以注册更多命令
    }
    
    /**
     * 获取CommandFactory的单例实例
     * 
     * @return CommandFactory实例
     */
    public static CommandFactory getInstance() {
        if (instance == null) {
            instance = new CommandFactory();
        }
        return instance;
    }
    
    /**
     * 注册一个新命令
     * 
     * @param commandName 命令名称
     * @param commandClass 命令类
     */
    public void registerCommand(String commandName, Class<? extends ICommand> commandClass) {
        commandMap.put(commandName, commandClass);
    }
    
    /**
     * 创建一个命令实例
     * 
     * @param commandName 命令名称
     * @return 命令实例，如果命令不存在则返回null
     */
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
    
    /**
     * 获取所有可用的命令名称
     * 
     * @return 命令名称集合
     */
    public Set<String> getCommandNames() {
        return commandMap.keySet();
    }
}
