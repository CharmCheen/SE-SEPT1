package cn.edu.whut.sept.zuul;

/**
 * 命令接口，定义所有命令必须实现的方法
 */
public interface ICommand {
    /**
     * 执行命令
     * 
     * @param game 当前游戏实例
     * @return 如果游戏应该结束，返回true；否则返回false
     */
    boolean execute(Game game);
    
    /**
     * 获取命令的第二个词（如果有的话）
     * 
     * @return 第二个词，如果没有则返回null
     */
    String getSecondWord();
    
    /**
     * 检查命令是否有第二个词
     * 
     * @return 如果有第二个词返回true，否则返回false
     */
    boolean hasSecondWord();
    
    /**
     * 设置命令的第二个词
     * 
     * @param secondWord 要设置的第二个词
     */
    void setSecondWord(String secondWord);
}
