package cn.edu.whut.sept.zuul.model.service;

import java.util.List;
import cn.edu.whut.sept.zuul.model.entity.Room;
import cn.edu.whut.sept.zuul.model.entity.Item;

/**
 * 房间服务接口，定义房间相关操作
 */
public interface RoomService {
    
    /**
     * 创建一个新房间
     * 
     * @param description 房间描述
     * @return 创建的房间
     */
    Room createRoom(String description);
    
    /**
     * 设置房间出口
     * 
     * @param room 源房间
     * @param direction 出口方向
     * @param neighbor 目标房间
     */
    void setExit(Room room, String direction, Room neighbor);
    
    /**
     * 向房间添加物品
     * 
     * @param room 目标房间
     * @param item 添加的物品
     */
    void addItem(Room room, Item item);
    
    /**
     * 从房间中移除物品
     * 
     * @param room 目标房间
     * @param itemName 物品名称
     * @return 移除的物品，如果不存在则返回null
     */
    Item removeItem(Room room, String itemName);
    
    /**
     * 获取房间中所有物品
     * 
     * @param room 目标房间
     * @return 物品列表
     */
    List<Item> getItems(Room room);
    
    /**
     * 获取房间简短描述
     * 
     * @param room 目标房间
     * @return 房间描述
     */
    String getShortDescription(Room room);
    
    /**
     * 获取房间详细描述
     * 
     * @param room 目标房间
     * @return 房间详细描述
     */
    String getLongDescription(Room room);
}
