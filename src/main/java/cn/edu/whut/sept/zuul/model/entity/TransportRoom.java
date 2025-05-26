package cn.edu.whut.sept.zuul.model.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 传送房间类，表示游戏中的特殊房间
 * 
 * 传送房间具有随机传送玩家到其他房间的功能
 */
public class TransportRoom extends Room {
    private List<Room> destinations; // 可传送到的目标房间列表
    
    /**
     * 创建一个传送房间
     * 
     * @param description 房间描述
     */
    public TransportRoom(String description) {
        super(description);
        this.destinations = new ArrayList<>();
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
     * 使用ThreadLocalRandom而非成员Random对象，确保更好的随机性
     * 
     * @return 随机选择的目标房间，如果没有目标房间则返回null
     */
    public Room getRandomDestination() {
        if (destinations.isEmpty()) {
            return null;
        }
        
        // 使用ThreadLocalRandom替代成员Random对象
        int index = ThreadLocalRandom.current().nextInt(destinations.size());
        
        // 输出调试信息，帮助排查问题
        Room selectedRoom = destinations.get(index);
        System.out.println("DEBUG: 随机传送目的地 - " + selectedRoom.getName() + 
                           " (索引: " + index + ", 总目的地数: " + destinations.size() + ")");
        
        return selectedRoom;
    }
    
    /**
     * 传送玩家到随机目标房间
     * 
     * @param player 要传送的玩家
     * @return 传送成功返回目标房间，失败返回null
     */
    public Room transportPlayer(Player player) {
        Room destination = getRandomDestination();
        if (destination != null) {
            // 设置玩家当前房间为目标房间
            player.setCurrentRoom(destination);
            // 清空历史记录，使玩家无法返回
            player.clearHistory();
            return destination;
        }
        return null;
    }
    
    /**
     * 重写getExit方法，当玩家尝试离开时随机传送
     * 注意：这个方法在GameServiceImpl的goRoom方法中被调用
     * 
     * @param direction 方向（对传送房间无效）
     * @return 随机选择的目标房间
     */
    @Override
    public Room getExit(String direction) {
        // 传送房间支持常规出口，但在GameServiceImpl.goRoom中
        // 会检测到传送房间并触发传送效果
        return super.getExit(direction);
    }
    
    /**
     * 获取传送房间的详细描述
     * 
     * @return 包含传送功能说明的房间描述
     */
    @Override
    public String getLongDescription() {
        String description = super.getLongDescription();
        description += "\nThis is a magical transport room. When you leave this room in any direction, you'll be transported to a random location!";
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
    
    /**
     * 检查房间是否是传送房间
     * 
     * @param room 要检查的房间
     * @return 如果是传送房间则返回true，否则返回false
     */
    public static boolean isTransportRoom(Room room) {
        return room instanceof TransportRoom;
    }
}
