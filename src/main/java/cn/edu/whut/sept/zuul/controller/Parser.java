package cn.edu.whut.sept.zuul.controller;

import cn.edu.whut.sept.zuul.controller.commands.CommandWords;
import cn.edu.whut.sept.zuul.controller.commands.ICommand;
import cn.edu.whut.sept.zuul.view.GameView;

/**
 * 解析器类，负责解析用户输入的命令
 */
public class Parser {
    private CommandWords commands;  // 保存所有有效命令词
    private GameView view;          // 游戏视图
    private String inputBuffer;     // 用于存储直接设置的输入字符串

    /**
     * 创建一个新的解析器
     * 
     * @param view 游戏视图
     */
    public Parser(GameView view) {
        commands = CommandWords.getInstance();
        this.view = view;
        this.inputBuffer = null;
    }
    
    /**
     * 设置输入字符串，用于GUI模式
     * 
     * @param input 输入的命令字符串
     */
    public void setInput(String input) {
        this.inputBuffer = input;
    }

    /**
     * 从用户输入中获取命令
     * 
     * @return 解析得到的命令，如果命令无效则返回null
     */
    public ICommand getCommand() {
        String inputLine;   // will hold the full input line
        String word1 = null;
        String word2 = null;

        // 如果有设置输入缓冲，使用它；否则从视图获取输入
        if (inputBuffer != null) {
            inputLine = inputBuffer;
            inputBuffer = null; // 使用后清空缓冲
        } else {
            inputLine = view.getCommand();
        }

        // Find up to two words on the line.
        java.util.Scanner tokenizer = new java.util.Scanner(inputLine);
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next(); // get first word
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();      // get second word
                // note: we just ignore the rest of the input line.
            }
        }
        tokenizer.close();

        // Now check whether this word is known. If so, create a command
        // with it. If not, create a "null" command (for unknown command).
        return CommandFactory.getInstance().createCommand(word1, word2);
    }
}
