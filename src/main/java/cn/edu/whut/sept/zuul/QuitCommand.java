package cn.edu.whut.sept.zuul;

/**
 * 退出命令类，处理游戏退出
 */
public class QuitCommand extends AbstractCommand
{
    @Override
    public boolean execute(Game game)
    {
        if(hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        else {
            return true;  // signal that we want to quit
        }
    }
}
