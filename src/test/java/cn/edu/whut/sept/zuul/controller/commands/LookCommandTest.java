package cn.edu.whut.sept.zuul.controller.commands;

import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.view.GameView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;

/**
 * LookCommand类的单元测试
 */
public class LookCommandTest {
    private LookCommand command;
    private GameService gameServiceMock;
    private GameView viewMock;
    
    @BeforeEach
    public void setUp() {
        command = new LookCommand();
        gameServiceMock = Mockito.mock(GameService.class);
        viewMock = Mockito.mock(GameView.class);
    }
    
    @Test
    public void testExecute() {
        // 模拟GameService行为
        Mockito.when(gameServiceMock.lookAround()).thenReturn("Test room description");
        
        // 执行命令
        boolean result = command.execute(gameServiceMock, viewMock);
        
        // 验证结果
        assertFalse(result); // 游戏应该继续
        Mockito.verify(gameServiceMock).lookAround(); // 验证lookAround被调用
        Mockito.verify(viewMock).showMessage("Test room description"); // 验证消息被显示
    }
}
