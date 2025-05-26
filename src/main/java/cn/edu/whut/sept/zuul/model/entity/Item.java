package cn.edu.whut.sept.zuul.model.entity;

/**
 * 物品类，表示游戏中可收集的物品
 * 
 * 每个物品都有名称、描述和重量
 */
public class Item {
    private String name;        // 物品名称
    private String description; // 物品描述
    private int weight;         // 物品重量
    
    /**
     * 创建一个物品
     * 
     * @param name 物品名称
     * @param description 物品描述
     * @param weight 物品重量
     */
    public Item(String name, String description, int weight) {
        this.name = name;
        this.description = description;
        this.weight = weight;
    }
    
    /**
     * 获取物品名称
     * 
     * @return 物品名称
     */
    public String getName() {
        return name;
    }
    
    /**
     * 获取物品描述
     * 
     * @return 物品描述
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * 获取物品重量
     * 
     * @return 物品重量
     */
    public int getWeight() {
        return weight;
    }
    
    /**
     * 返回物品的字符串表示
     * 
     * @return 物品的字符串表示
     */
    @Override
    public String toString() {
        return name + " (" + description + ", weight: " + weight + ")";
    }
}
