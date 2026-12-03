package cn.edu.whut.sept.zuul;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

/**
 * World of Zuul 的轻量单元测试类。
 * 不依赖第三方库，直接用 main 方法运行；覆盖正向与反向场景。
 */
public class ZuulTest
{
    private static int passed = 0;
    private static int failed = 0;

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
        testGameDispatchAndBack();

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
        check("reject unknown", !words.isCommand("walk"));
        check("reject null", !words.isCommand(null));
        check("reject uppercase", !words.isCommand("GO"));
        check("command list contains go", words.getCommandList().contains("go"));
        check("command list contains items", words.getCommandList().contains("items"));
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

        room.addItem(key);
        check("find item", room.findItem("key") == key);
        check("find item ignoring case", room.findItem("KEY") == key);
        check("find missing item", room.findItem("coin") == null);
        check("item string contains description", room.getItemsString().contains("a small key"));

        check("remove existing item", room.removeItem(key));
        check("remove same item twice fails", !room.removeItem(key));
        check("room empty after removal", room.getItemsString().contains("no items"));
    }

    /** 测试 Item 的 getter 和 toString。 */
    private static void testItem()
    {
        System.out.println("-- Item --");
        Item cookie = new Item("cookie", "a magic cookie", 0.2);
        eq("item name", "cookie", cookie.getName());
        eq("item description", "a magic cookie", cookie.getDescription());
        check("item weight", Math.abs(cookie.getWeight() - 0.2) < 1e-9);
        check("item toString", cookie.toString().contains("weight: 0.2"));
    }

    /** 测试玩家背包、负重上限和移除物品。 */
    private static void testPlayer()
    {
        System.out.println("-- Player --");
        Player player = new Player("Tester", 1.0);
        Item map = new Item("map", "a folded map", 0.1);
        Item beer = new Item("beer", "a glass of beer", 0.5);
        Item desk = new Item("desk", "a heavy desk", 5.0);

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

    /** 用指定的一行输入构造 Parser 并解析，测试后恢复标准输入。 */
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

    /** 读取对象的私有字段。 */
    private static Object getField(Object target, String name) throws Exception
    {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }

    /** 调用对象的私有方法。 */
    private static Object invoke(Object target, String name, Class<?>[] types, Object... args)
            throws Exception
    {
        Method method = target.getClass().getDeclaredMethod(name, types);
        method.setAccessible(true);
        return method.invoke(target, args);
    }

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

    private static void eq(String name, Object expected, Object actual)
    {
        boolean ok = (expected == null) ? (actual == null) : expected.equals(actual);
        if(!ok) {
            System.out.println("       expected=<" + expected + "> actual=<" + actual + ">");
        }
        check(name, ok);
    }

    private static void eq(String name, double expected, double actual)
    {
        check(name, Math.abs(expected - actual) < 1e-9);
    }
}
