package cn.edu.whut.sept.zuul.model.service;

import cn.edu.whut.sept.zuul.model.entity.Item;
import cn.edu.whut.sept.zuul.model.entity.Player;
import cn.edu.whut.sept.zuul.model.entity.Room;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * GameService接口的实现类，提供游戏核心功能
 */
public class GameServiceImpl implements GameService {
    private Player player;
    private final int PLAYER_MAX_WEIGHT = 100;
    
    /**
     * 创建一个新的游戏服务实例
     */
    public GameServiceImpl() {
        initGame();
    }
    
    @Override
    public void initGame() {
        // 创建房间
        Room outside, theater, pub, lab, office;
        
        // create the rooms
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");
        
        // initialise room exits
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);

        pub.setExit("east", outside);
        
        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);
        
        // add items to rooms
        outside.addItem(new Item("bench", "A wooden bench to sit on", 50));
        outside.addItem(new Item("tree", "A tall oak tree", 500));
        
        theater.addItem(new Item("projector", "A digital projector", 15));
        theater.addItem(new Item("screen", "A projection screen", 30));
        
        pub.addItem(new Item("beer", "A pint of beer", 1));
        pub.addItem(new Item("chips", "A bag of chips", 1));
        
        lab.addItem(new Item("computer", "A desktop computer", 25));
        lab.addItem(new Item("book", "A programming textbook", 2));
        
        office.addItem(new Item("desk", "An office desk", 80));
        office.addItem(new Item("pen", "A ballpoint pen", 1));
        
        // create player in the starting room
        player = new Player(outside, PLAYER_MAX_WEIGHT);
    }
    
    @Override
    public String getCurrentRoomDescription() {
        return player.getCurrentRoom().getBasicDescription();
    }
    
    @Override
    public String lookAround() {
        return player.getCurrentRoom().getLongDescription();
    }
    
    @Override
    public boolean goRoom(String direction) {
        Room nextRoom = player.getCurrentRoom().getExit(direction);
        if (nextRoom == null) {
            return false;
        }
        
        player.setCurrentRoom(nextRoom);
        return true;
    }
    
    @Override
    public boolean goBack() {
        return player.goBack();
    }
    
    @Override
    public String takeItem(String itemName) {
        Room currentRoom = player.getCurrentRoom();
        Item item = currentRoom.getItem(itemName);
        
        if (item == null) {
            return "There is no " + itemName + " here!";
        }
        
        if (player.addItem(item)) {
            currentRoom.removeItem(item);
            return "You picked up the " + itemName + ".";
        } else {
            return "The " + itemName + " is too heavy to carry!";
        }
    }
    
    @Override
    public String dropItem(String itemName) {
        Item item = player.removeItem(itemName);
        
        if (item == null) {
            return "You don't have a " + itemName + "!";
        }
        
        player.getCurrentRoom().addItem(item);
        return "You dropped the " + itemName + ".";
    }
    
    @Override
    public String getInventoryString() {
        return player.getInventoryString();
    }
    
    @Override
    public String getCurrentRoomName() {
        Room room = player.getCurrentRoom();
        return room != null ? room.getName() : "Unknown";
    }
    
    @Override
    public Map<String, String> getCurrentRoomExits() {
        Room room = player.getCurrentRoom();
        Map<String, String> exitNames = new HashMap<>();
        
        if (room != null) {
            for (String direction : room.getExitDirections()) {
                Room exitRoom = room.getExit(direction);
                exitNames.put(direction, exitRoom.getName());
            }
        }
        
        return exitNames;
    }
    
    @Override
    public List<String> getCurrentRoomItems() {
        Room room = player.getCurrentRoom();
        List<String> itemNames = new ArrayList<>();
        
        if (room != null) {
            for (Item item : room.getItems()) {
                itemNames.add(item.getName() + " (" + item.getWeight() + "kg)");
            }
        }
        
        return itemNames;
    }
    
    @Override
    public List<String> getPlayerItems() {
        List<String> itemNames = new ArrayList<>();
        
        for (Item item : player.getInventory()) {
            itemNames.add(item.getName() + " (" + item.getWeight() + "kg)");
        }
        
        return itemNames;
    }
    
    @Override
    public double getPlayerCurrentWeight() {
        return player.getCurrentWeight();
    }
    
    @Override
    public double getPlayerMaxWeight() {
        return player.getMaxWeight();
    }
    
    @Override
    public String getPlayerName() {
        return "Explorer"; // 目前是硬编码的名字，可以改进为可配置
    }
}
