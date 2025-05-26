package cn.edu.whut.sept.zuul.model.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 传送房间类，表示游戏中的特殊房间
 * 
 * 传送房间具有随机传送玩家到其他房间的功能
 */
public class TransportRoom extends Room {
    private List<Room> destinations; // 可传送到的目标房间列表
    private Random random; // 随机数生成器
    
    /**
     * 创建一个传送房间
     * 
     * @param description 房间描述
     */
    public TransportRoom(String description) {
        super(description);
        this.destinations = new ArrayList<>();
        this.random = new Random();
    }
    
    /**
     * 添加传送目标房间
     * 
     * @param destination 目标房间
     */
    public void addDestination(Room destination) {
        if (destination != null && !destinations.contains(destination)) {
            destinations.add(destination);
        }
    }
    
    /**
     * 移除传送目标房间
     * 
     * @param destination 要移除的目标房间
     */
    public void removeDestination(Room destination) {
        destinations.remove(destination);
    }
    
    /**
     * 获取随机传送目标房间
     * 
     * @return 随机选择的目标房间，如果没有目标房间则返回null
     */
    public Room getRandomDestination() {
        if (destinations.isEmpty()) {
            return null;
        }
        int index = random.nextInt(destinations.size());
        return destinations.get(index);
    }
    
    /**
     * 重写getExit方法，当玩家尝试离开时随机传送
     * 
     * @param direction 方向（对传送房间无效）
     * @return 随机选择的目标房间
     */
    @Override
    public Room getExit(String direction) {
        // 传送房间忽略方向，总是随机传送
        Room destination = getRandomDestination();
        return destination != null ? destination : super.getExit(direction);
    }
    
    /**
     * 获取传送房间的详细描述
     * 
     * @return 包含传送功能说明的房间描述
     */
    @Override
    public String getLongDescription() {
        String description = super.getLongDescription();
        description += "\nThis is a magical transport room. Any exit will transport you to a random location!";
        if (!destinations.isEmpty()) {
            description += "\nPossible destinations: " + destinations.size() + " rooms";
        }
        return description;
    }
    
    /**
     * 获取目标房间列表
     * 
     * @return 目标房间列表的副本
     */
    public List<Room> getDestinations() {
        return new ArrayList<>(destinations);
    }
}
