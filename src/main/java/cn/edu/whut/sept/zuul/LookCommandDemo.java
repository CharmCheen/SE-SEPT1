package cn.edu.whut.sept.zuul;

/**
 * 演示Look命令功能的类
 * 这是一个简化版的Game类，专注于展示look命令的效果
 */
public class LookCommandDemo {
    private Room currentRoom;
    
    /**
     * 初始化演示环境
     */
    public LookCommandDemo() {
        createRooms();
    }
    
    /**
     * 创建所有房间并添加物品
     */
    private void createRooms() {
        Room outside, theater, pub, lab, office;
        
        // 创建房间
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");
        
        // 添加物品到房间
        outside.addItem("bench");
        outside.addItem("tree");
        theater.addItem("chair");
        theater.addItem("projector");
        pub.addItem("beer");
        pub.addItem("table");
        lab.addItem("computer");
        lab.addItem("whiteboard");
        office.addItem("desk");
        office.addItem("coffee machine");
        
        // 设置出口
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);
        
        theater.setExit("west", outside);
        
        pub.setExit("east", outside);
        
        lab.setExit("north", outside);
        lab.setExit("east", office);
        
        office.setExit("west", lab);
        
        // 设置初始房间
        currentRoom = outside;
    }
    
    /**
     * 执行look命令并显示结果
     */
    public void demonstrateLookCommand() {
        System.out.println("=== Look Command Demonstration ===");
        System.out.println("\n1. 正确使用look命令（无参数）:");
        System.out.println("命令: look");
        System.out.println("输出:");
        LookCommand lookCommand = new LookCommand();
        lookCommand.execute(new Game() {
            @Override
            public Room getCurrentRoom() {
                return currentRoom;
            }
        });
        
        System.out.println("\n2. 错误使用look命令（带参数）:");
        System.out.println("命令: look something");
        System.out.println("输出:");
        LookCommand lookWithParam = new LookCommand();
        lookWithParam.setSecondWord("something");
        lookWithParam.execute(new Game() {
            @Override
            public Room getCurrentRoom() {
                return currentRoom;
            }
        });
        
        // 移动到另一个房间
        System.out.println("\n3. 移动到另一个房间并使用look命令:");
        currentRoom = currentRoom.getExit("east"); // 移动到theater
        System.out.println("已移动到: " + currentRoom.getShortDescription());
        System.out.println("命令: look");
        System.out.println("输出:");
        lookCommand.execute(new Game() {
            @Override
            public Room getCurrentRoom() {
                return currentRoom;
            }
        });
    }
    
    /**
     * 主方法
     */
    public static void main(String[] args) {
        LookCommandDemo demo = new LookCommandDemo();
        demo.demonstrateLookCommand();
    }
}