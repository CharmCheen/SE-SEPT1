package cn.edu.whut.sept.zuul.view;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * 控制台视图，实现GameView接口
 */
public class ConsoleView implements GameView {
    private Scanner reader;
    
    /**
     * 创建一个新的控制台视图
     */
    public ConsoleView() {
        reader = new Scanner(System.in);
    }
    
    @Override
    public void showWelcome() {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
    }
      @Override
    public void showHelp() {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        System.out.println("   go quit help look back take drop inventory items switch");
        System.out.println("   (try 'switch gui' to change to graphical interface)");
        System.out.println();
    }
    
    @Override
    public void showMessage(String message) {
        System.out.println(message);
    }
    
    @Override
    public void showError(String message) {
        System.out.println("Error: " + message);
    }
    
    @Override
    public String getCommand() {
        System.out.print("> ");     // print prompt
        return reader.nextLine();
    }
    
    @Override
    public void showGoodbye() {
        System.out.println("Thank you for playing.  Good bye.");
    }
    
    @Override
    public void updateRoomView(String roomName, String description, Map<String, String> exits, List<String> items) {
        System.out.println("You are in " + roomName);
        System.out.println(description);
        
        System.out.println("Exits: ");
        for (Map.Entry<String, String> exit : exits.entrySet()) {
            System.out.print(exit.getKey() + " ");
        }
        System.out.println();
        
        if (items != null && !items.isEmpty()) {
            System.out.println("Items in the room:");
            for (String item : items) {
                System.out.println("  " + item);
            }
            System.out.println();
        }
    }
    
    @Override
    public void updatePlayerView(String playerName, List<String> inventory, double currentWeight, double maxWeight) {
        System.out.println("Player: " + playerName);
        System.out.println("Inventory weight: " + currentWeight + "/" + maxWeight);
        
        if (inventory != null && !inventory.isEmpty()) {
            System.out.println("You are carrying:");
            for (String item : inventory) {
                System.out.println("  " + item);
            }
            System.out.println();
        } else {
            System.out.println("Your inventory is empty.");
        }
    }
    
    @Override
    public void initialize() {
        // 命令行视图不需要特殊初始化
    }
    
    @Override
    public void close() {
        reader.close();
    }
}
