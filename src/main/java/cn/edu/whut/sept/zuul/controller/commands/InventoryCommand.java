package cn.edu.whut.sept.zuul.controller.commands;

import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.view.GameView;

/**
 * 背包命令实现，用于查看玩家背包内容
 */
public class InventoryCommand extends AbstractCommand {
    
    @Override
    public boolean execute(GameService gameService, GameView view) {
        String inventoryString = gameService.getInventoryString();
        view.showMessage(inventoryString);
        return false;
    }
}
