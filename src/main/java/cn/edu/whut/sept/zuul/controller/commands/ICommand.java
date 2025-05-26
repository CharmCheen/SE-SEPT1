package cn.edu.whut.sept.zuul.controller.commands;

import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.view.GameView;

/**
 * 命令接口，定义所有命令必须实现的方法
 */
public interface ICommand {
    /**
     * 执行命令
     * 
     * @param gameService 游戏服务
     * @param view 游戏视图
     * @return 如果游戏应该结束，返回true；否则返回false
     */
    boolean execute(GameService gameService, GameView view);
    
    /**
     * 获取命令的第二个词（如果有的话）
     * 
     * @return 命令的第二个词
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
     * @param secondWord 第二个词
     */
    void setSecondWord(String secondWord);
}
