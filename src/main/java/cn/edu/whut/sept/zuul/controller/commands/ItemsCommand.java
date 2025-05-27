package cn.edu.whut.sept.zuul.controller.commands;

import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.view.GameView;

/**
 * 物品列表命令实现，显示当前房间和玩家背包中的物品
 * 与 InventoryCommand 不同，此命令提供更全面的物品信息展示
 */
public class ItemsCommand extends AbstractCommand {
    
    @Override
    public boolean execute(GameService gameService, GameView view) {
        if (hasSecondWord()) {
            view.showMessage("Just type 'items' to see room and inventory items.");
            return false;
        }
        
        // 显示完整的物品信息
        StringBuilder itemsInfo = new StringBuilder();
        
        // 显示当前房间的物品
        itemsInfo.append("=== ROOM ITEMS ===\n");
        java.util.List<String> roomItems = gameService.getCurrentRoomItems();
        if (roomItems.isEmpty()) {
            itemsInfo.append("No items in this room.\n");
        } else {
            for (String item : roomItems) {
                itemsInfo.append("  - ").append(item).append("\n");
            }
        }
        
        itemsInfo.append("\n=== YOUR INVENTORY ===\n");
        
        // 显示玩家背包物品
        java.util.List<String> playerItems = gameService.getPlayerItems();
        if (playerItems.isEmpty()) {
            itemsInfo.append("Your inventory is empty.\n");
        } else {
            for (String item : playerItems) {
                itemsInfo.append("  - ").append(item).append("\n");
            }
        }        // 显示重量统计
        itemsInfo.append("\n=== WEIGHT STATISTICS ===\n");
        double currentWeight = gameService.getPlayerCurrentWeight();
        double maxWeight = gameService.getPlayerMaxWeight();
        itemsInfo.append("Current weight: ").append(currentWeight).append("kg\n");
        itemsInfo.append("Max weight: ").append(maxWeight).append("kg\n");
        
        double remainingCapacity = maxWeight - currentWeight;
        itemsInfo.append("Remaining capacity: ").append(String.format("%.1f", remainingCapacity)).append("kg");
        
        view.showMessage(itemsInfo.toString());
        return false;
    }
}