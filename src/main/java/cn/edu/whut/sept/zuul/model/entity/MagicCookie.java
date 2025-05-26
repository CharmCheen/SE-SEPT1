package cn.edu.whut.sept.zuul.model.entity;

/**
 * 魔法饼干类，表示游戏中的特殊物品
 * 
 * 魔法饼干是一种特殊的物品，当玩家食用时可以增加负重能力
 */
public class MagicCookie extends Item {
    private static final int WEIGHT_INCREASE = 5; // 增加的负重能力
    
    /**
     * 创建一个魔法饼干
     */
    public MagicCookie() {
        super("cookie", "A magic cookie that increases your carrying capacity", 1);
    }
    
    /**
     * 使用魔法饼干的效果
     * 
     * @param player 使用饼干的玩家
     */
    public void use(Player player) {
        player.increaseMaxWeight(WEIGHT_INCREASE);
    }
    
    /**
     * 获取增加的负重能力
     * 
     * @return 增加的负重量
     */
    public int getWeightIncrease() {
        return WEIGHT_INCREASE;
    }
    
    /**
     * 判断是否为可消耗物品
     * 
     * @return 总是返回true，表示这是可消耗的
     */
    public boolean isConsumable() {
        return true;
    }
    
    @Override
    public String toString() {
        return getName() + " (" + getDescription() + 
               ", weight: " + getWeight() + ", increases capacity by " + WEIGHT_INCREASE + ")";
    }
}
