package cn.edu.whut.sept.zuul.model.service;

import java.util.List;
import cn.edu.whut.sept.zuul.model.entity.Room;
import cn.edu.whut.sept.zuul.model.entity.Item;

/**
 * 房间服务实现类，提供房间相关操作的具体实现
 */
public class RoomServiceImpl implements RoomService {
    
    @Override
    public Room createRoom(String description) {
        return new Room(description);
    }
    
    @Override
    public void setExit(Room room, String direction, Room neighbor) {
        if (room != null && neighbor != null) {
            room.setExit(direction, neighbor);
        }
    }
    
    @Override
    public void addItem(Room room, Item item) {
        if (room != null && item != null) {
            room.addItem(item);
        }
    }
    
    @Override
    public Item removeItem(Room room, String itemName) {
        if (room != null && itemName != null) {
            Item item = room.getItem(itemName);
            if (item != null) {
                room.removeItem(item);
                return item;
            }
        }
        return null;
    }
    
    @Override
    public List<Item> getItems(Room room) {
        if (room != null) {
            return room.getItems();
        }
        return null;
    }
      @Override
    public String getShortDescription(Room room) {
        if (room != null) {
            return room.getBasicDescription();
        }
        return "";
    }
    
    @Override
    public String getLongDescription(Room room) {
        if (room != null) {
            return room.getLongDescription();
        }
        return "";
    }
}
