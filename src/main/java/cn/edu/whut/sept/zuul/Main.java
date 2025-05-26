package cn.edu.whut.sept.zuul;

import cn.edu.whut.sept.zuul.controller.CommandController;
import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.model.service.GameServiceImpl;
import cn.edu.whut.sept.zuul.view.ConsoleView;
import cn.edu.whut.sept.zuul.view.GameView;
import cn.edu.whut.sept.zuul.view.SwingView;

/**
 * 游戏主入口
 */
public class Main {

    /**
     * 程序入口点
     * 
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        // 默认使用控制台模式，除非指定了--gui参数
        boolean useGui = false;
        
        // 解析命令行参数
        for (String arg : args) {
            if ("--gui".equals(arg)) {
                useGui = true;
                break;
            }
        }
        
        // 创建游戏视图
        GameView view = useGui ? new SwingView() : new ConsoleView();
        
        // 创建游戏服务
        GameService gameService = new GameServiceImpl();
        
        // 创建命令控制器
        CommandController controller = new CommandController(gameService, view);
        
        // 开始游戏
        controller.play();
    }
}
