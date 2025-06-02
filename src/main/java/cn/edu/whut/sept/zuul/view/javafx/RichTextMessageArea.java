package cn.edu.whut.sept.zuul.view.javafx;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

/**
 * 富文本消息区域
 * 用于显示带有颜色和样式的游戏消息
 * 
 * @author JavaFX重构团队
 * @version 1.0
 * @since 2025-05-28
 */
public class RichTextMessageArea extends ScrollPane {
    
    private TextFlow textFlow;
    
    /**
     * 构造函数
     */
    public RichTextMessageArea() {
        // 创建TextFlow
        textFlow = new TextFlow();
        textFlow.setPadding(new Insets(10));
        textFlow.setLineSpacing(5);
        
        // 设置滚动面板属性
        setContent(textFlow);
        setFitToWidth(true);
        getStyleClass().add("rich-text-area");
        
        // 设置自动滚动到底部
        textFlow.heightProperty().addListener((obs, oldVal, newVal) -> {
            setVvalue(1.0);
        });
    }
    
    /**
     * 添加文本
     * 
     * @param text 要添加的文本
     * @param style CSS样式
     */
    public void appendText(String text, String style) {
        Text textNode = new Text(text);
        textNode.setStyle(style);
        textFlow.getChildren().add(textNode);
    }
    
    /**
     * 添加带有时间戳的消息
     * 
     * @param timestamp 时间戳
     * @param message 消息内容
     * @param messageStyle 消息样式
     */
    public void appendMessage(String timestamp, String message, String messageStyle) {
        // 时间戳样式
        Text timeText = new Text("[" + timestamp + "] ");
        timeText.setStyle("-fx-fill: #9e9e9e;"); // 时间戳灰色
        
        // 消息内容
        Text messageText = new Text(message + "\n");
        messageText.setStyle(messageStyle);
        
        // 添加到TextFlow
        textFlow.getChildren().addAll(timeText, messageText);
    }
    
    /**
     * 清空文本
     */
    public void clear() {
        textFlow.getChildren().clear();
    }
    
    /**
     * 添加节点
     * 
     * @param node 要添加的节点
     */
    public void appendNode(Node node) {
        textFlow.getChildren().add(node);
    }
}
