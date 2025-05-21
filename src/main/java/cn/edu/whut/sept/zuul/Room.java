package cn.edu.whut.sept.zuul;

import java.util.Set;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;

public class Room
{
    private String description;
    private HashMap<String, Room> exits;        // stores exits of this room.
    private List<String> items;                // stores items in this room

    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
        items = new ArrayList<>();              // 初始化物品列表
    }

    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }
    
    /**
     * 向房间添加物品
     * @param itemName 物品名称
     */
    public void addItem(String itemName) {
        items.add(itemName);
    }
    
    /**
     * 获取房间内的所有物品
     * @return 物品列表
     */
    public List<String> getItems() {
        return new ArrayList<>(items);
    }

    public String getShortDescription()
    {
        return description;
    }

    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString() + "\n" + getItemString();
    }

    private String getExitString()
    {
        String returnString = "Exits:";
        Set<String> keys = exits.keySet();
        for(String exit : keys) {
            returnString += " " + exit;
        }
        return returnString;
    }
    
    /**
     * 获取物品列表的字符串表示
     * @return 物品列表字符串
     */
    private String getItemString() {
        if (items.isEmpty()) {
            return "There are no items in this room.";
        }
        StringBuilder returnString = new StringBuilder("Items in this room:");
        for (String item : items) {
            returnString.append(" ").append(item);
        }
        return returnString.toString();
    }

    public Room getExit(String direction)
    {
        return exits.get(direction);
    }
}


