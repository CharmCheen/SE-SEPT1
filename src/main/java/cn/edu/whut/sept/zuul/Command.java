package cn.edu.whut.sept.zuul;

/**
 * 命令类，现在继承了AbstractCommand
 * 保留此类是为了向后兼容
 */
public abstract class Command extends AbstractCommand
{
    /**
     * 构造一个新命令
     */
    public Command()
    {
        super();
    }
}
