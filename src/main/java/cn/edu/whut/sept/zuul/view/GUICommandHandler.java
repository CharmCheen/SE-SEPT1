// filepath: d:\大学\学习\软件工程实践\软件工程实践2\se22-sept2-playpoker\src\main\java\cn\edu\whut\sept\zuul\view\GUICommandHandler.java
package cn.edu.whut.sept.zuul.view;

/**
 * GUI命令处理接口
 * 定义了GUI视图类型必须提供的命令回调设置方法
 * 
 * @author 优化团队
 * @version 1.0
 * @since 2025-06-04
 */
public interface GUICommandHandler {
    /**
     * 设置命令回调
     * 
     * @param callback 命令回调接口
     */
    void setCommandCallback(CommandCallback callback);
}