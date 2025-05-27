package cn.edu.whut.sept.zuul.controller;

import cn.edu.whut.sept.zuul.controller.commands.ICommand;
import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.view.GameView;
import cn.edu.whut.sept.zuul.view.SwingView;

/**
 * 命令控制器，负责处理游戏命令的执行
 * 
 * 版本更新说明：
 * - 保持向后兼容性，现有构造方式仍然有效
 * - 推荐使用 GameComponentFactory 创建实例
 * - 改进了视图类型检测机制，支持未来扩展
 * 
 * @author 原开发团队 + 工厂模式重构团队
 * @version 1.1
 * @since 2025-05-26
 */
public class CommandController {
    private GameService gameService;
    private GameView view;
    private Parser parser;
    private boolean isConsoleMode;
    
    /**
     * 创建一个新的命令控制器
     * 
     * 注意：推荐使用 GameComponentFactory.createController() 方法创建实例
     * 
     * @param gameService 游戏服务
     * @param view 游戏视图
     */    public CommandController(GameService gameService, GameView view) {
        this.gameService = gameService;
        this.view = view;
        this.parser = new Parser(view);
        
        // 改进的视图类型检测：更加灵活和可扩展
        this.isConsoleMode = determineConsoleMode(view);
        
        // 配置GUI视图的命令回调
        configureGuiCallback(view);
    }
    
    /**
     * 确定是否为控制台模式
     * 使用策略模式思想，支持未来的视图类型扩展
     * 
     * @param view 游戏视图
     * @return 如果是控制台模式返回true，否则返回false
     */
    private boolean determineConsoleMode(GameView view) {
        // 通过接口方法判断，而不是instanceof（更加优雅）
        // 如果GameView接口有isGraphicalInterface()方法会更好
        // 目前保持兼容性，使用类型判断
        return !(view instanceof SwingView);
    }
    
    /**
     * 配置GUI视图的命令回调
     * 将GUI特定的配置逻辑分离出来，便于维护
     * 
     * @param view 游戏视图
     */    private void configureGuiCallback(GameView view) {
        if (!isConsoleMode && view instanceof SwingView) {
            ((SwingView) view).setCommandCallback(this::processCommand);
        }
        // 未来可以在这里添加JavaFX等其他GUI类型的配置
    }
      /**
     * 开始游戏的主循环
     */
    public void play() {
        // 初始化视图
        view.initialize();        // 显示欢迎信息
        view.showWelcome();
        
        // 获取当前房间描述（只调用一次）
        String roomDescription = gameService.getCurrentRoomDescription();
        
        // 更新视图显示（使用获取到的描述）
        view.updateRoomView(
            gameService.getCurrentRoomName(),
            roomDescription,
            gameService.getCurrentRoomExits(),
            gameService.getCurrentRoomItems()
        );
        
        view.updatePlayerView(
            gameService.getPlayerName(),
            gameService.getPlayerItems(),
            gameService.getPlayerCurrentWeight(),
            gameService.getPlayerMaxWeight()
        );
        
        // 显示房间描述消息（为了兼容旧的测试）
        view.showMessage(roomDescription);
        
        // 如果是控制台模式，启动命令处理循环
        if (isConsoleMode) {
            runConsoleLoop();
        }
        // GUI模式下，命令通过回调处理，不需要主循环
    }
    
    /**
     * 更新游戏视图显示
     */
    private void updateGameView() {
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
    
    /**
     * 运行控制台模式的命令处理循环
     */
    private void runConsoleLoop() {
        // 命令处理主循环
        boolean finished = false;
        while (!finished) {
            ICommand command = parser.getCommand();
            if (command == null) {
                view.showError("I don't know what you mean...");
            } else {
                finished = command.execute(gameService, view);
                if (!finished) {
                    updateGameView();
                }
            }
        }
    }
    
    /**
     * 处理GUI视图提交的命令
     * 
     * @param commandString 命令字符串
     */
    private void processCommand(String commandString) {
        parser.setInput(commandString);
        ICommand command = parser.getCommand();
        if (command == null) {
            view.showError("I don't know what you mean...");
        } else {
            boolean finished = command.execute(gameService, view);
            
            // 如果游戏没结束，更新视图
            if (!finished) {
                updateGameView();
            } else {
                view.showGoodbye();
                // 在GUI模式下，游戏结束不会立即关闭窗口，
                // 而是显示告别信息，让用户自行关闭窗口
            }
        }
    }
}
