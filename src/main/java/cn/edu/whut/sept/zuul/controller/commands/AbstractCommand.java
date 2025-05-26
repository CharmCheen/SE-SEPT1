package cn.edu.whut.sept.zuul.controller.commands;

/**
 * 抽象命令类，提供ICommand接口的基本实现
 */
public abstract class AbstractCommand implements ICommand {
    private String secondWord;
    
    /**
     * 构造一个新的抽象命令
     */
    public AbstractCommand() {
        secondWord = null;
    }
    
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
