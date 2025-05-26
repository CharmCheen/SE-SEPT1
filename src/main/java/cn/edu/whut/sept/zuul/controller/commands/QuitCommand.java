package cn.edu.whut.sept.zuul.controller.commands;

import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.view.GameView;

/**
 * 退出命令实现，用于退出游戏
 */
public class QuitCommand extends AbstractCommand {
    
    @Override
    public boolean execute(GameService gameService, GameView view) {
        if(hasSecondWord()) {
            view.showMessage("Quit what?");
            return false;
        }
        
        view.showGoodbye();
        return true;  // 退出游戏
    }
}
