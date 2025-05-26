package cn.edu.whut.sept.zuul.controller.commands;

import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.view.GameView;

/**
 * 帮助命令实现，显示游戏帮助信息
 */
public class HelpCommand extends AbstractCommand {
    
    @Override
    public boolean execute(GameService gameService, GameView view) {
        view.showHelp();
        return false;
    }
}
