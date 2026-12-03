/**
 * 该类是“World-of-Zuul”应用程序的主类。
 * 《World of Zuul》是一款简单的文本冒险游戏。用户可以在一些房间组成的迷宫中探险。
 * 你们可以通过扩展该游戏的功能使它更有趣!.
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

public class Game
{
    private Parser parser;
    private Room currentRoom;
    private Map<String, CommandAction> actions;
    private Stack<Room> roomHistory;

    /**
     * 创建游戏并初始化内部数据和解析器。
     */
    public Game()
    {
        createRooms();
        parser = new Parser();
        roomHistory = new Stack<>();
        createActions();
    }

    /**
     * 命令动作接口：把一条命令映射为一段可执行行为。
     */
    @FunctionalInterface
    private interface CommandAction
    {
        boolean execute(Command command);
    }

    /**
     * 创建命令词到处理动作的映射。
     */
    private void createActions()
    {
        actions = new HashMap<>();
        actions.put("help", command -> { printHelp(); return false; });
        actions.put("go", command -> { goRoom(command); return false; });
        actions.put("look", command -> { look(command); return false; });
        actions.put("back", command -> { goBack(command); return false; });
        actions.put("quit", this::quit);
    }

    /**
     * 创建所有房间对象、连接出口，并放置物品。
     */
    private void createRooms()
    {
        Room outside, theater, pub, lab, office;

        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");

        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);
        pub.setExit("east", outside);
        lab.setExit("north", outside);
        lab.setExit("east", office);
        office.setExit("west", lab);

        outside.addItem(new Item("map", "a folded map", 0.1));
        pub.addItem(new Item("beer", "a glass of beer", 0.5));
        lab.addItem(new Item("cookie", "a magic cookie", 0.2));

        currentRoom = outside;
    }

    /**
     * 游戏主控循环。
     */
    public void play()
    {
        printWelcome();

        boolean finished = false;
        while (! finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 向用户输出欢迎信息。
     */
    private void printWelcome()
    {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        printLocationInfo();
    }

    /**
     * 执行用户输入的游戏指令。
     *
     * @param command 待处理的游戏指令
     * @return 如果是退出指令则返回 true
     */
    private boolean processCommand(Command command)
    {
        if(command.isUnknown()) {
            System.out.println("I don't know what you mean...");
            return false;
        }

        String commandWord = command.getCommandWord();
        CommandAction action = actions.get(commandWord);
        if(action == null) {
            System.out.println("I don't know what you mean...");
            return false;
        }
        return action.execute(command);
    }

    /**
     * 执行 help 指令，打印帮助信息。
     */
    private void printHelp()
    {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        System.out.println(parser.getCommandList());
    }

    /**
     * 执行 go 指令，移动到指定方向的房间，并把当前房间压入历史栈。
     *
     * @param command 包含方向作为第二个词的命令
     */
    private void goRoom(Command command)
    {
        if(!command.hasSecondWord()) {
            System.out.println("Go where?");
            return;
        }

        String direction = command.getSecondWord();
        Room nextRoom = currentRoom.getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        }
        else {
            roomHistory.push(currentRoom);
            currentRoom = nextRoom;
            printLocationInfo();
        }
    }

    /**
     * 执行 back 指令，返回上一个房间；重复执行可逐级回退到起点。
     *
     * @param command 用户输入的命令
     */
    private void goBack(Command command)
    {
        if(command.hasSecondWord()) {
            System.out.println("Back where?");
            return;
        }
        if(roomHistory.empty()) {
            System.out.println("You can't go back to nothing!");
            return;
        }
        currentRoom = roomHistory.pop();
        printLocationInfo();
    }

    /**
     * 执行 look 指令，查看当前房间的完整信息。
     *
     * @param command 用户输入的命令
     */
    private void look(Command command)
    {
        if(command.hasSecondWord()) {
            System.out.println("Look what?");
            return;
        }
        printLocationInfo();
    }

    /**
     * 输出当前房间的位置信息，包括描述、出口和物品。
     */
    private void printLocationInfo()
    {
        System.out.println("You are " + currentRoom.getShortDescription() + ".");
        System.out.println(currentRoom.getExitString());
        System.out.println(currentRoom.getItemsString());
    }

    /**
     * 执行 quit 指令。
     *
     * @return 如果游戏需要退出则返回 true
     */
    private boolean quit(Command command)
    {
        if(command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        else {
            return true;
        }
    }
}
