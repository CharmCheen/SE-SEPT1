package cn.edu.whut.sept.zuul.model.service;

import java.util.List;
import cn.edu.whut.sept.zuul.model.entity.Item;
import cn.edu.whut.sept.zuul.model.entity.Player;
import cn.edu.whut.sept.zuul.model.entity.Room;

/**
 * 玩家服务接口，定义玩家相关操作
 */
public interface PlayerService {
    
    /**
     * 创建一个新玩家
     * 
     * @param startingRoom 起始房间
     * @param maxWeight 最大负重
     * @return 创建的玩家
     */
    Player createPlayer(Room startingRoom, int maxWeight);
    
    /**
     * 玩家移动到新房间
     * 
     * @param player 玩家
     * @param room 目标房间
     */
    void moveToRoom(Player player, Room room);
    
    /**
     * 玩家返回上一个房间
     * 
     * @param player 玩家
     * @return 如果成功返回true，否则返回false
     */
    boolean goBack(Player player);
    
    /**
     * 向玩家背包添加物品
     * 
     * @param player 玩家
     * @param item 物品
     * @return 如果添加成功返回true，否则返回false
     */
    boolean addItem(Player player, Item item);
    
    /**
     * 从玩家背包移除物品
     * 
     * @param player 玩家
     * @param itemName 物品名称
     * @return 移除的物品，如果不存在返回null
     */
    Item removeItem(Player player, String itemName);
    
    /**
     * 获取玩家背包中的物品
     * 
     * @param player 玩家
     * @return 物品列表
     */
    List<Item> getInventory(Player player);
    
    /**
     * 获取玩家当前所在房间
     * 
     * @param player 玩家
     * @return 当前房间
     */
    Room getCurrentRoom(Player player);
    
    /**
     * 获取玩家背包描述
     * 
     * @param player 玩家
     * @return 背包描述
     */
    String getInventoryString(Player player);
    
    /**
     * 清空玩家的移动历史记录
     * 
     * @param player 玩家
     */
    void clearHistory(Player player);
}
