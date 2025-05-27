package cn.edu.whut.sept.zuul.controller.commands;

import cn.edu.whut.sept.zuul.model.service.GameService;
import cn.edu.whut.sept.zuul.view.GameView;

/**
 * 帮助命令实现，显示游戏帮助信息
 */
public class HelpCommand extends AbstractCommand {
    
    @Override
    public boolean execute(GameService gameService, GameView view) {
        if (hasSecondWord()) {
            // 如果有第二个词，显示特定命令的帮助
            showSpecificHelp(getSecondWord(), view);
        } else {
            // 显示所有命令的概览
            showGeneralHelp(view);
        }
        return false;
    }
    
    /**
     * 显示通用帮助信息
     */
    private void showGeneralHelp(GameView view) {
        view.showMessage("=== World of Zuul - Help ===");
        view.showMessage("You are lost in a mysterious world. Find your way around!");
        view.showMessage("");
        view.showMessage("Available commands:");
        view.showMessage("  go <direction>     - Move to another room (e.g., 'go north')");
        view.showMessage("  look               - Look around the current room");
        view.showMessage("  take <item>        - Pick up an item (e.g., 'take key')");
        view.showMessage("  drop <item>        - Drop an item from your inventory");
        view.showMessage("  inventory          - Show items in your inventory");
        view.showMessage("  items              - Show current room items and your inventory");
        view.showMessage("  back               - Go back to the previous room");
        view.showMessage("  switch <view>      - Switch between console and GUI views");
        view.showMessage("  help [command]     - Show this help or help for specific command");
        view.showMessage("  quit               - Exit the game");
        view.showMessage("");
        view.showMessage("Type 'help <command>' for detailed information about a command.");
        view.showMessage("Example: 'help go' will show details about the go command.");
    }
    
    /**
     * 显示特定命令的详细帮助
     */
    private void showSpecificHelp(String command, GameView view) {
        switch (command.toLowerCase()) {
            case "go":
                view.showMessage("GO command - Move between rooms");
                view.showMessage("Usage: go <direction>");
                view.showMessage("Directions: north, south, east, west, up, down");
                view.showMessage("Example: 'go north' moves you to the north room");
                break;
            case "look":
                view.showMessage("LOOK command - Examine your surroundings");
                view.showMessage("Usage: look");
                view.showMessage("Shows current room description, exits, and items");
                break;
            case "take":
                view.showMessage("TAKE command - Pick up items");
                view.showMessage("Usage: take <item>");
                view.showMessage("Adds item to inventory if weight limit allows");
                view.showMessage("Example: 'take sword' picks up the sword");
                break;
            case "drop":
                view.showMessage("DROP command - Drop items from inventory");
                view.showMessage("Usage: drop <item>");
                view.showMessage("Removes item from inventory and places in current room");
                break;
            case "inventory":
                view.showMessage("INVENTORY command - Show your items");
                view.showMessage("Usage: inventory");
                view.showMessage("Displays all items you're carrying and total weight");
                break;
            case "items":
                view.showMessage("ITEMS command - Comprehensive item view");
                view.showMessage("Usage: items");
                view.showMessage("Shows both current room items and your inventory");
                view.showMessage("Also displays weight statistics and carrying capacity");
                break;
            case "back":
                view.showMessage("BACK command - Return to previous room");
                view.showMessage("Usage: back");
                view.showMessage("Returns you to the last room you visited");
                break;
            case "switch":
                view.showMessage("SWITCH command - Change view mode");
                view.showMessage("Usage: switch <view>");
                view.showMessage("Views: console, gui");
                view.showMessage("Example: 'switch gui' changes to graphical interface");
                break;
            case "quit":
                view.showMessage("QUIT command - Exit the game");
                view.showMessage("Usage: quit");
                view.showMessage("Safely exits the game and saves progress");
                break;
            case "help":
                view.showMessage("HELP command - Show help information");
                view.showMessage("Usage: help [command]");
                view.showMessage("Without arguments: shows all commands");
                view.showMessage("With command name: shows detailed help for that command");
                break;
            default:
                view.showMessage("Unknown command: " + command);
                view.showMessage("Type 'help' to see all available commands.");
        }
    }
}
