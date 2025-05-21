package cn.edu.whut.sept.zuul;

/**
 * 该类是"World-of-Zuul"应用程序的主类。
 * 《World of Zuul》是一款简单的文本冒险游戏。用户可以在一些房间组成的迷宫中探险。
 * 你们可以通过扩展该游戏的功能使它更有趣!.
 *
 * 如果想开始执行这个游戏，用户需要创建Game类的一个实例并调用"play"方法。
 *
 * Game类的实例将创建并初始化所有其他类:它创建所有房间，并将它们连接成迷宫；它创建解析器
 * 接收用户输入，并将用户输入转换成命令后开始运行游戏。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */

import java.util.Stack;

public class Game
{
    private Parser parser;
    private Room currentRoom;
    private Stack<Room> history;  // 添加历史记录堆栈

    public Game()
    {
        createRooms();
        parser = new Parser();
        history = new Stack<>();  // 初始化历史记录堆栈
    }    private void createRooms()
    {
        Room outside, theater, pub, lab, office;

        // create the rooms
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");

        // initialise room exits
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);

        pub.setExit("east", outside);
        
        // 添加物品到房间
        outside.addItem("bench");
        outside.addItem("tree");
        theater.addItem("chair");
        theater.addItem("projector");
        pub.addItem("beer");
        pub.addItem("wine");
        lab.addItem("computer");
        lab.addItem("whiteboard");
        office.addItem("desk");
        office.addItem("document");

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        currentRoom = outside;  // start game outside
    }
    
    public void play()
    {
        printWelcome();

        // Enter the main command loop.  Here we repeatedly read commands and
        // execute them until the game is over.

        boolean finished = false;
        while (! finished) {
            ICommand command = parser.getCommand();
            if(command == null) {
                System.out.println("I don't understand...");
            } else {
                finished = command.execute(this);
            }
        }

        System.out.println("Thank you for playing.  Good bye.");
    }

    private void printWelcome()
    {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(currentRoom.getLongDescription());
    }

    public Room getCurrentRoom() {
        return currentRoom;
    }

    public void setCurrentRoom(Room room) {
        if (currentRoom != null) {
            history.push(currentRoom);  // 将当前房间加入历史记录
        }
        this.currentRoom = room;
    }
    
    /**
     * 返回上一个房间
     * 
     * @return 如果有历史记录则返回true，否则返回false
     */
    public boolean goBack() {
        if (history.isEmpty()) {
            return false;
        }
        currentRoom = history.pop();
        return true;
    }
}