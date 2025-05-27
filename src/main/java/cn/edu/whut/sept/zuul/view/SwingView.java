package cn.edu.whut.sept.zuul.view;

import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.*;

/**
 * Swing实现的图形用户界面
 * 此类为GUI视图的框架，具体实现会在后期完成
 */
public class SwingView implements GameView {
    // 主窗口
    private JFrame mainFrame;
    
    // 游戏区域面板
    private JPanel gamePanel;
    
    // 命令输入区
    private JTextField commandField;
    private JTextArea outputArea;
    private JScrollPane scrollPane;
    
    // 游戏地图显示区
    private JPanel mapPanel;
    
    // 玩家信息显示区
    private JPanel playerInfoPanel;
    private JLabel playerNameLabel;
    private JProgressBar weightBar;
    private JList<String> inventoryList;
    
    // 房间信息显示区
    private JPanel roomInfoPanel;
    private JLabel roomNameLabel;
    private JTextArea roomDescArea;
    private JPanel exitsPanel;
    private JList<String> roomItemsList;
    
    // 命令回调接口
    private CommandCallback commandCallback;
    
    /**
     * 命令提交回调接口
     */
    public interface CommandCallback {
        void onCommandSubmitted(String command);
    }
    
    /**
     * 创建GUI视图
     */
    public SwingView() {
        // GUI将在initialize方法中初始化
    }
    
    @Override
    public void initialize() {
        // 创建主窗口
        mainFrame = new JFrame("World of Zuul");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(800, 600);
        mainFrame.setLayout(new BorderLayout());
        
        // 创建主游戏区域
        createGamePanel();
        
        // 添加组件到主窗口
        mainFrame.add(gamePanel, BorderLayout.CENTER);
        
        // 显示窗口
        mainFrame.setLocationRelativeTo(null);
        mainFrame.setVisible(true);
    }
    
    /**
     * 创建游戏主面板
     */
    private void createGamePanel() {
        gamePanel = new JPanel(new BorderLayout());
        
        // 左侧区域 - 地图和玩家信息
        JPanel leftPanel = new JPanel(new BorderLayout());
        
        // 地图面板 (占位符)
        mapPanel = new JPanel();
        mapPanel.setBorder(BorderFactory.createTitledBorder("Map"));
        mapPanel.setPreferredSize(new Dimension(300, 300));
        leftPanel.add(mapPanel, BorderLayout.CENTER);
        
        // 玩家信息面板
        createPlayerInfoPanel();
        leftPanel.add(playerInfoPanel, BorderLayout.SOUTH);
        
        // 右侧区域 - 房间信息和物品
        createRoomInfoPanel();
        
        // 底部区域 - 命令输出和输入
        JPanel bottomPanel = new JPanel(new BorderLayout());
        
        // 命令输出区域
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        scrollPane = new JScrollPane(outputArea);
        scrollPane.setPreferredSize(new Dimension(600, 150));
        bottomPanel.add(scrollPane, BorderLayout.CENTER);
        
        // 命令输入区域
        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        JLabel commandLabel = new JLabel("Command: ");
        commandField = new JTextField();
        commandField.addActionListener(e -> {
            if (commandCallback != null) {
                commandCallback.onCommandSubmitted(commandField.getText());
                commandField.setText("");
            }
        });
        
        inputPanel.add(commandLabel, BorderLayout.WEST);
        inputPanel.add(commandField, BorderLayout.CENTER);
        bottomPanel.add(inputPanel, BorderLayout.SOUTH);
        
        // 添加到主游戏面板
        gamePanel.add(leftPanel, BorderLayout.WEST);
        gamePanel.add(roomInfoPanel, BorderLayout.CENTER);
        gamePanel.add(bottomPanel, BorderLayout.SOUTH);
    }
    
    /**
     * 创建玩家信息面板
     */
    private void createPlayerInfoPanel() {
        playerInfoPanel = new JPanel(new BorderLayout());
        playerInfoPanel.setBorder(BorderFactory.createTitledBorder("Player"));
        
        JPanel infoPanel = new JPanel(new GridLayout(2, 1));
        playerNameLabel = new JLabel("Player: Unknown");
        weightBar = new JProgressBar(0, 100);
        weightBar.setStringPainted(true);
        infoPanel.add(playerNameLabel);
        infoPanel.add(weightBar);
        
        inventoryList = new JList<>(new DefaultListModel<>());
        JScrollPane inventoryScroll = new JScrollPane(inventoryList);
        inventoryScroll.setBorder(BorderFactory.createTitledBorder("Inventory"));
        
        playerInfoPanel.add(infoPanel, BorderLayout.NORTH);
        playerInfoPanel.add(inventoryScroll, BorderLayout.CENTER);
        playerInfoPanel.setPreferredSize(new Dimension(300, 200));
    }
    
    /**
     * 创建房间信息面板
     */
    private void createRoomInfoPanel() {
        roomInfoPanel = new JPanel(new BorderLayout());
        roomInfoPanel.setBorder(BorderFactory.createTitledBorder("Current Room"));
        
        JPanel roomHeaderPanel = new JPanel(new BorderLayout());
        roomNameLabel = new JLabel("Location: Unknown");
        roomHeaderPanel.add(roomNameLabel, BorderLayout.NORTH);
        
        roomDescArea = new JTextArea();
        roomDescArea.setEditable(false);
        roomDescArea.setLineWrap(true);
        roomDescArea.setWrapStyleWord(true);
        JScrollPane roomDescScroll = new JScrollPane(roomDescArea);
        roomDescScroll.setPreferredSize(new Dimension(400, 100));
        roomHeaderPanel.add(roomDescScroll, BorderLayout.CENTER);
        
        exitsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        exitsPanel.setBorder(BorderFactory.createTitledBorder("Exits"));
        
        roomItemsList = new JList<>(new DefaultListModel<>());
        JScrollPane itemsScroll = new JScrollPane(roomItemsList);
        itemsScroll.setBorder(BorderFactory.createTitledBorder("Items in Room"));
        itemsScroll.setPreferredSize(new Dimension(400, 150));
        
        roomInfoPanel.add(roomHeaderPanel, BorderLayout.NORTH);
        roomInfoPanel.add(exitsPanel, BorderLayout.CENTER);
        roomInfoPanel.add(itemsScroll, BorderLayout.SOUTH);
    }
    
    /**
     * 设置命令回调
     * 
     * @param callback 命令回调接口
     */
    public void setCommandCallback(CommandCallback callback) {
        this.commandCallback = callback;
    }
    
    @Override
    public void updateRoomView(String roomName, String description, Map<String, String> exits, List<String> items) {
        // 确保在EDT线程中执行UI更新
        SwingUtilities.invokeLater(() -> {
            roomNameLabel.setText("Location: " + roomName);
            roomDescArea.setText(description);
            
            // 更新出口
            exitsPanel.removeAll();
            for (Map.Entry<String, String> exit : exits.entrySet()) {
                JButton exitButton = new JButton(exit.getKey());
                exitButton.addActionListener(e -> {
                    if (commandCallback != null) {
                        commandCallback.onCommandSubmitted("go " + exit.getKey());
                    }
                });
                exitsPanel.add(exitButton);
            }
            
            // 更新房间物品
            DefaultListModel<String> itemModel = new DefaultListModel<>();
            if (items != null) {
                for (String item : items) {
                    itemModel.addElement(item);
                }
            }
            roomItemsList.setModel(itemModel);
            
            // 刷新UI
            exitsPanel.revalidate();
            exitsPanel.repaint();
        });
    }
    
    @Override
    public void updatePlayerView(String playerName, List<String> inventory, double currentWeight, double maxWeight) {
        // 确保在EDT线程中执行UI更新
        SwingUtilities.invokeLater(() -> {
            playerNameLabel.setText("Player: " + playerName);
            
            int percentage = (int)((currentWeight / maxWeight) * 100);
            weightBar.setValue(percentage);
            weightBar.setString(String.format("%.1f/%.1f kg", currentWeight, maxWeight));
            
            // 更新物品列表
            DefaultListModel<String> inventoryModel = new DefaultListModel<>();
            if (inventory != null) {
                for (String item : inventory) {
                    inventoryModel.addElement(item);
                }
            }
            inventoryList.setModel(inventoryModel);
        });
    }
    
    @Override
    public void showMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            outputArea.append(message + "\n");
            // 滚动到文本区域底部
            outputArea.setCaretPosition(outputArea.getDocument().getLength());
        });
    }
    
    @Override
    public void showError(String message) {
        SwingUtilities.invokeLater(() -> {
            outputArea.append("Error: " + message + "\n");
            // 滚动到文本区域底部
            outputArea.setCaretPosition(outputArea.getDocument().getLength());
            
            // 也可以考虑显示对话框
            // JOptionPane.showMessageDialog(mainFrame, message, "Error", JOptionPane.ERROR_MESSAGE);
        });
    }
    
    @Override
    public String getCommand() {
        // 注意：这个方法在GUI环境下工作方式不同，应该通过回调处理
        return null; // 实际命令通过CommandCallback异步处理
    }
    
    @Override
    public void showWelcome() {
        showMessage("Welcome to the World of Zuul!");
        showMessage("World of Zuul is a new, incredibly boring adventure game.");
        showMessage("Type 'help' if you need help.");
        showMessage("");
    }
      @Override
    public void showHelp() {
        showMessage("You are lost. You are alone. You wander");
        showMessage("around at the university.");
        showMessage("");
        showMessage("Your command words are:");
        showMessage("   go quit help look back take drop inventory items switch");
        showMessage("   (try 'switch console' to change to text interface)");
        showMessage("");
    }
    
    @Override
    public void showGoodbye() {
        showMessage("Thank you for playing. Good bye!");
    }
    
    @Override
    public void close() {
        if (mainFrame != null) {
            mainFrame.dispose();
        }
    }
}
