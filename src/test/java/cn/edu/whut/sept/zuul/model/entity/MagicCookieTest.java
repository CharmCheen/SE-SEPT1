package cn.edu.whut.sept.zuul.model.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * MagicCookie类的单元测试
 */
public class MagicCookieTest {
    private MagicCookie magicCookie;
    private Player player;
    private Room testRoom;
    
    @BeforeEach
    public void setUp() {
        magicCookie = new MagicCookie();
        testRoom = new Room("Test Room");
        player = new Player(testRoom, 100);
    }
    
    @Test
    public void testCookieProperties() {
        // 测试饼干基本属性是否正确
        assertEquals("cookie", magicCookie.getName());
        assertEquals("A magic cookie that increases your carrying capacity", magicCookie.getDescription());
        assertEquals(1, magicCookie.getWeight());
        assertEquals(5, magicCookie.getWeightIncrease());
    }
    
    @Test
    public void testUseMethod() {
        // 记录原始最大负重
        double originalMaxWeight = player.getMaxWeight();
        
        // 使用魔法饼干
        magicCookie.use(player);
        
        // 验证最大负重增加了5
        assertEquals(originalMaxWeight + 5, player.getMaxWeight());
    }
    
    @Test
    public void testIsConsumable() {
        // 验证魔法饼干是可消耗物品
        assertTrue(magicCookie.isConsumable());
    }
    
    @Test
    public void testToString() {
        // 验证toString方法包含所有重要信息
        String cookieString = magicCookie.toString();
        assertTrue(cookieString.contains("cookie"));
        assertTrue(cookieString.contains("increases capacity by 5"));
        assertTrue(cookieString.contains("weight: 1"));
    }
    
    @Test
    public void testMultipleUses() {
        // 测试多次使用的累积效果
        double originalMaxWeight = player.getMaxWeight();
        
        // 连续使用三次
        magicCookie.use(player);
        magicCookie.use(player);
        magicCookie.use(player);
        
        // 验证总共增加了15
        assertEquals(originalMaxWeight + 15, player.getMaxWeight());
    }
}
