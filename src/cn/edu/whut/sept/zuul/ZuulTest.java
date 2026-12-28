package cn.edu.whut.sept.zuul;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

/**
 * World of Zuul 的轻量单元测试类。
 * 不依赖第三方库，直接用 main 方法运行；覆盖正向与反向场景。
 * 通过反射访问私有字段和方法，以便测试游戏内部状态变化。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class ZuulTest
{
    /** 通过的断言数量。 */
    private static int passed = 0;

    /** 失败的断言数量。 */
    private static int failed = 0;

    /**
     * 测试入口，依次运行所有测试用例。
     *
     * @param args 命令行参数，本测试类未使用
     * @throws Exception 反射调用失败时抛出
     */
    public static void main(String[] args) throws Exception
    {
        System.out.println("==== World of Zuul unit tests ====");

        testCommandWords();
        testCommand();
        testParser();
        testRoomExits();
        testRoomItems();
        testItem();
        testPlayer();
        testTeleportRoom();
        testGameDispatchAndBack();
        testTeleportAndCookie();
        testDropAll();

        System.out.println();
        System.out.println("==== Result: " + passed + " passed, " + failed + " failed ====");
        if(failed > 0) {
            System.exit(1);
        }
    }

    /** 测试合法命令与非法命令的识别。 */
    private static void testCommandWords()
    {
        System.out.println("-- CommandWords --");
        CommandWords words = new CommandWords();
        check("accept go", words.isCommand("go"));
        check("accept quit", words.isCommand("quit"));
        check("accept help", words.isCommand("help"));
        check("accept look", words.isCommand("look"));
        check("accept back", words.isCommand("back"));
        check("accept take", words.isCommand("take"));
        check("accept drop", words.isCommand("drop"));
        check("accept items", words.isCommand("items"));
        check("accept eat", words.isCommand("eat"));
        check("reject unknown", !words.isCommand("walk"));
        check("reject null", !words.isCommand(null));
        check("reject uppercase", !words.isCommand("GO"));
        check("command list contains go", words.getCommandList().contains("go"));
        check("command list contains items", words.getCommandList().contains("items"));
        check("command list contains eat", words.getCommandList().contains("eat"));
    }

    /** 测试 Command 对象的字段与判定方法。 */
    private static void testCommand()
    {
        System.out.println("-- Command --");
        Command go = new Command("go", "east");
        eq("getCommandWord", "go", go.getCommandWord());
        eq("getSecondWord", "east", go.getSecondWord());
        check("known command not unknown", !go.isUnknown());
        check("has second word", go.hasSecondWord());

        Command help = new Command("help", null);
        check("known command help", !help.isUnknown());
        check("no second word", !help.hasSecondWord());

        Command unknown = new Command(null, "xx");
        check("unknown command", unknown.isUnknown());
        check("unknown keeps second word", unknown.hasSecondWord());
    }

    /** 测试 Parser 对合法、非法和空输入行的解析。 */
    private static void testParser()
    {
        System.out.println("-- Parser --");
        Command goEast = parse("go east");
        eq("parse command word", "go", goEast.getCommandWord());
        eq("parse second word", "east", goEast.getSecondWord());

        Command unknown = parse("walk north");
        check("parse unknown command", unknown.isUnknown());
        eq("unknown keeps second word", "north", unknown.getSecondWord());

        Command empty = parse("");
        check("empty line unknown", empty.isUnknown());
        check("empty line has no second word", !empty.hasSecondWord());

        Command oneWord = parse("look");
        eq("parse one word command", "look", oneWord.getCommandWord());
        check("one word has no second", !oneWord.hasSecondWord());
    }

    /** 测试房间的出口设置、查询和出口字符串。 */
    private static void testRoomExits()
    {
        System.out.println("-- Room exits --");
        Room outside = new Room("outside");
        Room lab = new Room("lab");
        outside.setExit("south", lab);

        check("existing exit returns room", outside.getExit("south") == lab);
        check("missing exit returns null", outside.getExit("north") == null);
        check("exit string has prefix", outside.getExitString().startsWith("Exits:"));
        check("exit string has direction", outside.getExitString().contains("south"));
        eq("short description", "outside", outside.getShortDescription());
    }

    /** 测试房间物品的添加、查找、移除和显示。 */
    private static void testRoomItems()
    {
        System.out.println("-- Room items --");
        Room room = new Room("room");
        Item key = new Item("key", "a small key", 0.1);
        check("empty room item string", room.getItemsString().contains("no items"));
        check("empty room total weight is zero", Math.abs(room.getTotalWeight()) < 1e-9);
        check("empty room weight string", room.getItemsString().contains("Total weight: 0.0"));

        room.addItem(key);
        check("find item", room.findItem("key") == key);
        check("find item ignoring case", room.findItem("KEY") == key);
        check("find missing item", room.findItem("coin") == null);
        check("item string contains description", room.getItemsString().contains("a small key"));
        check("room total weight after add", Math.abs(room.getTotalWeight() - 0.1) < 1e-9);
        check("room weight string", room.getItemsString().contains("Total weight: 0.1"));

        check("remove existing item", room.removeItem(key));
        check("remove same item twice fails", !room.removeItem(key));
        check("room empty after removal", room.getItemsString().contains("no items"));
    }

    /** 测试 Item 的 getter、魔法标记和 toString。 */
    private static void testItem()
    {
        System.out.println("-- Item --");
        Item cookie = new Item("cookie", "a magic cookie", 0.2);
        eq("item name", "cookie", cookie.getName());
        eq("item description", "a magic cookie", cookie.getDescription());
        check("item weight", Math.abs(cookie.getWeight() - 0.2) < 1e-9);
        check("item toString", cookie.toString().contains("weight: 0.2"));
        check("ordinary item not magic", !cookie.isMagic());

        Item magicCookie = new Item("cookie", "a magic cookie", 0.2, true);
        check("magic item flag", magicCookie.isMagic());
        check("magic item toString", magicCookie.toString().contains("[magic]"));
    }

    /** 测试玩家背包、负重上限、当前房间和吃饼干效果。 */
    private static void testPlayer()
    {
        System.out.println("-- Player --");
        Player player = new Player("Tester", 1.0);
        Item map = new Item("map", "a folded map", 0.1);
        Item beer = new Item("beer", "a glass of beer", 0.5);
        Item desk = new Item("desk", "a heavy desk", 5.0);
        Item magicCookie = new Item("cookie", "a magic cookie", 0.2, true);

        eq("player name", "Tester", player.getName());
        eq("max weight", 1.0, player.getMaxWeight());
        Room startRoom = new Room("start");
        player.setCurrentRoom(startRoom);
        check("player room set/get", player.getCurrentRoom() == startRoom);
        player.setCurrentRoom(null);
        check("player room can be cleared", player.getCurrentRoom() == null);
        check("empty weight", Math.abs(player.getTotalWeight()) < 1e-9);
        check("can carry light item", player.canCarry(beer));
        check("cannot carry heavy item", !player.canCarry(desk));

        player.take(map);
        player.take(beer);
        check("total weight after take", Math.abs(player.getTotalWeight() - 0.6) < 1e-9);
        check("cannot exceed limit", !player.canCarry(desk));
        check("inventory string", player.getItemsString().contains("a folded map"));
        check("inventory weight string", player.getItemsString().contains("0.6 / 1.0"));

        check("remove item ignoring case", player.removeItem("MAP") == map);
        check("remove missing item fails", player.removeItem("coin") == null);
        check("weight after remove", Math.abs(player.getTotalWeight() - 0.5) < 1e-9);

        player.setMaxWeight(0.4);
        eq("updated max weight", 0.4, player.getMaxWeight());
        check("cannot carry after limit lowered", !player.canCarry(beer));

        double bonus = player.eat(magicCookie);
        check("magic cookie gives bonus", Math.abs(bonus - 0.5) < 1e-9);
        check("max weight after cookie", Math.abs(player.getMaxWeight() - 0.9) < 1e-9);
        double ordinaryBonus = player.eat(map);
        check("ordinary item gives no bonus", Math.abs(ordinaryBonus) < 1e-9);
    }

    /** 测试传送房间的目的地管理、随机传送和继承的房间能力。 */
    private static void testTeleportRoom()
    {
        System.out.println("-- TeleportRoom --");
        TeleportRoom portal = new TeleportRoom("a teleport chamber");
        Room a = new Room("a");
        Room b = new Room("b");
        check("empty portal has no destination",
                portal.getRandomDestination(new FixedRandom()) == null);
        portal.addDestination(a);
        portal.addDestination(b);
        check("fixed random picks first destination",
                portal.getRandomDestination(new FixedRandom()) == a);
        check("portal description mentions teleport",
                portal.getLongDescription().contains("teleport"));
        check("portal inherits exit string", portal.getExitString().startsWith("Exits:"));
    }

    /** 测试 Game 的命令分派、go/back 状态变化与 quit 边界。 */
    private static void testGameDispatchAndBack() throws Exception
    {
        System.out.println("-- Game dispatch and back --");
        Game game = new Game();

        Room start = (Room) getField(game, "currentRoom");
        eq("start room", "outside the main entrance of the university", start.getShortDescription());
        Player player = (Player) getField(game, "player");
        check("player starts at room", player.getCurrentRoom() == start);

        boolean unknown = (Boolean) invoke(game, "processCommand",
                new Class<?>[] { Command.class }, new Command(null, "x"));
        check("unknown command returns false", !unknown);

        boolean quitWithArg = (Boolean) invoke(game, "processCommand",
                new Class<?>[] { Command.class }, new Command("quit", "now"));
        check("quit with argument returns false", !quitWithArg);

        boolean goEast = (Boolean) invoke(game, "processCommand",
                new Class<?>[] { Command.class }, new Command("go", "east"));
        check("go command returns false", !goEast);
        Room theater = (Room) getField(game, "currentRoom");
        eq("go east changes room", "in a lecture theater", theater.getShortDescription());
        check("player room follows go", player.getCurrentRoom() == theater);

        boolean back = (Boolean) invoke(game, "processCommand",
                new Class<?>[] { Command.class }, new Command("back", null));
        check("back command returns false", !back);
        Room afterBack = (Room) getField(game, "currentRoom");
        check("back restores room", afterBack == start);
        check("player room follows back", player.getCurrentRoom() == start);

        boolean backAgain = (Boolean) invoke(game, "processCommand",
                new Class<?>[] { Command.class }, new Command("back", null));
        check("second back returns false", !backAgain);
        check("at start after second back", getField(game, "currentRoom") == start);
        check("history empty", ((java.util.Stack<?>) getField(game, "roomHistory")).empty());

        boolean quit = (Boolean) invoke(game, "processCommand",
                new Class<?>[] { Command.class }, new Command("quit", null));
        check("quit returns true", quit);
    }

    /** 测试传送触发、魔法饼干拾取与 eat 命令的完整流程。 */
    private static void testTeleportAndCookie() throws Exception
    {
        System.out.println("-- Game teleport and cookie --");
        Game game = new Game(new FixedRandom());
        Room start = (Room) getField(game, "currentRoom");
        Item cookie = start.findItem("cookie");
        check("magic cookie placed in first room", cookie != null && cookie.isMagic());

        Player player = (Player) getField(game, "player");
        invoke(game, "processCommand", new Class<?>[] { Command.class }, new Command("take", "cookie"));
        check("player picked up cookie", player.getItemsString().contains("magic cookie"));
        invoke(game, "processCommand", new Class<?>[] { Command.class }, new Command("eat", "cookie"));
        check("eat raises max weight", Math.abs(player.getMaxWeight() - 1.5) < 1e-9);

        invoke(game, "processCommand", new Class<?>[] { Command.class }, new Command("go", "south"));
        Room lab = (Room) getField(game, "currentRoom");
        check("go south reaches lab", lab.getShortDescription().contains("computing lab"));

        invoke(game, "processCommand", new Class<?>[] { Command.class }, new Command("go", "south"));
        Room afterTeleport = (Room) getField(game, "currentRoom");
        check("player left teleport chamber", !(afterTeleport instanceof TeleportRoom));
        check("teleport lands on first destination", afterTeleport == start);
        check("player room follows teleport", player.getCurrentRoom() == afterTeleport);

        invoke(game, "processCommand", new Class<?>[] { Command.class }, new Command("back", null));
        check("back after teleport returns to lab", getField(game, "currentRoom") == lab);
    }

    /** 测试 drop all 清空背包并把全部物品放回当前房间。 */
    private static void testDropAll() throws Exception
    {
        System.out.println("-- Game drop all --");
        Game game = new Game(new FixedRandom());
        Player player = (Player) getField(game, "player");
        Room start = (Room) getField(game, "currentRoom");

        invoke(game, "processCommand", new Class<?>[] { Command.class }, new Command("take", "map"));
        check("took map", player.getItemsString().contains("a folded map"));
        invoke(game, "processCommand", new Class<?>[] { Command.class }, new Command("take", "cookie"));
        check("took cookie", player.getItemsString().contains("magic cookie"));
        check("player weight before drop all", Math.abs(player.getTotalWeight() - 0.3) < 1e-9);

        invoke(game, "processCommand", new Class<?>[] { Command.class }, new Command("drop", "ALL"));
        check("backpack empty after drop all", Math.abs(player.getTotalWeight()) < 1e-9);
        check("map returned to room", start.findItem("map") != null);
        check("cookie returned to room", start.findItem("cookie") != null);
        check("room total weight includes returned items",
                Math.abs(start.getTotalWeight() - 0.3) < 1e-9);
        check("room string shows total weight", start.getItemsString().contains("Total weight: 0.3"));

        invoke(game, "processCommand", new Class<?>[] { Command.class }, new Command("drop", "all"));
        check("second drop all leaves room items intact",
                start.findItem("map") != null && start.findItem("cookie") != null);
    }

    /** 固定返回 0 的随机数生成器，使传送目的地与魔法饼干位置可预测。 */
    private static class FixedRandom extends java.util.Random
    {
        /** 序列化版本号。 */
        private static final long serialVersionUID = 1L;

        /**
         * 总是选择第一个候选值。
         *
         * @param bound 候选数量
         * @return 固定返回 0
         */
        @Override
        public int nextInt(int bound)
        {
            return 0;
        }
    }

    /**
     * 用指定的一行输入构造 Parser 并解析，测试后恢复标准输入。
     *
     * @param line 模拟用户输入的一行文字
     * @return 解析得到的命令
     */
    private static Command parse(String line)
    {
        InputStream original = System.in;
        try {
            System.setIn(new ByteArrayInputStream((line + "\n").getBytes(StandardCharsets.UTF_8)));
            return new Parser().getCommand();
        }
        finally {
            System.setIn(original);
        }
    }

    /**
     * 读取对象的私有字段。
     *
     * @param target 目标对象
     * @param name   字段名
     * @return 字段值
     * @throws Exception 字段不存在或不可访问时抛出
     */
    private static Object getField(Object target, String name) throws Exception
    {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }

    /**
     * 调用对象的私有方法。
     *
     * @param target 目标对象
     * @param name   方法名
     * @param types  方法参数类型数组
     * @param args   实参列表
     * @return 方法返回值（void 方法返回 null）
     * @throws Exception 方法不存在或调用失败时抛出
     */
    private static Object invoke(Object target, String name, Class<?>[] types, Object... args)
            throws Exception
    {
        Method method = target.getClass().getDeclaredMethod(name, types);
        method.setAccessible(true);
        return method.invoke(target, args);
    }

    /**
     * 记录一条断言结果。
     *
     * @param name      断言名称
     * @param condition 断言条件
     */
    private static void check(String name, boolean condition)
    {
        if(condition) {
            passed++;
            System.out.println("[PASS] " + name);
        }
        else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }

    /**
     * 比较对象是否相等并记录断言结果。
     *
     * @param name     断言名称
     * @param expected 期望值
     * @param actual   实际值
     */
    private static void eq(String name, Object expected, Object actual)
    {
        boolean ok = (expected == null) ? (actual == null) : expected.equals(actual);
        if(!ok) {
            System.out.println("       expected=<" + expected + "> actual=<" + actual + ">");
        }
        check(name, ok);
    }

    /**
     * 比较浮点数是否近似相等并记录断言结果。
     *
     * @param name     断言名称
     * @param expected 期望值
     * @param actual   实际值
     */
    private static void eq(String name, double expected, double actual)
    {
        check(name, Math.abs(expected - actual) < 1e-9);
    }
}
