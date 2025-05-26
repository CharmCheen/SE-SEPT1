package cn.edu.whut.sept.zuul.controller.commands;

import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.view.GameView;

/**
 * 返回命令实现，用于返回上一个房间
 */
public class BackCommand extends AbstractCommand {
    
    @Override
    public boolean execute(GameService gameService, GameView view) {
        if (gameService.goBack()) {
            view.showMessage(gameService.getCurrentRoomDescription());
        } else {
            view.showMessage("You can't go back!");
        }
        return false;
    }
}
