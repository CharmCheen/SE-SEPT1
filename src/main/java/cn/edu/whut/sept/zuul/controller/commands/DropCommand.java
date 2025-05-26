package cn.edu.whut.sept.zuul.controller.commands;

import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.view.GameView;

/**
 * 放下命令实现，用于放下背包中的物品
 */
public class DropCommand extends AbstractCommand {
    
    @Override
    public boolean execute(GameService gameService, GameView view) {
        if (!hasSecondWord()) {
            view.showMessage("Drop what?");
            return false;
        }
        
        String itemName = getSecondWord();
        String result = gameService.dropItem(itemName);
        view.showMessage(result);
        
        return false;
    }
}
