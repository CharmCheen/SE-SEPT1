package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 解析器类，负责解析用户输入的命令
 */
public class Parser
{
    private CommandWords commands;  // holds all valid command words
    private Scanner reader;         // source of command input

    /**
     * 创建一个新的解析器
     */
    public Parser()
    {
        commands = CommandWords.getInstance();
        reader = new Scanner(System.in);
    }

    /**
     * 从用户输入中获取命令
     * 
     * @return 解析得到的命令，如果命令无效则返回null
     */
    public ICommand getCommand()
    {
        String inputLine;   // will hold the full input line
        String word1 = null;
        String word2 = null;

        System.out.print("> ");     // print prompt

        inputLine = reader.nextLine();

        Scanner tokenizer = new Scanner(inputLine);
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();      // get first word
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();      // get second word
            }
        }
        tokenizer.close();

        ICommand command = commands.get(word1);
        if(command != null) {
            command.setSecondWord(word2);
        }
        return command;
    }

    /**
     * 显示所有可用的命令
     */
    public void showCommands()
    {
        commands.showAll();
    }
}

