package cn.edu.whut.sept.zuul;

/**
 * 帮助命令类，显示游戏帮助信息和可用命令
 */
public class HelpCommand extends AbstractCommand
{
    private CommandWords commandWords;

    /**
     * 构造一个帮助命令
     * 
     * @param words 命令词集合
     */
    public HelpCommand(CommandWords words)
    {
        commandWords = words;
    }

    @Override
    public boolean execute(Game game)
    {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        commandWords.showAll();
        return false;
    }
}
