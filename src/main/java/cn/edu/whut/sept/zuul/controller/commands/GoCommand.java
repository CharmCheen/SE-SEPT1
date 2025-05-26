package cn.edu.whut.sept.zuul.controller.commands;

import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.view.GameView;

/**
 * 移动命令实现，处理玩家在房间间的移动
 */
public class GoCommand extends AbstractCommand {
    
    @Override
    public boolean execute(GameService gameService, GameView view) {
        if(!hasSecondWord()) {
            view.showMessage("Go where?");
            return false;
        }
        
        String direction = getSecondWord();
        
        if (gameService.goRoom(direction)) {
            view.showMessage(gameService.getCurrentRoomDescription());
        } else {
            view.showMessage("There is no door in that direction!");
        }
        
        return false;
    }
}
