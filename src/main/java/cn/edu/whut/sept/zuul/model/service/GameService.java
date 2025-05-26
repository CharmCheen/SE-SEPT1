package cn.edu.whut.sept.zuul.model.service;

import java.util.List;
import java.util.Map;

/**
 * 游戏服务接口，定义游戏核心功能
 */
public interface GameService {
    
    /**
     * 获取当前房间的描述
     * 
     * @return 当前房间的描述
     */
    String getCurrentRoomDescription();
    
    /**
     * 查看周围环境（当前房间的详细信息）
     * 
     * @return 当前房间的详细描述，包括物品
     */
    String lookAround();
    
    /**
     * 移动到指定方向的房间
     * 
     * @param direction 移动方向
     * @return 如果成功移动返回true，否则返回false
     */
    boolean goRoom(String direction);
    
    /**
     * 返回上一个房间
     * 
     * @return 如果成功返回true，否则返回false
     */
    boolean goBack();
    
    /**
     * 从当前房间拿取物品
     * 
     * @param itemName 物品名称
     * @return 操作结果信息
     */
    String takeItem(String itemName);
    
    /**
     * 放下物品到当前房间
     * 
     * @param itemName 物品名称
     * @return 操作结果信息
     */
    String dropItem(String itemName);
    
    /**
     * 获取玩家背包内容描述
     * 
     * @return 背包内容描述
     */
    String getInventoryString();
    
    /**
     * 初始化游戏
     */
    void initGame();
    
    /**
     * 获取当前房间名称
     * 
     * @return 当前房间名称
     */
    String getCurrentRoomName();
    
    /**
     * 获取当前房间的出口映射
     * 
     * @return 出口方向到房间名称的映射
     */
    Map<String, String> getCurrentRoomExits();
    
    /**
     * 获取当前房间物品列表
     * 
     * @return 物品名称列表
     */
    List<String> getCurrentRoomItems();
    
    /**
     * 获取玩家物品列表
     * 
     * @return 物品名称列表
     */
    List<String> getPlayerItems();
    
    /**
     * 获取玩家当前负重
     * 
     * @return 当前负重
     */
    double getPlayerCurrentWeight();
    
    /**
     * 获取玩家最大负重
     * 
     * @return 最大负重
     */
    double getPlayerMaxWeight();
    
    /**
     * 获取玩家名称
     * 
     * @return 玩家名称
     */
    String getPlayerName();
    
    /**
     * 检查当前房间是否是传送房间
     * 
     * @return 如果是传送房间则返回true，否则返回false
     */
    boolean isInTransportRoom();
    
    /**
     * 尝试从传送房间传送玩家
     * 
     * @return 传送结果信息
     */
    String transportPlayer();
    
    /**
     * 玩家尝试食用物品
     * 
     * @param itemName 物品名称
     * @return 食用结果描述
     */
    String eatItem(String itemName);
}
