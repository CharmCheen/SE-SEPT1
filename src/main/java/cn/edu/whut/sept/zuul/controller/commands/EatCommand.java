package cn.edu.whut.sept.zuul.controller.commands;

import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.view.GameView;

/**
 * 食用命令，允许玩家食用背包中的物品
 * 特别是用于食用魔法饼干来增加玩家的负重能力
 */
public class EatCommand extends AbstractCommand {
    
    @Override
    public boolean execute(GameService gameService, GameView view) {
        if (!hasSecondWord()) {
            view.showMessage("Eat what?");
            return false;
        }
        
        String itemName = getSecondWord();
        String result = gameService.eatItem(itemName);
        view.showMessage(result);
        
        // 返回false表示游戏继续进行
        return false;
    }
}
