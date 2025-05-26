package cn.edu.whut.sept.zuul.model.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TransportRoom类的单元测试
 */
public class TransportRoomTest {
    private TransportRoom transportRoom;
    private Room destination1;
    private Room destination2;
    private Player player;
    
    @BeforeEach
    public void setUp() {
        // 创建传送房间和目标房间
        transportRoom = new TransportRoom("Magic Transport Room");
        destination1 = new Room("Destination Room 1");
        destination2 = new Room("Destination Room 2");
        
        // 添加传送目标
        transportRoom.addDestination(destination1);
        transportRoom.addDestination(destination2);
        
        // 初始化玩家，最大负重为50
        player = new Player(transportRoom, 50);
    }
    
    @Test
    public void testAddAndGetDestinations() {
        // 测试添加和获取目标房间
        List<Room> destinations = transportRoom.getDestinations();
        assertEquals(2, destinations.size());
        assertTrue(destinations.contains(destination1));
        assertTrue(destinations.contains(destination2));
    }
    
    @Test
    public void testRemoveDestination() {
        // 测试移除目标房间
        transportRoom.removeDestination(destination1);
        List<Room> destinations = transportRoom.getDestinations();
        assertEquals(1, destinations.size());
        assertFalse(destinations.contains(destination1));
        assertTrue(destinations.contains(destination2));
    }
    
    @Test
    public void testGetRandomDestination() {
        // 测试获取随机目标房间
        Room randomDest = transportRoom.getRandomDestination();
        assertNotNull(randomDest);
        assertTrue(randomDest == destination1 || randomDest == destination2);
        
        // 测试没有目标时返回null
        TransportRoom emptyRoom = new TransportRoom("Empty Transport Room");
        assertNull(emptyRoom.getRandomDestination());
    }
    
    @Test
    public void testTransportPlayer() {
        // 玩家从正常房间进入传送房间
        Room startRoom = new Room("Start Room");
        player.setCurrentRoom(startRoom);
        player.setCurrentRoom(transportRoom);
        
        // 执行传送
        Room destination = transportRoom.transportPlayer(player);
        
        // 验证传送结果
        assertNotNull(destination);
        assertTrue(destination == destination1 || destination == destination2);
        assertEquals(destination, player.getCurrentRoom());
        
        // 验证历史记录已清空
        assertFalse(player.goBack());
    }
    
    @Test
    public void testIsTransportRoom() {
        // 测试检查房间类型
        assertTrue(TransportRoom.isTransportRoom(transportRoom));
        assertFalse(TransportRoom.isTransportRoom(destination1));
    }
    
    @Test
    public void testGetLongDescription() {
        // 测试传送房间描述包含特殊信息
        String description = transportRoom.getLongDescription();
        assertTrue(description.contains("magical transport room"));
        assertTrue(description.contains("Possible destinations: 2 rooms"));
    }
}
