package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.Stack;

/**
 * 该类是“World-of-Zuul”应用程序的主类。
 * 《World of Zuul》是一款简单的文本冒险游戏。用户可以在一些房间组成的迷宫中探险。
 *
 * 如果想开始执行这个游戏，用户需要创建 Game 类的一个实例并调用“play”方法。
 * Game 类的实例创建并初始化所有其他对象：创建房间、连接出口、创建解析器、
 * 创建玩家，并把用户输入分派到对应命令的处理逻辑。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Game
{
    /** 命令解析器。 */
    private Parser parser;

    /** 玩家当前所在的房间。 */
    private Room currentRoom;

    /** 命令词到处理动作的映射。 */
    private Map<String, CommandAction> actions;

    /** 玩家走过的房间历史栈，用于 back 命令。 */
    private Stack<Room> roomHistory;

    /** 玩家对象，保存姓名、当前房间和随身物品。 */
    private Player player;

    /** 随机数生成器，用于传送房间与魔法饼干的随机放置。 */
    private Random random;

    /**
     * 创建游戏，使用系统随机数生成器。
     */
    public Game()
    {
        this(new Random());
    }

    /**
     * 创建游戏，使用指定的随机数生成器，便于测试时固定随机结果。
     *
     * @param random 随机数生成器
     */
    public Game(Random random)
    {
        this.random = random;
        createRooms();
        parser = new Parser();
        roomHistory = new Stack<>();
        player = new Player("Adventurer", 1.0);
        player.setCurrentRoom(currentRoom);
        createActions();
    }

    /**
     * 命令动作接口：把一条命令映射为一段可执行行为。
     */
    @FunctionalInterface
    private interface CommandAction
    {
        /**
         * 执行一条命令。
         *
         * @param command 用户命令
         * @return 是否需要退出游戏
         */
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
        actions.put("eat", command -> { eatCookie(command); return false; });
        actions.put("quit", this::quit);
    }

    /**
     * 创建房间、出口和物品，包括传送房间与随机放置的魔法饼干。
     */
    private void createRooms()
    {
        Room outside, theater, pub, lab, office;
        TeleportRoom teleport;

        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");
        teleport = new TeleportRoom("in a strange teleport chamber");

        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);
        pub.setExit("east", outside);
        lab.setExit("north", outside);
        lab.setExit("east", office);
        lab.setExit("south", teleport);
        office.setExit("west", lab);
        teleport.setExit("north", lab);

        teleport.addDestination(outside);
        teleport.addDestination(theater);
        teleport.addDestination(pub);
        teleport.addDestination(office);

        outside.addItem(new Item("map", "a folded map", 0.1));
        pub.addItem(new Item("beer", "a glass of beer", 0.5));
        office.addItem(new Item("desk", "a heavy desk", 5.0));

        // 在所有普通房间中随机选一个放置魔法饼干
        Room[] rooms = { outside, theater, pub, lab, office };
        Room cookieRoom = rooms[random.nextInt(rooms.length)];
        cookieRoom.addItem(new Item("cookie", "a magic cookie", 0.2, true));

        currentRoom = outside;
    }

    /**
     * 游戏主控循环，直到用户输入退出命令后结束整个程序。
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
     * 执行用户命令，按命令词从映射表中取出动作并执行。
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
     * 输出帮助信息，命令列表由 Parser 从 CommandWords 自动生成。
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
     * 移动到指定方向的房间，记录历史；若进入传送房间则立即随机传送。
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
            player.setCurrentRoom(currentRoom);

            // 历史栈保留进入传送房间前的位置，因此 back 可回到原房间
            if(currentRoom instanceof TeleportRoom) {
                TeleportRoom portal = (TeleportRoom) currentRoom;
                Room destination = portal.getRandomDestination(random);
                if(destination != null) {
                    System.out.println("A mysterious force teleports you away!");
                    currentRoom = destination;
                    player.setCurrentRoom(currentRoom);
                }
            }
            printLocationInfo();
        }
    }

    /**
     * 返回上一个房间，重复执行可逐级回退到起点。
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
     * 查看当前房间的完整信息。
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
     * @param command take 命令，第二个词为物品名称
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
     * 丢弃随身物品到当前房间；输入 drop all 可丢弃全部物品。
     *
     * @param command drop 命令，第二个词为物品名称或 all
     */
    private void dropItem(Command command)
    {
        if(!command.hasSecondWord()) {
            System.out.println("Drop what?");
            return;
        }

        String itemName = command.getSecondWord();
        if("all".equalsIgnoreCase(itemName)) {
            ArrayList<Item> dropped = player.dropAll();
            if(dropped.isEmpty()) {
                System.out.println("You are carrying nothing.");
                return;
            }
            for(Item droppedItem : dropped) {
                currentRoom.addItem(droppedItem);
            }
            System.out.println("You dropped everything.");
            printLocationInfo();
            return;
        }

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
     * 执行 eat 命令，吃掉背包中的魔法饼干以提升最大负重。
     *
     * @param command eat 命令，第二个词为物品名称
     */
    private void eatCookie(Command command)
    {
        if(!command.hasSecondWord()) {
            System.out.println("Eat what?");
            return;
        }

        String itemName = command.getSecondWord();
        Item item = player.removeItem(itemName);
        if(item == null) {
            System.out.println("You don't have a " + itemName + ".");
            return;
        }

        double bonus = player.eat(item);
        if(bonus <= 0) {
            player.take(item);
            System.out.println("That is not a magic cookie.");
            return;
        }
        System.out.println("You ate the magic cookie! Max weight is now " + player.getMaxWeight() + ".");
    }

    /**
     * 输出当前房间信息，包括描述、出口和物品。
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
     * @param command quit 命令
     * @return 如果游戏需要退出则返回 true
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
