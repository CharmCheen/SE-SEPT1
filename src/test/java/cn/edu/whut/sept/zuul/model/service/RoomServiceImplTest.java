package cn.edu.whut.sept.zuul.model.service;

import cn.edu.whut.sept.zuul.model.entity.Item;
import cn.edu.whut.sept.zuul.model.entity.Room;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * RoomServiceImpl类的单元测试
 */
public class RoomServiceImplTest {
    private RoomService roomService;
    private Room testRoom;
    private Item testItem;
    
    @BeforeEach
    public void setUp() {
        roomService = new RoomServiceImpl();
        testRoom = roomService.createRoom("Test Room");
        testItem = new Item("key", "A golden key", 1);
    }
    
    @Test
    public void testCreateRoom() {
        Room room = roomService.createRoom("New Room");
        assertNotNull(room);
        assertEquals("New Room", room.getShortDescription());
    }
    
    @Test
    public void testSetExit() {
        // 创建两个房间并设置出口
        Room room1 = roomService.createRoom("Room 1");
        Room room2 = roomService.createRoom("Room 2");
        
        roomService.setExit(room1, "north", room2);
        
        // 验证出口设置成功
        assertEquals(room2, room1.getExit("north"));
        
        // 测试空参数
        roomService.setExit(null, "east", room2); // 应该安全地忽略
        roomService.setExit(room1, "west", null); // 应该安全地忽略
    }
    
    @Test
    public void testAddItem() {
        // 添加物品到房间
        roomService.addItem(testRoom, testItem);
        
        // 验证物品添加成功
        List<Item> items = roomService.getItems(testRoom);
        assertEquals(1, items.size());
        assertEquals("key", items.get(0).getName());
        
        // 测试空参数
        roomService.addItem(null, testItem); // 应该安全地忽略
        roomService.addItem(testRoom, null); // 应该安全地忽略
    }
    
    @Test
    public void testRemoveItem() {
        // 先添加物品
        roomService.addItem(testRoom, testItem);
        
        // 移除物品
        Item removed = roomService.removeItem(testRoom, "key");
        
        // 验证移除成功
        assertNotNull(removed);
        assertEquals("key", removed.getName());
        assertTrue(roomService.getItems(testRoom).isEmpty());
        
        // 测试移除不存在的物品
        Item notFound = roomService.removeItem(testRoom, "nonexistent");
        assertNull(notFound);
        
        // 测试空参数
        assertNull(roomService.removeItem(null, "key"));
        assertNull(roomService.removeItem(testRoom, null));
    }
    
    @Test
    public void testGetItems() {
        // 确认初始状态为空
        assertTrue(roomService.getItems(testRoom).isEmpty());
        
        // 添加物品
        roomService.addItem(testRoom, testItem);
        Item secondItem = new Item("book", "A dusty book", 2);
        roomService.addItem(testRoom, secondItem);
        
        // 验证物品列表
        List<Item> items = roomService.getItems(testRoom);
        assertEquals(2, items.size());
        assertTrue(items.contains(testItem));
        assertTrue(items.contains(secondItem));
        
        // 测试空参数
        assertNull(roomService.getItems(null));
    }
    
    @Test
    public void testGetShortDescription() {
        assertEquals("Test Room", roomService.getShortDescription(testRoom));
        
        // 测试空参数
        assertEquals("", roomService.getShortDescription(null));
    }
    
    @Test
    public void testGetLongDescription() {
        // 验证长描述包含房间描述和出口信息
        String description = roomService.getLongDescription(testRoom);
        assertTrue(description.contains("Test Room"));
        assertTrue(description.contains("Exits:"));
        
        // 添加物品后，长描述应该包含物品信息
        roomService.addItem(testRoom, testItem);
        description = roomService.getLongDescription(testRoom);
        assertTrue(description.contains("key"));
        
        // 测试空参数
        assertEquals("", roomService.getLongDescription(null));
    }
}
