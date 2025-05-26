package cn.edu.whut.sept.zuul.model.service;

import cn.edu.whut.sept.zuul.model.entity.Item;

/**
 * 物品服务接口，定义物品相关操作
 */
public interface ItemService {
    
    /**
     * 创建一个新物品
     * 
     * @param name 物品名称
     * @param description 物品描述
     * @param weight 物品重量
     * @return 创建的物品
     */
    Item createItem(String name, String description, int weight);
    
    /**
     * 获取物品名称
     * 
     * @param item 物品
     * @return 物品名称
     */
    String getName(Item item);
    
    /**
     * 获取物品描述
     * 
     * @param item 物品
     * @return 物品描述
     */
    String getDescription(Item item);
    
    /**
     * 获取物品重量
     * 
     * @param item 物品
     * @return 物品重量
     */
    int getWeight(Item item);
    
    /**
     * 获取物品的字符串表示
     * 
     * @param item 物品
     * @return 物品的字符串表示
     */
    String toString(Item item);
}
