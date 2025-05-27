package cn.edu.whut.sept.zuul.model.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

/**
 * 玩家类，表示游戏中的玩家
 */
public class Player {
    private Room currentRoom;        // 玩家当前所在房间
    private List<Item> inventory;    // 玩家的物品背包
    private int maxWeight;           // 玩家最大负重
    private int currentWeight;       // 当前负重
    private Stack<Room> history;     // 玩家行走历史
    private String name;             // 玩家名称

    /**
     * 创建一个新玩家
     * 
     * @param startingRoom 起始房间
     * @param maxWeight 最大负重
     */
    public Player(Room startingRoom, int maxWeight) {
        this.currentRoom = startingRoom;
        this.inventory = new ArrayList<>();
        this.maxWeight = maxWeight;
        this.currentWeight = 0;
        this.history = new Stack<>();
        this.name = "Explorer";  // 默认名称
    }
    
    /**
     * 获取玩家当前所在房间
     * 
     * @return 当前房间
     */
    public Room getCurrentRoom() {
        return currentRoom;
    }
    
    /**
     * 设置玩家当前房间并记录历史
     * 
     * @param room 新房间
     */
    public void setCurrentRoom(Room room) {
        history.push(currentRoom); // 存储旧房间
        currentRoom = room;
    }
    
    /**
     * 返回上一个房间
     * 
     * @return 如果成功返回true，否则返回false
     */
    public boolean goBack() {
        if (history.isEmpty()) {
            return false;
        }
        
        currentRoom = history.pop();
        return true;
    }
    
    /**
     * 向背包添加物品
     * 
     * @param item 要添加的物品
     * @return 如果成功添加返回true，否则返回false
     */
    public boolean addItem(Item item) {
        if (currentWeight + item.getWeight() <= maxWeight) {
            inventory.add(item);
            currentWeight += item.getWeight();
            return true;
        }
        return false;
    }
    
    /**
     * 从背包移除物品
     * 
     * @param itemName 物品名称
     * @return 移除的物品，如果没有该物品返回null
     */
    public Item removeItem(String itemName) {
        for (int i = 0; i < inventory.size(); i++) {
            Item item = inventory.get(i);
            if (item.getName().equals(itemName)) {
                inventory.remove(i);
                currentWeight -= item.getWeight();
                return item;
            }
        }
        return null;
    }
      /**
     * 获取背包中物品的描述
     * 
     * @return 背包物品描述
     */
    public String getInventoryString() {
        if (inventory.isEmpty()) {
            return "Your inventory is empty.";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("You are carrying:");
        
        for (Item item : inventory) {
            sb.append("\n  ").append(item.getName())
              .append(" (").append(item.getDescription())
              .append(", weight: ").append(item.getWeight()).append("kg)");
        }
        
        sb.append("\nTotal weight: ").append(currentWeight)
          .append("/").append(maxWeight).append("kg");
        
        return sb.toString();
    }
    
    /**
     * 获取背包中的物品列表
     * 
     * @return 物品列表
     */
    public List<Item> getInventory() {
        return inventory;
    }
    
    /**
     * 获取当前负重
     * 
     * @return 当前负重
     */
    public int getCurrentWeight() {
        return currentWeight;
    }
    
    /**
     * 获取最大负重
     * 
     * @return 最大负重
     */
    public int getMaxWeight() {
        return maxWeight;
    }
    
    /**
     * 增加最大负重
     * 
     * @param amount 增加的数量
     */
    public void increaseMaxWeight(int amount) {
        maxWeight += amount;
    }
    
    /**
     * 获取玩家名称
     * 
     * @return 玩家名称
     */
    public String getName() {
        return name;
    }
    
    /**
     * 设置玩家名称
     * 
     * @param name 玩家名称
     */
    public void setName(String name) {
        this.name = name;
    }
    
    /**
     * 清空玩家的移动历史记录
     * 当玩家通过传送房间移动后，不应该能够返回
     */
    public void clearHistory() {
        history.clear();
    }
}
