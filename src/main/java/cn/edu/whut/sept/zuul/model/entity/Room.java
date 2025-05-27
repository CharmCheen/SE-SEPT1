package cn.edu.whut.sept.zuul.model.entity;

import java.util.Set;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;

/**
 * 房间类，表示游戏中的一个位置
 */
public class Room {
    private String description;
    private String name;
    private HashMap<String, Room> exits;        // stores exits of this room.
    private List<Item> items;                  // stores items in this room
    
    /**
     * 创建一个房间，描述房间的特征
     * @param description 房间的描述
     */
    public Room(String description) {
        this.description = description;
        // 从描述中提取名称
        this.name = description.replaceAll("^in (a|the) ", "").replaceAll("^outside (a|the) ", "");
        exits = new HashMap<>();
        items = new ArrayList<>();              // initialize items list
    }

    /**
     * 设置房间的出口方向
     * @param direction 出口方向
     * @param neighbor 相邻房间
     */
    public void setExit(String direction, Room neighbor) {
        exits.put(direction, neighbor);
    }
    
    /**
     * 向房间添加物品
     * @param item 要添加的物品
     */
    public void addItem(Item item) {
        items.add(item);
    }
    
    /**
     * 获取房间中的物品列表
     * @return 物品列表
     */
    public List<Item> getItems() {
        return items;
    }
    
    /**
     * 从房间移除物品
     * @param item 要移除的物品
     * @return 成功移除返回true，否则返回false
     */
    public boolean removeItem(Item item) {
        return items.remove(item);
    }
    
    /**
     * 根据名称获取房间中的物品
     * @param name 物品名称
     * @return 找到的物品，如果没找到则返回null
     */
    public Item getItem(String name) {
        for (Item item : items) {
            if (item.getName().equals(name)) {
                return item;
            }
        }
        return null;
    }
    
    /**
     * 获取指定方向的相邻房间
     * @param direction 方向
     * @return 相邻房间，如果指定方向没有出口则返回null
     */
    public Room getExit(String direction) {
        return exits.get(direction);
    }

    /**
     * 获取房间的基本描述
     * @return 房间的基本描述
     */
    public String getBasicDescription() {
        return "You are " + description;
    }
    
    /**
     * 获取该房间的所有出口方向
     * @return 出口方向字符串
     */
    public String getExitString() {
        String returnString = "Exits:";
        Set<String> keys = exits.keySet();
        for(String exit : keys) {
            returnString += " " + exit;
        }
        return returnString;
    }
    
    /**
     * 获取所有出口方向的集合
     * @return 出口方向的集合
     */
    public Set<String> getExitDirections() {
        return exits.keySet();
    }
    
    /**
     * 获取房间的详细描述，包括描述、出口和物品
     * @return 房间的详细描述
     */    public String getLongDescription() {
        String returnString = getBasicDescription();
        returnString += "\n" + getExitString();
        
        // 添加物品描述
        if (!items.isEmpty()) {
            returnString += "\nItems in this room:";
            for (Item item : items) {
                returnString += "\n  " + item.getName() + " (" + item.getDescription() + ", " + item.getWeight() + "kg)";
            }
        } else {
            returnString += "\nNo items in this room";
        }
        
        return returnString;
    }
    
    /**
     * 获取房间名称
     * @return 房间名称
     */
    public String getName() {
        return name;
    }
    
    /**
     * 设置房间名称
     * @param name 房间名称
     */
    public void setName(String name) {
        this.name = name;
    }
}
