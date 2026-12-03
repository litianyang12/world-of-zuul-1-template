/**
 * 该类是“World-of-Zuul”应用程序的主类。
 * 《World of Zuul》是一款简单的文本冒险游戏。用户可以在一些房间组成的迷宫中探险。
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
    private Player player;

    /**
     * 创建游戏并初始化内部数据和解析器。
     */
    public Game()
    {
        createRooms();
        parser = new Parser();
        roomHistory = new Stack<>();
        player = new Player("Adventurer", 1.0);
        player.setCurrentRoom(currentRoom);
        createActions();
    }

    /**
     * 命令动作接口。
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
        actions.put("take", command -> { takeItem(command); return false; });
        actions.put("drop", command -> { dropItem(command); return false; });
        actions.put("items", command -> { showItems(command); return false; });
        actions.put("quit", this::quit);
    }

    /**
     * 创建房间、出口和物品。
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
        office.addItem(new Item("desk", "a heavy desk", 5.0));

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
     * 输出欢迎信息。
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
     * 执行用户命令。
     *
     * @param command 用户命令
     * @return 是否退出游戏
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
     * 输出帮助信息。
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
     * 移动到指定方向的房间，并记录历史。
     *
     * @param command 移动命令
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
            player.setCurrentRoom(currentRoom);
            printLocationInfo();
        }
    }

    /**
     * 返回上一个房间，可连续回退。
     *
     * @param command back 命令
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
        player.setCurrentRoom(currentRoom);
        printLocationInfo();
    }

    /**
     * 查看当前房间信息。
     *
     * @param command look 命令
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
     * 拾取房间内的物品，超过负重上限时给出提示。
     *
     * @param command take 命令
     */
    private void takeItem(Command command)
    {
        if(!command.hasSecondWord()) {
            System.out.println("Take what?");
            return;
        }

        String itemName = command.getSecondWord();
        Item item = currentRoom.findItem(itemName);

        if(item == null) {
            System.out.println("There is no " + itemName + " here.");
            return;
        }
        if(!player.canCarry(item)) {
            System.out.println("It's too heavy to carry!");
            return;
        }

        currentRoom.removeItem(item);
        player.take(item);
        System.out.println("You took the " + item.getDescription() + ".");
        printLocationInfo();
    }

    /**
     * 丢弃随身物品到当前房间。
     *
     * @param command drop 命令
     */
    private void dropItem(Command command)
    {
        if(!command.hasSecondWord()) {
            System.out.println("Drop what?");
            return;
        }

        String itemName = command.getSecondWord();
        Item item = player.removeItem(itemName);

        if(item == null) {
            System.out.println("You don't have a " + itemName + ".");
            return;
        }

        currentRoom.addItem(item);
        System.out.println("You dropped the " + item.getDescription() + ".");
        printLocationInfo();
    }

    /**
     * 显示玩家随身物品和当前房间物品。
     *
     * @param command items 命令
     */
    private void showItems(Command command)
    {
        if(command.hasSecondWord()) {
            System.out.println("Items what?");
            return;
        }
        System.out.println(player.getItemsString());
        System.out.println(currentRoom.getItemsString());
    }

    /**
     * 输出当前房间信息。
     */
    private void printLocationInfo()
    {
        System.out.println("You are " + currentRoom.getShortDescription() + ".");
        System.out.println(currentRoom.getExitString());
        System.out.println(currentRoom.getItemsString());
    }

    /**
     * 退出游戏。
     *
     * @return 是否退出
     */
    private boolean quit(Command command)
    {
        if(command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        return true;
    }
}
