package cn.edu.whut.sept.zuul.controller;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import cn.edu.whut.sept.zuul.controller.commands.*;

/**
 * 命令工厂类，负责创建和管理游戏命令
 */
public class CommandFactory {
    private static CommandFactory instance;
    private Map<String, Class<? extends ICommand>> commandMap;
    
    /**
     * 私有构造函数，初始化命令映射
     */
    private CommandFactory() {
        commandMap = new HashMap<>();        registerCommand("go", GoCommand.class);
        registerCommand("help", HelpCommand.class);
        registerCommand("quit", QuitCommand.class);
        registerCommand("look", LookCommand.class);
        registerCommand("back", BackCommand.class);
        registerCommand("take", TakeCommand.class);
        registerCommand("drop", DropCommand.class);
        registerCommand("inventory", InventoryCommand.class);
        registerCommand("items", ItemsCommand.class);  // 添加items命令
        registerCommand("switch", SwitchViewCommand.class);  // 添加switch命令
        registerCommand("eat", EatCommand.class);  // 添加eat命令
        // 可在此注册更多命令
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
     * 注册命令
     * 
     * @param commandWord 命令词
     * @param commandClass 命令类
     */
    public void registerCommand(String commandWord, Class<? extends ICommand> commandClass) {
        commandMap.put(commandWord, commandClass);
    }
    
    /**
     * 创建命令
     * 
     * @param commandWord 命令词
     * @param secondWord 第二个词
     * @return 创建的命令，如果命令不存在则返回null
     */
    public ICommand createCommand(String commandWord, String secondWord) {
        if (commandWord == null) {
            return null;
        }
        
        Class<? extends ICommand> commandClass = commandMap.get(commandWord);
        if (commandClass == null) {
            return null; // 未知命令
        }
        
        try {
            ICommand command = commandClass.getDeclaredConstructor().newInstance();
            command.setSecondWord(secondWord);
            return command;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * 获取所有命令词集合
     * 
     * @return 命令词集合
     */
    public Set<String> getCommandWords() {
        return commandMap.keySet();
    }
    
    /**
     * 显示所有命令列表
     * 
     * @return 命令词字符串
     */
    public String getCommandList() {
        StringBuilder commands = new StringBuilder();
        for (String command : commandMap.keySet()) {
            commands.append(command).append(" ");
        }
        return commands.toString().trim();
    }
}
