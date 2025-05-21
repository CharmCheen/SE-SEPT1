package cn.edu.whut.sept.zuul;

/**
 * "Back"命令类，用于返回上一个访问的房间
 * 实现了回退功能，使玩家可以回到之前的位置
 */
public class BackCommand extends AbstractCommand {
    
    /**
     * 执行back命令，返回上一个房间
     * 
     * @param game 当前游戏实例
     * @return false，表示游戏继续进行
     */
    @Override
    public boolean execute(Game game) {
        if (hasSecondWord()) {
            // back命令不需要第二个词
            System.out.println("Back command cannot have a second word.");
            return false;
        }
        
        // 调用游戏的goBack方法返回上一个房间
        boolean success = game.goBack();
        
        if (success) {
            // 成功返回，显示新的位置信息
            System.out.println("You went back to the previous room.");
            System.out.println(game.getCurrentRoom().getLongDescription());
        } else {
            // 没有历史记录，无法返回
            System.out.println("You can't go back from here!");
        }
        
        return false;
    }
}