package cn.edu.whut.sept.zuul.view;

/**
 * 命令回调接口
 * 用于处理GUI视图中的命令提交
 * 
 * @author 优化团队
 * @version 1.0
 * @since 2025-06-04
 */
public interface CommandCallback {
    /**
     * 当命令提交时调用此方法
     * 
     * @param command 提交的命令字符串
     */
    void onCommandSubmitted(String command);
}
