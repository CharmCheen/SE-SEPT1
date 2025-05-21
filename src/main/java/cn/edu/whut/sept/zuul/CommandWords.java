package cn.edu.whut.sept.zuul;

import java.util.HashMap;
import java.util.Iterator;

/**
 * 命令词类，负责管理可用命令
 */
public class CommandWords
{
    private static CommandWords instance;
    private HashMap<String, ICommand> commands;
    private CommandFactory commandFactory;

    /**
     * 私有构造函数，初始化命令集合
     */
    private CommandWords()
    {
        commands = new HashMap<>();
        commandFactory = CommandFactory.getInstance();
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
     * 获取指定命令词对应的命令
     * 
     * @param word 命令词
     * @return 对应的命令，如果命令不存在则返回null
     */
    public ICommand get(String word)
    {
        ICommand command = commands.get(word);
        if (command == null) {
            command = commandFactory.createCommand(word);
            if (command != null) {
                commands.put(word, command);
            }
        }
        return command;
    }

    /**
     * 显示所有可用的命令
     */
    public void showAll()
    {
        for (String commandName : commandFactory.getCommandNames()) {
            System.out.print(commandName + "  ");
        }
        System.out.println();
    }
}
