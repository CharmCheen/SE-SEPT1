package cn.edu.whut.sept.zuul.controller.commands;

import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.view.GameView;

/**
 * 查看命令实现，用于查看当前房间的详细信息
 */
public class LookCommand extends AbstractCommand {
    
    @Override
    public boolean execute(GameService gameService, GameView view) {
        view.showMessage(gameService.lookAround());
        return false;
    }
}
