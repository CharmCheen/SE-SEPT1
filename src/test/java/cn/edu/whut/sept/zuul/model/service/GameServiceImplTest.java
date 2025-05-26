package cn.edu.whut.sept.zuul.model.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * GameServiceImpl类的单元测试
 */
public class GameServiceImplTest {
    private GameService gameService;
    
    @BeforeEach
    public void setUp() {
        gameService = new GameServiceImpl();
    }
    
    @Test
    public void testInitGame() {
        // 重新初始化游戏
        gameService.initGame();
        
        // 验证初始状态
        assertNotNull(gameService.getCurrentRoomDescription());
        assertTrue(gameService.getCurrentRoomDescription().contains("outside the main entrance"));
    }
    
    @Test
    public void testGetCurrentRoomDescription() {
        String description = gameService.getCurrentRoomDescription();
        assertNotNull(description);
        assertTrue(description.contains("You are"));
        assertTrue(description.contains("Exits:"));
    }
    
    @Test
    public void testLookAround() {
        String description = gameService.lookAround();
        assertNotNull(description);
        assertTrue(description.contains("You are"));
        assertTrue(description.contains("Exits:"));
        
        // lookAround应该包含物品信息
        boolean containsItems = description.contains("Items in this room") ||
                               description.contains("No items in this room");
        assertTrue(containsItems);
    }
    
    @Test
    public void testGoRoom() {
        // 测试移动到有效房间
        String initialRoom = gameService.getCurrentRoomDescription();
        boolean moved = gameService.goRoom("east"); // 从起始外面移动到lecture theater
        assertTrue(moved);
        
        String newRoom = gameService.getCurrentRoomDescription();
        assertNotEquals(initialRoom, newRoom);
        assertTrue(newRoom.contains("lecture theater"));
        
        // 测试移动到无效方向
        boolean invalidMove = gameService.goRoom("up");
        assertFalse(invalidMove);
    }
    
    @Test
    public void testGoBack() {
        // 首先移动到另一个房间
        gameService.goRoom("east");
        
        // 然后测试返回
        boolean wentBack = gameService.goBack();
        assertTrue(wentBack);
        
        // 验证回到了起始房间
        String description = gameService.getCurrentRoomDescription();
        assertTrue(description.contains("outside the main entrance"));
        
        // 测试没有历史时的返回
        gameService.initGame(); // 重新初始化游戏
        boolean noHistory = gameService.goBack();
        assertFalse(noHistory);
    }
    
    @Test
    public void testTakeItem() {
        // 尝试拿取存在的物品
        String result = gameService.takeItem("bench");
        assertTrue(result.contains("picked up"));
        
        // 验证背包中有该物品
        String inventory = gameService.getInventoryString();
        assertTrue(inventory.contains("bench"));
        
        // 尝试拿取不存在的物品
        result = gameService.takeItem("unicorn");
        assertTrue(result.contains("no unicorn here"));
        
        // 尝试拿取超重的物品（如tree，重量500）
        result = gameService.takeItem("tree");
        assertTrue(result.contains("too heavy"));
    }
    
    @Test
    public void testDropItem() {
        // 首先拿取一个物品
        gameService.takeItem("bench");
        
        // 然后放下这个物品
        String result = gameService.dropItem("bench");
        assertTrue(result.contains("dropped"));
        
        // 验证背包中没有该物品
        String inventory = gameService.getInventoryString();
        assertFalse(inventory.contains("bench"));
        
        // 当前房间应该有该物品
        String roomDescription = gameService.lookAround();
        assertTrue(roomDescription.contains("bench"));
        
        // 尝试放下不存在的物品
        result = gameService.dropItem("unicorn");
        assertTrue(result.contains("don't have"));
    }
    
    @Test
    public void testGetInventoryString() {
        // 初始状态应该是空背包
        String inventory = gameService.getInventoryString();
        assertTrue(inventory.contains("inventory is empty"));
        
        // 拿取物品后背包不为空
        gameService.takeItem("bench");
        inventory = gameService.getInventoryString();
        assertFalse(inventory.contains("inventory is empty"));
        assertTrue(inventory.contains("bench"));
        assertTrue(inventory.contains("weight:"));
    }
}
