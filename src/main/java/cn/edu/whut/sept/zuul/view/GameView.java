package cn.edu.whut.sept.zuul.view;

import java.util.List;
import java.util.Map;

/**
 * 游戏视图接口，定义所有游戏视图必须实现的方法
 */
public interface GameView {
    
    /**
     * 显示欢迎信息
     */
    void showWelcome();
    
    /**
     * 显示帮助信息
     */
    void showHelp();
    
    /**
     * 显示消息
     * 
     * @param message 要显示的消息
     */
    void showMessage(String message);
    
    /**
     * 显示错误信息
     * 
     * @param message 错误信息
     */
    void showError(String message);
    
    /**
     * 获取用户输入
     * 
     * @return 用户输入的命令字符串
     */
    String getCommand();
    
    /**
     * 显示告别信息
     */
    void showGoodbye();
    
    /**
     * 更新房间信息显示（为GUI添加）
     * 
     * @param roomName 房间名称
     * @param description 房间描述
     * @param exits 出口方向映射
     * @param items 房间内物品列表
     */
    void updateRoomView(String roomName, String description, Map<String, String> exits, List<String> items);
    
    /**
     * 更新玩家信息显示（为GUI添加）
     * 
     * @param playerName 玩家名称
     * @param inventory 玩家物品列表
     * @param currentWeight 当前负重
     * @param maxWeight 最大负重
     */
    void updatePlayerView(String playerName, List<String> inventory, double currentWeight, double maxWeight);
    
    /**
     * 初始化视图
     */
    void initialize();
    
    /**
     * 关闭视图
     */
    void close();
}
