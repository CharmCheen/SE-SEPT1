package cn.edu.whut.sept.zuul.model.service;

import java.util.List;
import cn.edu.whut.sept.zuul.model.entity.Item;
import cn.edu.whut.sept.zuul.model.entity.Player;
import cn.edu.whut.sept.zuul.model.entity.Room;

/**
 * 玩家服务实现类，提供玩家相关操作的具体实现
 */
public class PlayerServiceImpl implements PlayerService {
    
    @Override
    public Player createPlayer(Room startingRoom, int maxWeight) {
        return new Player(startingRoom, maxWeight);
    }
    
    @Override
    public void moveToRoom(Player player, Room room) {
        if (player != null && room != null) {
            player.setCurrentRoom(room);
        }
    }
    
    @Override
    public boolean goBack(Player player) {
        if (player != null) {
            return player.goBack();
        }
        return false;
    }
    
    @Override
    public boolean addItem(Player player, Item item) {
        if (player != null && item != null) {
            return player.addItem(item);
        }
        return false;
    }
    
    @Override
    public Item removeItem(Player player, String itemName) {
        if (player != null && itemName != null) {
            return player.removeItem(itemName);
        }
        return null;
    }
    
    @Override
    public List<Item> getInventory(Player player) {
        if (player != null) {
            return player.getInventory();
        }
        return null;
    }
    
    @Override
    public Room getCurrentRoom(Player player) {
        if (player != null) {
            return player.getCurrentRoom();
        }
        return null;
    }
    
    @Override
    public String getInventoryString(Player player) {
        if (player != null) {
            return player.getInventoryString();
        }
        return "";
    }

    @Override
    public void clearHistory(Player player) {
        
        throw new UnsupportedOperationException("Unimplemented method 'clearHistory'");
    }
}
