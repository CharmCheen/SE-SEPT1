package cn.edu.whut.sept.zuul.controller;

import cn.edu.whut.sept.zuul.controller.commands.ICommand;
import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.view.GameView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

/**
 * CommandController类的单元测试
 */
public class CommandControllerTest {
    private CommandController controller;
    private GameService gameServiceMock;
    private GameView viewMock;
    private Parser parserMock;
    
    @BeforeEach
    public void setUp() throws Exception {
        gameServiceMock = Mockito.mock(GameService.class);
        viewMock = Mockito.mock(GameView.class);
        
        // 需要使用反射来注入模拟的Parser，因为Parser在CommandController构造函数中创建
        controller = new CommandController(gameServiceMock, viewMock);
        
        // 使用Mockito的spy来部分模拟controller
        controller = Mockito.spy(controller);
        
        // 模拟Parser
        parserMock = Mockito.mock(Parser.class);
        
        // 使用反射设置parserMock
        java.lang.reflect.Field parserField = CommandController.class.getDeclaredField("parser");
        parserField.setAccessible(true);
        parserField.set(controller, parserMock);
    }
    
    @Test
    public void testPlay_StartupSequence() {
        // 模拟游戏立即结束
        ICommand commandMock = Mockito.mock(ICommand.class);
        Mockito.when(parserMock.getCommand()).thenReturn(commandMock);
        Mockito.when(commandMock.execute(gameServiceMock, viewMock)).thenReturn(true);
        Mockito.when(gameServiceMock.getCurrentRoomDescription()).thenReturn("Room Description");
        
        // 执行play方法
        controller.play();
        
        // 验证启动序列
        Mockito.verify(viewMock).showWelcome();
        Mockito.verify(gameServiceMock).getCurrentRoomDescription();
        Mockito.verify(viewMock).showMessage("Room Description");
        
        // 验证命令执行
        Mockito.verify(parserMock).getCommand();
        Mockito.verify(commandMock).execute(gameServiceMock, viewMock);
    }
    
    @Test
    public void testPlay_UnknownCommand() {
        // 模拟先返回null命令（未知命令），然后返回结束游戏的命令
        ICommand commandMock = Mockito.mock(ICommand.class);
        Mockito.when(parserMock.getCommand())
               .thenReturn(null)  // 第一次返回null
               .thenReturn(commandMock);  // 第二次返回命令
        Mockito.when(commandMock.execute(gameServiceMock, viewMock)).thenReturn(true);
        
        // 执行play方法
        controller.play();
        
        // 验证对未知命令的处理
        Mockito.verify(viewMock).showError("I don't know what you mean...");
        
        // 验证执行了两次getCommand
        Mockito.verify(parserMock, Mockito.times(2)).getCommand();
    }
    
    @Test
    public void testPlay_MultipleCommands() {
        // 模拟多个命令执行，最后一个命令结束游戏
        ICommand command1 = Mockito.mock(ICommand.class);
        ICommand command2 = Mockito.mock(ICommand.class);
        ICommand command3 = Mockito.mock(ICommand.class);
        
        Mockito.when(parserMock.getCommand())
               .thenReturn(command1)
               .thenReturn(command2)
               .thenReturn(command3);
        
        Mockito.when(command1.execute(gameServiceMock, viewMock)).thenReturn(false);
        Mockito.when(command2.execute(gameServiceMock, viewMock)).thenReturn(false);
        Mockito.when(command3.execute(gameServiceMock, viewMock)).thenReturn(true);
        
        // 执行play方法
        controller.play();
        
        // 验证执行了三次getCommand
        Mockito.verify(parserMock, Mockito.times(3)).getCommand();
        
        // 验证所有命令都被执行了
        Mockito.verify(command1).execute(gameServiceMock, viewMock);
        Mockito.verify(command2).execute(gameServiceMock, viewMock);
        Mockito.verify(command3).execute(gameServiceMock, viewMock);
    }
}
