package cn.edu.whut.sept.zuul.integration;

import cn.edu.whut.sept.zuul.controller.CommandController;
import cn.edu.whut.sept.zuul.controller.Parser;
import cn.edu.whut.sept.zuul.controller.commands.ICommand;
import cn.edu.whut.sept.zuul.model.entity.Item;
import cn.edu.whut.sept.zuul.model.entity.Player;
import cn.edu.whut.sept.zuul.model.entity.Room;
import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.model.service.GameServiceImpl;
import cn.edu.whut.sept.zuul.view.GameView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 测试MVC架构的集成工作
 */
public class MVCIntegrationTest {
    private GameService gameService;
    private GameView viewMock;
    private CommandController controller;
    
    @BeforeEach
    public void setUp() {
        // 创建真实的GameService
        gameService = new GameServiceImpl();
        
        // 模拟视图
        viewMock = Mockito.mock(GameView.class);
        
        // 创建控制器
        controller = new CommandController(gameService, viewMock);
    }
    
    @Test
    public void testBasicGameFlow() throws Exception {
        // 模拟一系列用户输入
        Parser parserMock = Mockito.mock(Parser.class);
        
        // 使用反射设置parserMock
        Field parserField = CommandController.class.getDeclaredField("parser");
        parserField.setAccessible(true);
        parserField.set(controller, parserMock);
        
        // 模拟look命令
        ICommand lookCommand = mock(ICommand.class);
        when(lookCommand.execute(eq(gameService), eq(viewMock))).thenReturn(false);
        
        // 模拟go命令
        ICommand goCommand = mock(ICommand.class);
        when(goCommand.execute(eq(gameService), eq(viewMock))).thenAnswer(invocation -> {
            // 模拟go命令的执行
            gameService.goRoom("east");
            return false;
        });
        
        // 模拟take命令
        ICommand takeCommand = mock(ICommand.class);
        when(takeCommand.execute(eq(gameService), eq(viewMock))).thenAnswer(invocation -> {
            // 模拟take命令的执行
            gameService.takeItem("projector");
            return false;
        });
        
        // 模拟quit命令
        ICommand quitCommand = mock(ICommand.class);
        when(quitCommand.execute(eq(gameService), eq(viewMock))).thenReturn(true);
        
        // 设置命令序列
        when(parserMock.getCommand())
            .thenReturn(lookCommand)
            .thenReturn(goCommand)
            .thenReturn(takeCommand)
            .thenReturn(quitCommand);
        
        // 执行游戏
        controller.play();
        
        // 验证交互
        verify(viewMock).showWelcome();
        verify(viewMock).showMessage(contains("outside the main entrance")); // 初始房间描述
        verify(lookCommand).execute(eq(gameService), eq(viewMock));
        verify(goCommand).execute(eq(gameService), eq(viewMock));
        verify(takeCommand).execute(eq(gameService), eq(viewMock));
        verify(quitCommand).execute(eq(gameService), eq(viewMock));
        
        // 获取玩家背包，检查是否包含拿取的物品
        String inventory = gameService.getInventoryString();
        assertTrue(inventory.contains("projector"));
    }
    
    @Test
    public void testPlayerMovementInteraction() {
        // 获取初始房间描述
        String initialRoom = gameService.getCurrentRoomDescription();
        assertTrue(initialRoom.contains("outside the main entrance"));
        
        // 执行移动
        boolean moved = gameService.goRoom("east");
        assertTrue(moved);
        
        // 验证新房间
        String newRoom = gameService.getCurrentRoomDescription();
        assertTrue(newRoom.contains("lecture theater"));
        
        // 返回上一个房间
        boolean goBack = gameService.goBack();
        assertTrue(goBack);
        
        // 验证回到了初始房间
        String backRoom = gameService.getCurrentRoomDescription();
        assertTrue(backRoom.contains("outside the main entrance"));
    }
}
