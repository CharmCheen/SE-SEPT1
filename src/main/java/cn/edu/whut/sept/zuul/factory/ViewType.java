package cn.edu.whut.sept.zuul.factory;

/**
 * 游戏视图类型枚举
 * 用于工厂模式中指定要创建的视图类型
 * 
 * @author 工厂模式重构团队
 * @version 1.0
 * @since 2025-05-26
 */
public enum ViewType {
    /**
     * 控制台文本界面模式
     */
    CONSOLE("控制台模式", "基于文本的命令行界面"),
    
    /**
     * Swing图形界面模式
     */
    SWING("Swing GUI模式", "基于Swing的图形用户界面"),
    
    /**
     * JavaFX图形界面模式（预留）
     */
    JAVAFX("JavaFX模式", "基于JavaFX的现代图形界面（开发中）");
    
    private final String displayName;
    private final String description;
    
    /**
     * 构造函数
     * 
     * @param displayName 显示名称
     * @param description 详细描述
     */
    ViewType(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }
    
    /**
     * 获取显示名称
     * 
     * @return 显示名称
     */
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * 获取详细描述
     * 
     * @return 详细描述
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * 判断是否为图形界面模式
     * 
     * @return 如果是图形界面模式返回true，否则返回false
     */
    public boolean isGuiMode() {
        return this == SWING || this == JAVAFX;
    }
    
    /**
     * 从字符串解析视图类型
     * 
     * @param typeString 类型字符串
     * @return 对应的视图类型，如果未找到则返回CONSOLE
     */
    public static ViewType fromString(String typeString) {
        if (typeString == null || typeString.trim().isEmpty()) {
            return CONSOLE;
        }
        
        String normalizedType = typeString.toLowerCase().trim();
        switch (normalizedType) {
            case "gui":
            case "swing":
                return SWING;
            case "javafx":
            case "fx":
                return JAVAFX;
            case "console":
            case "text":
            default:
                return CONSOLE;
        }
    }
}
