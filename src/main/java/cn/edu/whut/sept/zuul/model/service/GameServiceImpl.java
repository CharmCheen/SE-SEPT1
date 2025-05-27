package cn.edu.whut.sept.zuul.model.service;

import cn.edu.whut.sept.zuul.model.entity.Item;
import cn.edu.whut.sept.zuul.model.entity.MagicCookie;
import cn.edu.whut.sept.zuul.model.entity.Player;
import cn.edu.whut.sept.zuul.model.entity.Room;
import cn.edu.whut.sept.zuul.model.entity.TransportRoom;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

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
        TransportRoom magicRoom;
        
        // 创建普通房间
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");
        
        // 创建传送房间
        magicRoom = new TransportRoom("in a mysterious magic room");
        
        // 初始化普通房间出口
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);
        outside.setExit("north", magicRoom); // 添加通往传送房间的出口

        theater.setExit("west", outside);

        pub.setExit("east", outside);
        
        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);
        
        // 设置传送房间的目标房间
        magicRoom.addDestination(pub);      // 先添加pub
        magicRoom.addDestination(lab);      // 再添加lab  
        magicRoom.addDestination(office);   // 再添加office
        magicRoom.addDestination(theater);  // 最后添加theater
        
        // 设置传送房间的出口（这些出口只是显示用，实际走任何方向都会触发随机传送）
        magicRoom.setExit("south", outside);
        
        // 添加物品到房间
        outside.addItem(new Item("bench", "A wooden bench to sit on", 50));
        outside.addItem(new Item("tree", "A tall oak tree", 500));
        
        theater.addItem(new Item("projector", "A digital projector", 15));
        theater.addItem(new Item("screen", "A projection screen", 30));
        
        pub.addItem(new Item("beer", "A pint of beer", 1));
        pub.addItem(new Item("chips", "A bag of chips", 1));
        
        lab.addItem(new Item("computer", "A desktop computer", 25));
        lab.addItem(new Item("book", "A programming textbook", 2));
        
        office.addItem(new Item("desk", "An office desk", 50));
        office.addItem(new Item("pen", "A ballpoint pen", 1));
        
        // 添加物品到传送房间
        magicRoom.addItem(new Item("crystal", "A glowing magical crystal", 5));
        magicRoom.addItem(new Item("potion", "A mysterious potion", 1));
        
        // 随机在一个房间中添加魔法饼干
        List<Room> allRooms = new ArrayList<>();
        allRooms.add(theater);
        allRooms.add(pub);
        allRooms.add(lab);
        allRooms.add(office);
        allRooms.add(magicRoom);
        
        Random random = new Random();
        Room selectedRoom = allRooms.get(random.nextInt(allRooms.size()));
        selectedRoom.addItem(new MagicCookie());
        System.out.println("DEBUG: Magic cookie added to " + selectedRoom.getName());
        
        // 创建玩家并放置在起始房间
        player = new Player(outside, PLAYER_MAX_WEIGHT);
    }
      @Override
    public String getCurrentRoomDescription() {
        Room currentRoom = player.getCurrentRoom();
        return currentRoom.getBasicDescription() + "\n" + currentRoom.getExitString();
    }
    
    @Override
    public String lookAround() {
        return player.getCurrentRoom().getLongDescription();
    }
    
    @Override
    public boolean goRoom(String direction) {
        Room currentRoom = player.getCurrentRoom();
        Room nextRoom = currentRoom.getExit(direction);
        
        if (nextRoom == null) {
            return false;
        }
        
        player.setCurrentRoom(nextRoom);
        
        // 如果进入了传送房间，立即触发传送效果
        if (isInTransportRoom()) {
            transportPlayer();
        }
        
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
    }    @Override
    public String getInventoryString() {
        String playerInventory = player.getInventoryString();
        // 为了兼容测试，将 "Your inventory is empty." 转换为测试期望的格式
        if (playerInventory.equals("Your inventory is empty.")) {
            return "Your inventory is empty.";
        }
        return playerInventory;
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

    @Override
    public boolean isInTransportRoom() {
        return player.getCurrentRoom() instanceof TransportRoom;
    }

    @Override
    public String transportPlayer() {
        Room currentRoom = player.getCurrentRoom();
        
        if (!(currentRoom instanceof TransportRoom)) {
            return "You are not in a transport room.";
        }
        
        TransportRoom transportRoom = (TransportRoom) currentRoom;
        
        // 打印所有可能的传送目的地，帮助调试
        List<Room> destinations = transportRoom.getDestinations();
        System.out.println("DEBUG: 所有可能的传送目的地:");
        for (int i = 0; i < destinations.size(); i++) {
            System.out.println("  - " + i + ": " + destinations.get(i).getName());
        }
        
        Room destination = transportRoom.transportPlayer(player);
        
        if (destination == null) {
            return "The transport room failed to transport you.";
        }
        
        // 清空历史记录，防止返回
        player.clearHistory();
        
        return "You were magically transported to " + destination.getName() + "!";
    }
    
    @Override
    public String eatItem(String itemName) {
        // 从玩家背包中查找物品
        Item item = player.removeItem(itemName);
        
        if (item == null) {
            return "You don't have a " + itemName + " to eat!";
        }
        
        // 检查是否是魔法饼干
        if (item instanceof MagicCookie) {
            MagicCookie cookie = (MagicCookie) item;
            int increase = cookie.getWeightIncrease();
            cookie.use(player);
            return "You ate the magic cookie. Your carrying capacity increased by " 
                   + increase + "kg! New capacity: " + player.getMaxWeight() + "kg.";
        } else {
            // 不是魔法饼干，不能食用
            player.addItem(item); // 将物品放回背包
            return "You can't eat the " + itemName + "!";
        }
    }
}
