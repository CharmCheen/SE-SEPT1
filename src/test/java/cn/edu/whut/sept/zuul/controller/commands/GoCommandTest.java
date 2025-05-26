package cn.edu.whut.sept.zuul.controller.commands;

import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.view.GameView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;

/**
 * GoCommand类的单元测试
 */
public class GoCommandTest {
    private GoCommand command;
    private GameService gameServiceMock;
    private GameView viewMock;
    
    @BeforeEach
    public void setUp() {
        command = new GoCommand();
        gameServiceMock = Mockito.mock(GameService.class);
        viewMock = Mockito.mock(GameView.class);
    }
    
    @Test
    public void testExecute_NoSecondWord() {
        // 测试没有提供方向的情况
        boolean result = command.execute(gameServiceMock, viewMock);
        
        // 验证结果
        assertFalse(result); // 游戏应该继续
        Mockito.verify(viewMock).showMessage("Go where?");
        Mockito.verifyNoInteractions(gameServiceMock);
    }
    
    @Test
    public void testExecute_ValidDirection() {
        // 设置有效的方向
        command.setSecondWord("north");
        
        // 模拟成功移动
        Mockito.when(gameServiceMock.goRoom("north")).thenReturn(true);
        Mockito.when(gameServiceMock.getCurrentRoomDescription()).thenReturn("New room description");
        
        // 执行命令
        boolean result = command.execute(gameServiceMock, viewMock);
        
        // 验证结果
        assertFalse(result); // 游戏应该继续
        Mockito.verify(gameServiceMock).goRoom("north");
        Mockito.verify(gameServiceMock).getCurrentRoomDescription();
        Mockito.verify(viewMock).showMessage("New room description");
    }
    
    @Test
    public void testExecute_InvalidDirection() {
        // 设置方向
        command.setSecondWord("up");
        
        // 模拟无效移动
        Mockito.when(gameServiceMock.goRoom("up")).thenReturn(false);
        
        // 执行命令
        boolean result = command.execute(gameServiceMock, viewMock);
        
        // 验证结果
        assertFalse(result); // 游戏应该继续
        Mockito.verify(gameServiceMock).goRoom("up");
        Mockito.verify(viewMock).showMessage("There is no door in that direction!");
        Mockito.verify(gameServiceMock, Mockito.never()).getCurrentRoomDescription();
    }
}
