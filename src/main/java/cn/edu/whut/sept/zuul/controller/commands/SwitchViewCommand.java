package cn.edu.whut.sept.zuul.controller.commands;

import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.view.ConsoleView;
import cn.edu.whut.sept.zuul.view.GameView;
import cn.edu.whut.sept.zuul.view.SwingView;

/**
 * 切换视图命令，用于测试在运行时切换不同的视图
 */
public class SwitchViewCommand extends AbstractCommand {
    
    @Override
    public boolean execute(GameService gameService, GameView view) {
        if (!hasSecondWord()) {
            view.showMessage("Switch to which view? (gui/console)");
            return false;
        }
        
        String viewType = getSecondWord().toLowerCase();
        GameView newView;
        
        // 创建新视图
        if ("gui".equals(viewType)) {
            newView = new SwingView();
            view.showMessage("Switching to GUI view...");
        } else if ("console".equals(viewType)) {
            newView = new ConsoleView();
            view.showMessage("Switching to Console view...");
        } else {
            view.showMessage("Unknown view type: " + viewType);
            return false;
        }
        
        // 关闭旧视图
        view.close();
        
        // 初始化新视图
        newView.initialize();
        newView.showWelcome();
        newView.showMessage(gameService.getCurrentRoomDescription());
        
        // 更新视图显示
        updateGameView(gameService, newView);
        
        return false;
    }
    
    /**
     * 更新游戏视图显示
     * 
     * @param gameService 游戏服务
     * @param view 要更新的视图
     */
    private void updateGameView(GameService gameService, GameView view) {
        view.updateRoomView(
            gameService.getCurrentRoomName(),
            gameService.getCurrentRoomDescription(),
            gameService.getCurrentRoomExits(),
            gameService.getCurrentRoomItems()
        );
        
        view.updatePlayerView(
            gameService.getPlayerName(),
            gameService.getPlayerItems(),
            gameService.getPlayerCurrentWeight(),
            gameService.getPlayerMaxWeight()
        );
    }
}
