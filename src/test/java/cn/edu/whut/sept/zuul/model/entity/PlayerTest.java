package cn.edu.whut.sept.zuul.model.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Player类的单元测试
 */
public class PlayerTest {
    private Player player;
    private Room startingRoom;
    private Room secondRoom;
    private Item lightItem;
    private Item heavyItem;
    
    @BeforeEach
    public void setUp() {
        // 创建测试房间和物品
        startingRoom = new Room("Starting Room");
        secondRoom = new Room("Second Room");
        startingRoom.setExit("north", secondRoom);
        secondRoom.setExit("south", startingRoom);
        
        lightItem = new Item("book", "A small book", 5);
        heavyItem = new Item("anvil", "A heavy anvil", 200);
        
        // 初始化玩家，最大负重为100
        player = new Player(startingRoom, 100);
    }
    
    @Test
    public void testGetCurrentRoom() {
        // 验证初始房间设置正确
        assertEquals(startingRoom, player.getCurrentRoom());
    }
    
    @Test
    public void testSetCurrentRoom() {
        // 测试移动到新房间并记录历史
        player.setCurrentRoom(secondRoom);
        assertEquals(secondRoom, player.getCurrentRoom());
    }
    
    @Test
    public void testGoBack() {
        // 测试返回上一个房间
        player.setCurrentRoom(secondRoom); // 移动到第二个房间
        assertTrue(player.goBack()); // 应该能返回
        assertEquals(startingRoom, player.getCurrentRoom()); // 确认返回到起始房间
        
        // 当没有历史时应该返回false
        assertFalse(player.goBack());
    }
    
    @Test
    public void testAddItem() {
        // 测试添加物品到背包
        assertTrue(player.addItem(lightItem));
        assertEquals(1, player.getInventory().size());
        
        // 测试添加超重物品
        assertFalse(player.addItem(heavyItem));
        assertEquals(1, player.getInventory().size()); // 物品数量应该不变
    }
    
    @Test
    public void testRemoveItem() {
        // 添加物品
        player.addItem(lightItem);
        
        // 测试移除存在的物品
        Item removed = player.removeItem("book");
        assertNotNull(removed);
        assertEquals("book", removed.getName());
        assertTrue(player.getInventory().isEmpty());
        
        // 测试移除不存在的物品
        removed = player.removeItem("nonexistent");
        assertNull(removed);
    }
    
    @Test
    public void testGetInventory() {
        // 确认初始背包为空
        assertTrue(player.getInventory().isEmpty());
        
        // 添加物品并检查背包
        player.addItem(lightItem);
        assertEquals(1, player.getInventory().size());
        assertEquals(lightItem, player.getInventory().get(0));
    }
    
    @Test
    public void testGetInventoryString() {
        // 测试空背包描述
        String emptyInventory = player.getInventoryString();
        assertTrue(emptyInventory.contains("Your inventory is empty"));
        
        // 测试有物品时的描述
        player.addItem(lightItem);
        String inventoryWithItem = player.getInventoryString();
        assertTrue(inventoryWithItem.contains("book"));
        assertTrue(inventoryWithItem.contains("A small book"));
        assertTrue(inventoryWithItem.contains("weight: 5"));
    }
    
    @Test
    public void testWeightCalculation() {
        // 确认初始重量为0
        assertEquals(0, player.getCurrentWeight());
        
        // 添加物品并确认重量更新
        player.addItem(lightItem); // weight 5
        assertEquals(5, player.getCurrentWeight());
        
        // 添加第二个物品
        Item secondItem = new Item("pen", "A writing pen", 2);
        player.addItem(secondItem);
        assertEquals(7, player.getCurrentWeight());
        
        // 移除物品后重量应该减少
        player.removeItem("book");
        assertEquals(2, player.getCurrentWeight());
    }
    
    @Test
    public void testIncreaseMaxWeight() {
        // 记录初始最大负重
        double originalMaxWeight = player.getMaxWeight();
        
        // 增加最大负重
        player.increaseMaxWeight(10);
        
        // 验证最大负重增加了
        assertEquals(originalMaxWeight + 10, player.getMaxWeight());
        
        // 测试负增量(不应减少最大负重)
        player.increaseMaxWeight(-5);
        assertEquals(originalMaxWeight + 5, player.getMaxWeight());
    }
    
    @Test
    public void testAddItemWithIncreasedCapacity() {
        // 首先尝试添加接近最大负重的物品
        Item heavyItem = new Item("safe", "A heavy safe", 90);
        assertTrue(player.addItem(heavyItem));
        
        // 增加最大负重
        player.increaseMaxWeight(20);
        
        // 现在尝试添加原本会超重的物品
        Item anotherHeavyItem = new Item("statue", "A marble statue", 25);
        assertTrue(player.addItem(anotherHeavyItem));
        
        // 验证两个物品都在背包中
        assertEquals(2, player.getInventory().size());
        assertEquals(115, player.getCurrentWeight());
    }
}
