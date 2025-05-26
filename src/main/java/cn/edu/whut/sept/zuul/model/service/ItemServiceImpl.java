package cn.edu.whut.sept.zuul.model.service;

import cn.edu.whut.sept.zuul.model.entity.Item;

/**
 * 物品服务实现类，提供物品相关操作的具体实现
 */
public class ItemServiceImpl implements ItemService {
    
    @Override
    public Item createItem(String name, String description, int weight) {
        return new Item(name, description, weight);
    }
    
    @Override
    public String getName(Item item) {
        if (item != null) {
            return item.getName();
        }
        return "";
    }
    
    @Override
    public String getDescription(Item item) {
        if (item != null) {
            return item.getDescription();
        }
        return "";
    }
    
    @Override
    public int getWeight(Item item) {
        if (item != null) {
            return item.getWeight();
        }
        return 0;
    }
    
    @Override
    public String toString(Item item) {
        if (item != null) {
            return item.toString();
        }
        return "";
    }
}
