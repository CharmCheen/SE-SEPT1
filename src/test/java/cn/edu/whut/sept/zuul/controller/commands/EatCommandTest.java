package cn.edu.whut.sept.zuul.controller.commands;

import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.view.GameView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;

/**
 * EatCommand类的单元测试
 */
public class EatCommandTest {
    private EatCommand command;
    private GameService gameServiceMock;
    private GameView viewMock;
    
    @BeforeEach
    public void setUp() {
        command = new EatCommand();
        gameServiceMock = Mockito.mock(GameService.class);
        viewMock = Mockito.mock(GameView.class);
    }
    
    @Test
    public void testExecute_NoSecondWord() {
        // 测试没有提供第二个词的情况 - 应该提示用户
        boolean result = command.execute(gameServiceMock, viewMock);
        
        // 验证结果
        assertFalse(result); // 游戏应该继续
        Mockito.verify(viewMock).showMessage("Eat what?");
        Mockito.verify(gameServiceMock, Mockito.never()).eatItem(Mockito.anyString());
    }
    
    @Test
    public void testExecute_WithSecondWord() {
        // 设置第二个词
        command.setSecondWord("cookie");
        
        // 模拟gameService的返回值
        Mockito.when(gameServiceMock.eatItem("cookie")).thenReturn("You ate the magic cookie. Your carrying capacity increased by 5kg!");
        
        // 执行命令
        boolean result = command.execute(gameServiceMock, viewMock);
        
        // 验证结果
        assertFalse(result); // 游戏应该继续
        Mockito.verify(gameServiceMock).eatItem("cookie");
        Mockito.verify(viewMock).showMessage("You ate the magic cookie. Your carrying capacity increased by 5kg!");
    }
    
    @Test
    public void testExecute_WithNonEdibleItem() {
        // 设置第二个词为非食用物品
        command.setSecondWord("book");
        
        // 模拟gameService对非食用物品的返回值
        Mockito.when(gameServiceMock.eatItem("book")).thenReturn("You can't eat the book!");
        
        // 执行命令
        boolean result = command.execute(gameServiceMock, viewMock);
        
        // 验证结果
        assertFalse(result); // 游戏应该继续
        Mockito.verify(gameServiceMock).eatItem("book");
        Mockito.verify(viewMock).showMessage("You can't eat the book!");
    }
}
