package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * LookCommand类的单元测试
 */
public class LookCommandTest {

    /**
     * 测试LookCommand在没有第二个词时正确显示房间描述
     */
    @Test
    public void testLookCommand_WithoutSecondWord_ShowsRoomDescription() {
        // 准备测试环境
        LookCommand command = new LookCommand();
        Game gameMock = Mockito.mock(Game.class);
        Room roomMock = Mockito.mock(Room.class);
        
        // 设置mock对象行为
        Mockito.when(gameMock.getCurrentRoom()).thenReturn(roomMock);
        Mockito.when(roomMock.getLongDescription()).thenReturn("Test room description");
        
        // 捕获标准输出
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));
        
        try {
            // 执行命令
            boolean result = command.execute(gameMock);
            
            // 验证结果
            assertFalse(result); // 游戏应该继续
            Mockito.verify(gameMock).getCurrentRoom(); // 验证getCurrentRoom被调用
            Mockito.verify(roomMock).getLongDescription(); // 验证getLongDescription被调用
            
            // 验证输出内容
            String output = outContent.toString();
            assertTrue(output.contains("You take a good look around."));
            assertTrue(output.contains("Test room description"));
        } finally {
            // 恢复标准输出
            System.setOut(originalOut);
        }
    }
    
    /**
     * 测试LookCommand在有第二个词时显示错误消息
     */
    @Test
    public void testLookCommand_WithSecondWord_ShowsErrorMessage() {
        // 准备测试环境
        LookCommand command = new LookCommand();
        command.setSecondWord("something");
        Game gameMock = Mockito.mock(Game.class);
        
        // 捕获标准输出
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));
        
        try {
            // 执行命令
            boolean result = command.execute(gameMock);
            
            // 验证结果
            assertFalse(result); // 游戏应该继续
            Mockito.verify(gameMock, Mockito.never()).getCurrentRoom(); // 验证getCurrentRoom未被调用
            
            // 验证输出内容
            String output = outContent.toString();
            assertTrue(output.contains("Just type 'look' to look around the room."));
        } finally {
            // 恢复标准输出
            System.setOut(originalOut);
        }
    }
    
    /**
     * 测试Room类的物品功能与look命令的集成
     */
    @Test
    public void testRoomItemsWithLookCommand() {
        // 创建房间并添加物品
        Room room = new Room("test room");
        room.addItem("book");
        room.addItem("key");
        
        // 验证房间物品列表
        List<String> items = room.getItems();
        assertEquals(2, items.size());
        assertTrue(items.contains("book"));
        assertTrue(items.contains("key"));
        
        // 验证房间长描述包含物品
        String description = room.getLongDescription();
        assertTrue(description.contains("book"));
        assertTrue(description.contains("key"));
    }
}
