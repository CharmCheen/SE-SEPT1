package cn.edu.whut.sept.zuul.controller.commands;

import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.view.GameView;

/**
 * 拿取命令实现，用于拿取房间中的物品
 */
public class TakeCommand extends AbstractCommand {
    
    @Override
    public boolean execute(GameService gameService, GameView view) {
        if (!hasSecondWord()) {
            view.showMessage("Take what?");
            return false;
        }
        
        String itemName = getSecondWord();
        String result = gameService.takeItem(itemName);
        view.showMessage(result);
        
        return false;
    }
}
