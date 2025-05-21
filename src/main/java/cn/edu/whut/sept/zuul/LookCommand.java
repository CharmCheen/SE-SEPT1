package cn.edu.whut.sept.zuul;

/**
 * "Look"命令类，用于查看当前房间的详细信息
 * 这是一个演示命令系统可扩展性的示例命令
 */
public class LookCommand extends AbstractCommand {
    
    /**
     * 执行look命令，显示当前房间的详细描述
     * 
     * @param game 当前游戏实例
     * @return false，表示游戏继续进行
     */
    @Override
    public boolean execute(Game game) {
        if (hasSecondWord()) {
            // 如果指定了第二个词，可以查看特定物品
            // 目前仅实现了查看房间，所以提示用户正确用法
            System.out.println("Just type 'look' to look around the room.");
            return false;
        }
        
        // 获取当前房间并显示详细描述
        Room currentRoom = game.getCurrentRoom();
        System.out.println("You take a good look around.");
        System.out.println(currentRoom.getLongDescription());
        
        return false;
    }
}