package cn.edu.whut.sept.zuul.controller.commands;

import java.util.HashSet;
import java.util.Set;

/**
 * 管理游戏中所有有效命令词的类
 */
public class CommandWords {
    private static CommandWords instance;
    private Set<String> validCommands;

    /**
     * 私有构造函数，初始化命令词集合
     */
    private CommandWords() {
        validCommands = new HashSet<>();
        validCommands.add("go");
        validCommands.add("quit");
        validCommands.add("help");
        validCommands.add("look");
        validCommands.add("back");        validCommands.add("take");
        validCommands.add("drop");
        validCommands.add("inventory");
        validCommands.add("items");  // 添加items命令
        validCommands.add("switch");  // 添加switch命令
        // 可在此添加更多命令
    }
    
    /**
     * 获取CommandWords的单例实例
     * 
     * @return CommandWords实例
     */
    public static CommandWords getInstance() {
        if (instance == null) {
            instance = new CommandWords();
        }
        return instance;
    }

    /**
     * 检查给定字符串是否是有效命令
     * 
     * @param aString 要检查的字符串
     * @return 如果是有效命令返回true，否则返回false
     */
    public boolean isCommand(String aString) {
        return validCommands.contains(aString);
    }
    
    /**
     * 获取所有命令的列表
     * 
     * @return 所有命令的字符串表示
     */
    public String getCommandList() {
        StringBuilder commands = new StringBuilder();
        for (String command : validCommands) {
            commands.append(command).append(" ");
        }
        return commands.toString().trim();
    }
    
    /**
     * 添加新命令词
     * 
     * @param command 要添加的命令词
     */
    public void addCommand(String command) {
        validCommands.add(command);
    }
}
