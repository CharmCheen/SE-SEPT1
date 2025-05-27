package cn.edu.whut.sept.zuul.controller.commands;

import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.view.GameView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ItemsCommand类的单元测试
 */
public class ItemsCommandTest {
    private ItemsCommand command;
    private GameService gameServiceMock;
    private GameView viewMock;
    
    @BeforeEach
    public void setUp() {
        command = new ItemsCommand();
        gameServiceMock = Mockito.mock(GameService.class);
        viewMock = Mockito.mock(GameView.class);
    }
    
    @Test
    public void testExecute_WithSecondWord() {
        // 测试有第二个词的情况 - 应该提示用户
        command.setSecondWord("test");
        boolean result = command.execute(gameServiceMock, viewMock);
        
        // 验证结果
        assertFalse(result); // 游戏应该继续
        Mockito.verify(viewMock).showMessage("Just type 'items' to see room and inventory items.");
        // 不应该调用其他服务方法
        Mockito.verify(gameServiceMock, Mockito.never()).getCurrentRoomItems();
    }
    
    @Test
    public void testExecute_EmptyRoomAndInventory() {
        // 模拟空房间和空背包
        Mockito.when(gameServiceMock.getCurrentRoomItems()).thenReturn(Collections.emptyList());
        Mockito.when(gameServiceMock.getPlayerItems()).thenReturn(Collections.emptyList());
        Mockito.when(gameServiceMock.getPlayerCurrentWeight()).thenReturn(0.0);
        Mockito.when(gameServiceMock.getPlayerMaxWeight()).thenReturn(50.0);
        
        boolean result = command.execute(gameServiceMock, viewMock);
        
        // 验证结果
        assertFalse(result);
        Mockito.verify(gameServiceMock).getCurrentRoomItems();
        Mockito.verify(gameServiceMock).getPlayerItems();
        Mockito.verify(gameServiceMock).getPlayerCurrentWeight();
        Mockito.verify(gameServiceMock).getPlayerMaxWeight();
        
        // 验证显示的消息包含预期内容
        Mockito.verify(viewMock).showMessage(Mockito.argThat(message -> 
            message.contains("No items in this room") && 
            message.contains("Your inventory is empty") &&
            message.contains("Current weight: 0.0kg") &&
            message.contains("Max weight: 50.0kg")
        ));
    }
    
    @Test
    public void testExecute_WithItemsInRoomAndInventory() {
        // 模拟房间有物品，背包也有物品
        List<String> roomItems = Arrays.asList("sword (10kg)", "book (2kg)");
        List<String> playerItems = Arrays.asList("cookie (1kg)", "key (0.5kg)");
        
        Mockito.when(gameServiceMock.getCurrentRoomItems()).thenReturn(roomItems);
        Mockito.when(gameServiceMock.getPlayerItems()).thenReturn(playerItems);
        Mockito.when(gameServiceMock.getPlayerCurrentWeight()).thenReturn(15.5);
        Mockito.when(gameServiceMock.getPlayerMaxWeight()).thenReturn(50.0);
        
        boolean result = command.execute(gameServiceMock, viewMock);
        
        // 验证结果
        assertFalse(result);
        
        // 验证显示的消息包含物品信息
        Mockito.verify(viewMock).showMessage(Mockito.argThat(message -> 
            message.contains("sword (10kg)") && 
            message.contains("book (2kg)") &&
            message.contains("cookie (1kg)") &&
            message.contains("key (0.5kg)") &&
            message.contains("Current weight: 15.5kg") &&
            message.contains("Remaining capacity: 34.5kg")
        ));
    }
    
    @Test
    public void testExecute_EmptyRoomWithItems() {
        // 测试空房间但背包有物品
        List<String> playerItems = Arrays.asList("magic cookie (1kg)");
        
        Mockito.when(gameServiceMock.getCurrentRoomItems()).thenReturn(Collections.emptyList());
        Mockito.when(gameServiceMock.getPlayerItems()).thenReturn(playerItems);
        Mockito.when(gameServiceMock.getPlayerCurrentWeight()).thenReturn(1.0);
        Mockito.when(gameServiceMock.getPlayerMaxWeight()).thenReturn(50.0);
        
        boolean result = command.execute(gameServiceMock, viewMock);
        
        // 验证结果
        assertFalse(result);
        Mockito.verify(viewMock).showMessage(Mockito.argThat(message -> 
            message.contains("No items in this room") && 
            message.contains("magic cookie (1kg)") &&
            message.contains("Current weight: 1.0kg")
        ));
    }
}