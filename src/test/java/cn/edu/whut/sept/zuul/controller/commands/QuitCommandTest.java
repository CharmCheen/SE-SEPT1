package cn.edu.whut.sept.zuul.controller.commands;

import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.view.GameView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;

/**
 * QuitCommand类的单元测试
 */
public class QuitCommandTest {
    private QuitCommand command;
    private GameService gameServiceMock;
    private GameView viewMock;
    
    @BeforeEach
    public void setUp() {
        command = new QuitCommand();
        gameServiceMock = Mockito.mock(GameService.class);
        viewMock = Mockito.mock(GameView.class);
    }
    
    @Test
    public void testExecute_NoSecondWord() {
        // 测试没有提供第二个词的情况 - 应该退出游戏
        boolean result = command.execute(gameServiceMock, viewMock);
        
        // 验证结果
        assertTrue(result); // 游戏应该结束
        Mockito.verify(viewMock).showGoodbye();
    }
    
    @Test
    public void testExecute_WithSecondWord() {
        // 设置第二个词
        command.setSecondWord("something");
        
        // 执行命令
        boolean result = command.execute(gameServiceMock, viewMock);
        
        // 验证结果
        assertFalse(result); // 游戏不应该结束
        Mockito.verify(viewMock).showMessage("Quit what?");
        Mockito.verify(viewMock, Mockito.never()).showGoodbye();
    }
}
