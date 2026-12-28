# 软件工程实训任务一报告

## 1. 样例工程结构分析

### 1.1 包结构

所有类都位于 `cn.edu.whut.sept.zuul` 包下，源码目录为：

`src/cn/edu/whut/sept/zuul/`

样例工程原本有 6 个类：`Main`、`Game`、`Parser`、`CommandWords`、`Command`、`Room`。完成扩充后新增 4 个类 `Item`、`Player`、`TeleportRoom`、`ZuulTest`，共 10 个源文件。

### 1.2 类职责

- **Main**：程序入口。`main` 方法创建 `Game` 实例并调用 `play()` 启动游戏。
- **Game**：主控类。持有 `Parser`、`Room`、`Player`、`Stack<Room>` 与命令映射表；负责创建房间、构建迷宫、运行主循环、分派命令，并处理传送与拾取等游戏规则。
- **Parser**：解析器。用 `Scanner` 读取用户输入的一行，拆成第一个词和第二个词，通过 `CommandWords` 校验后生成 `Command` 对象。
- **CommandWords**：保存合法命令集合；提供 `isCommand()` 校验、`showAll()` 与 `getCommandList()`。当前注册 9 个命令：`go`、`quit`、`help`、`look`、`back`、`take`、`drop`、`items`、`eat`。
- **Command**：封装一条命令，字段为 `commandWord` 和 `secondWord`；未知命令的 `commandWord` 为 `null`。
- **Room**：表示一个房间。保存描述、出口映射 `HashMap<String, Room> exits` 和物品列表 `ArrayList<Item>`；提供 `getTotalWeight()` 统计房间物品总重量。
- **Item**：表示一个物品，字段为 `name`、`description`、`weight`、`magic`；魔法饼干可通过 `isMagic()` 识别。
- **Player**：表示玩家，保存姓名、当前房间、随身物品与最大负重；提供 `canCarry()`、`take()`、`removeItem()`、`dropAll()`、`eat()`。
- **TeleportRoom**：继承 `Room` 的特殊房间，维护传送目的地列表，进入时随机传送到另一个房间。
- **ZuulTest**：轻量单元测试类，用反射与输入替换验证各模块行为。

### 1.3 UML 类图

README 明确允许“结合 markdown 语法和 mermaid 插件绘制所需图形”，因此本报告用 Mermaid 类图描述软件结构。Mermaid 源码写在 Markdown 中，在 GitHub 页面打开 `REPORT.md` 时会自动渲染成图；用记事本查看时只能看到 `classDiagram` 代码，这是正常的。

为了既体现“样例工程”的原始结构，又体现扩充后的最终结构，下面给出两张类图：扩充前为原始 6 个类，扩充后为加入物品、玩家、传送房间和测试类后的 10 个类。

#### 1.3.1 扩充前：原始样例工程 UML 类图

```mermaid
classDiagram
    class Main {
        +main(String[] args)
    }
    class Game {
        -Parser parser
        -Room currentRoom
        +Game()
        +play()
        -createRooms()
        -printWelcome()
        -processCommand(Command)
        -printHelp()
        -goRoom(Command)
        -printLocationInfo()
        -quit(Command) boolean
    }
    class Parser {
        -CommandWords commands
        -Scanner reader
        +Parser()
        +getCommand() Command
        +showCommands()
    }
    class CommandWords {
        -String[] validCommands
        +CommandWords()
        +isCommand(String) boolean
        +showAll()
    }
    class Command {
        -String commandWord
        -String secondWord
        +Command(String, String)
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }
    class Room {
        -String description
        -Map exits
        +Room(String)
        +setExit(String, Room)
        +getShortDescription() String
        +getLongDescription() String
        -getExitString() String
        +getExit(String) Room
    }

    Main --> Game : creates
    Game --> Parser : has
    Game --> Room : currentRoom
    Game --> Command : processes
    Parser --> CommandWords : has
    Parser ..> Command : creates
    Room --> Room : exits
```

#### 1.3.2 扩充后：最终 UML 类图

```mermaid
classDiagram
    class Main {
        +main(String[] args)
    }
    class Game {
        -Parser parser
        -Room currentRoom
        -Map actions
        -Stack roomHistory
        -Player player
        -Random random
        +Game()
        +Game(Random random)
        +play()
        -createRooms()
        -createActions()
        -printWelcome()
        -processCommand(Command) boolean
        -printHelp()
        -goRoom(Command)
        -goBack(Command)
        -look(Command)
        -takeItem(Command)
        -dropItem(Command)
        -showItems(Command)
        -eatCookie(Command)
        -printLocationInfo()
        -quit(Command) boolean
    }
    class Parser {
        -CommandWords commands
        -Scanner reader
        +Parser()
        +getCommand() Command
        +showCommands()
        +getCommandList() String
    }
    class CommandWords {
        -String[] validCommands
        +CommandWords()
        +isCommand(String) boolean
        +showAll()
        +getCommandList() String
    }
    class Command {
        -String commandWord
        -String secondWord
        +Command(String, String)
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }
    class Room {
        -String description
        -Map exits
        -ArrayList items
        +Room(String)
        +setExit(String, Room)
        +getShortDescription() String
        +getLongDescription() String
        +getExitString() String
        +getExit(String) Room
        +addItem(Item)
        +findItem(String) Item
        +removeItem(Item) boolean
        +getItemsString() String
        +getTotalWeight() double
    }
    class Item {
        -String name
        -String description
        -double weight
        -boolean magic
        +Item(String, String, double)
        +Item(String, String, double, boolean)
        +getName() String
        +getDescription() String
        +getWeight() double
        +isMagic() boolean
        +toString() String
    }
    class Player {
        -String name
        -Room currentRoom
        -ArrayList items
        -double maxWeight
        +Player(String, double)
        +getName() String
        +getCurrentRoom() Room
        +setCurrentRoom(Room)
        +getTotalWeight() double
        +getMaxWeight() double
        +setMaxWeight(double)
        +canCarry(Item) boolean
        +take(Item)
        +removeItem(String) Item
        +dropAll() ArrayList
        +eat(Item) double
        +getItemsString() String
    }
    class TeleportRoom {
        -ArrayList destinations
        -Random random
        +TeleportRoom(String)
        +addDestination(Room)
        +getRandomDestination() Room
        +getRandomDestination(Random) Room
        +getLongDescription() String
    }
    class ZuulTest {
        +main(String[] args)
    }

    Main --> Game : creates
    Game --> Parser : has
    Game --> Room : currentRoom
    Game --> Player : has
    Game --> Command : processes
    Game ..> Item : creates
    Parser --> CommandWords : has
    Parser ..> Command : creates
    Room *-- Item : holds
    Player *-- Item : carries
    Player --> Room : currentRoom
    TeleportRoom --|> Room : extends
    TeleportRoom --> Room : destination
    ZuulTest ..> Game : tests
    ZuulTest ..> Parser : tests
```

UML 与代码保持同步：最初的结构分析在提交 `docs: add structure analysis and UML` 中绘制了扩充前的 6 类图；完成全部扩充后，又在提交 `docs: complete five extensions UML and report` 中更新为最终的 10 类图；补充「房间总重量」与 `drop all` 后，在提交 `docs: sync report and test output with drop all and room weight` 中同步了 `Room.getTotalWeight()` 与 `Player.dropAll()` 两个方法。之后如果继续修改代码（新增类、字段、方法或关系），需要同步修改这里的 Mermaid 源码并再次提交，GitHub 会自动重新渲染，不必手动导出图片。

### 1.4 对象关系

```text
game1:Game
 ├── parser:Parser
 │    └── commands:CommandWords
 ├── player:Player
 │    ├── name = "Adventurer"
 │    ├── currentRoom → Room
 │    └── items → ArrayList<Item>
 ├── roomHistory:Stack<Room>
 ├── actions:Map<String, CommandAction>
 └── currentRoom:Room（初始为 outside）
      ├── exits:HashMap → theater / lab / pub / teleport
      └── items:ArrayList<Item>

teleport:TeleportRoom
 └── destinations → outside / theater / pub / office
```

### 1.5 房间地图

```text
outside --east--> theater
outside --south--> lab
outside --west--> pub
theater --west--> outside
pub --east--> outside
lab --north--> outside
lab --east--> office
lab --south--> teleport   （进入后随机传送）
office --west--> lab
teleport --north--> lab

传送目的地（随机选择）：outside / theater / pub / office
```

共 6 个房间：`outside`、`theater`、`pub`、`lab`、`office`、`teleport`。其中 `teleport` 是传送房间，玩家一进入就会被随机送到四个普通房间之一。

### 1.6 命令处理流程

```text
用户输入一行
  → Parser.getCommand() 拆成两个词
  → CommandWords.isCommand() 校验第一个词
  → Command 对象（未知命令时 commandWord 为 null）
  → Game.processCommand()
  → 从 Map 中取出对应 CommandAction 执行
  → help / go / look / back / take / drop / items / eat / quit
```

未知命令时 `Game` 输出 `I don't know what you mean...`；`go` 命令通过 `currentRoom.getExit(direction)` 查找出口，没有出口时输出 `There is no door!`。若移动目标为 `TeleportRoom`，则立即随机传送并输出提示，同时保持 `back` 历史指向进入传送房间前的位置。

## 2. 代码标注

本工程按照 Javadoc 规范对包、类、字段、构造方法和普通方法进行了注释。其中 `Game.java` 在原工程中已经提供了较完整的中文类注释和方法注释，本实训将其作为标注样例，参照它补齐了其余类的注释。

### 2.1 标注范围

| 文件 | 主要标注内容 |
| --- | --- |
| `Main.java` | 类职责说明；`main` 方法的 `@param args` |
| `Game.java` | 类职责、6 个字段、两个构造器（含 `@param random`）、`CommandAction.execute()` 及全部方法的 `@param` / `@return` |
| `Parser.java` | 类职责、`commands` 与 `reader` 字段、构造器、`getCommand()` 的 `@return`、`showCommands()`、`getCommandList()` |
| `CommandWords.java` | 类职责、`validCommands` 字段、`isCommand()` 的 `@param` 与 `@return`、`showAll()`、`getCommandList()` |
| `Command.java` | 类职责、两个字段、构造器的 `@param`、各 getter 的 `@return`、`isUnknown()` 与 `hasSecondWord()` |
| `Room.java` | 类职责、`description` / `exits` / `items` 字段、构造器 `@param`、`setExit()`、`getExit()`、`addItem()`、`findItem()`、`removeItem()`、`getTotalWeight()`、`getItemsString()` |
| `Item.java` | 类职责、4 个字段、两个构造器 `@param`、各 getter、`isMagic()`、`toString()` |
| `Player.java` | 类职责、4 个字段与魔法饼干常量、构造器、`canCarry()`、`take()`、`removeItem()`、`dropAll()`、`eat()` |
| `TeleportRoom.java` | 类职责与继承说明、2 个字段、构造器、目的地管理、两个 `getRandomDestination()`、重写的 `getLongDescription()` |
| `ZuulTest.java` | 类职责、计数器字段、`main` 的 `@throws`、各测试方法、辅助方法与 `FixedRandom` 内部类的完整 `@param` / `@return` |

### 2.2 标注规范

- 类注释使用 `/** ... */`，放在 `package` 声明之后、类声明之前。
- 方法注释包含功能描述，并对参数和返回值使用 `@param`、`@return` 标签。
- 字段使用 `/** ... */` 简述含义。
- 未知命令的语义在 `Command` 类中明确说明：`commandWord` 为 `null` 时表示未知命令。
- 中文注释统一以 UTF-8 编码保存，编译时通过 `javac -encoding UTF-8` 保证正确读取。

### 2.3 对应提交

- `docs: add javadoc to Room and Parser`
- `docs: add javadoc to Command CommandWords and Main`
- 新增类 `Item`、`Player`、`TeleportRoom`、`ZuulTest` 的注释随各自功能提交，`Game` 全部字段与方法在集成提交中补齐注释

## 3. 设计改进

在分析样例工程后，共发现三处可改进点，并已逐一实现和验证。

### 3.1 抽取 printLocationInfo()，消除重复代码

原 `Game.printWelcome()` 和 `Game.goRoom()` 都直接调用 `currentRoom.getLongDescription()` 输出位置信息，存在重复代码。现抽取 `printLocationInfo()` 方法统一负责输出，两个调用点都改为调用该方法。

同时把 `Room.getExitString()` 由 `private` 改为 `public`，让房间自己负责生成出口描述字符串。这符合“信息专家”原则：拥有数据的类负责处理该数据，`Game` 不必关心出口字符串的内部拼接方式。

### 3.2 命令列表自动生成，降低耦合

原 `Game.printHelp()` 通过 `parser.showCommands()` 直接输出命令列表，命令列表变化时需要在多处同步修改。现改为三层结构：

- `CommandWords.getCommandList()` 返回命令列表字符串
- `Parser.getCommandList()` 负责转发该字符串
- `Game.printHelp()` 只负责打印得到的字符串

这样 `Game` 不再依赖命令列表的具体存储结构。新增命令时只需在 `CommandWords.validCommands` 数组中加入新词，帮助信息会自动更新，降低了类之间的耦合。

### 3.3 用映射表取代 processCommand 的 if-else 链

原 `processCommand()` 使用一串 `if-else` 判断命令词。每新增一个命令都必须修改该方法，违反开闭原则，且方法会不断膨胀。

现引入函数式接口 `CommandAction`，并在 `createActions()` 中建立命令词到处理动作的映射：

```java
actions.put("help", command -> { printHelp(); return false; });
actions.put("go", command -> { goRoom(command); return false; });
actions.put("quit", this::quit);
```

`processCommand()` 只需根据命令词从 `Map` 中取出对应动作并执行。新增命令时，只需在 `CommandWords.validCommands` 注册命令词，并在 `createActions()` 中增加一条映射，无需修改 `processCommand()` 主体。

### 3.4 改进效果

- 位置信息输出逻辑集中到一处，消除重复代码
- 命令列表与 `Game` 解耦，帮助信息随命令注册自动更新
- 命令分派由条件分支改为表驱动，新增命令成本明显降低
- 三项改进均通过重新编译和运行验证，`help`、`go`、`quit` 功能正常

### 3.5 对应提交

- `refactor: extract printLocationInfo`
- `refactor: generate command list from CommandWords`
- `refactor: replace if-else command dispatch with map`


## 4. 功能扩充

README“功能扩充点”中列出的前 5 项已全部完成：房间物品与 `look`、基础 `back`、多级 `back`、传送房间、`Player` 完整功能（含 magic cookie）。每项功能都单独提交并推送，保证开发过程可追溯。

### 4.1 房间物品与 `look` 命令

**目标**：让房间可以存放物品，玩家可以用 `look` 查看当前房间的完整信息。

**实现**：

- 新增 `Item` 类，字段为 `name`、`description`、`weight`，提供 getter 与 `toString()`。
- `Room` 增加 `ArrayList<Item> items`，提供 `addItem()`、`findItem()`、`removeItem()`、`getItemsString()`；`findItem()` 忽略大小写。
- `Room.getLongDescription()` 改为同时输出描述、出口和物品。
- `CommandWords.validCommands` 加入 `look`，`Game.createActions()` 加入 `"look" -> look` 映射。
- `Game.createRooms()` 在 `outside` 放 map，在 `pub` 放 beer，在 `office` 放 desk；魔法饼干则在 5 个普通房间中随机选一个放置（见 4.5 节）。
- `Game.look()` 对带参数的情况提示 `Look what?`；`printLocationInfo()` 增加物品行输出。
- 后续补充 `Room.getTotalWeight()`，`getItemsString()` 在物品清单末尾追加房间物品总重量，并对显示值四舍五入到两位小数，避免浮点尾数。

**验证**：`help` 自动显示 `look`；`look` 显示 `Items here: a folded map (weight: 0.1)... Total weight: 0.1.`；`go west` 进入 pub 后能看到 `a glass of beer` 及对应总重量。

**对应提交**：`feat: add room items and look command`、`feat: show total weight of items in room`、`fix: round room total weight display`

### 4.2 `back` 命令与房间历史栈（README 扩充项 2、3）

**目标**：基础 `back` 返回上一个房间；重复使用可逐级回退到起点。

**实现**：

- `Game` 增加 `Stack<Room> roomHistory`，在构造器中初始化。
- `goRoom()` 只在移动成功时把当前房间压栈，移动失败不记录历史。
- 新增 `goBack()`：出栈并切换房间；带多余参数时提示 `Back where?`；栈空时提示 `You can't go back to nothing!`。
- `CommandWords.validCommands` 加入 `back`，`createActions()` 加入 `"back" -> goBack` 映射。
- 传送后不额外压栈，因此 `back` 直接回到进入传送房间前的位置，避免栈语义混乱。

**验证**：`go south` → `go east` → `back` 回到 lab → `back` 回到 outside → 再次 `back` 给出“无法回退”提示。

**对应提交**：`feat: add back command with room history`

### 4.3 `Player` 背包与 `take` / `drop` / `items`（README 扩充项 5）

**目标**：玩家保存姓名与当前房间，可携带物品但受最大负重限制，并能查看背包。

**实现**：

- 新增 `Player` 类，字段为 `name`、`currentRoom`、`items`、`maxWeight`；提供 `getCurrentRoom()`/`setCurrentRoom()`、`canCarry()`、`take()`、`removeItem()`、`dropAll()`、`getTotalWeight()`、`getItemsString()`、`setMaxWeight()`。玩家对象保存姓名与当前所在房间，符合 README 对 Player 类的要求。
- `Game` 创建玩家 `Adventurer`，最大负重 1.0，并在构造、移动和回退时同步更新 `player.currentRoom`。
- `takeItem()`：找不到物品提示 `There is no X here.`；超重提示 `It's too heavy to carry!`；成功时从房间移除并加入背包。
- `dropItem()`：未携带该物品提示 `You don't have a X.`；成功时从背包移除并放回房间；输入 `drop all`（忽略大小写）时调用 `Player.dropAll()` 清空背包并把全部物品放回当前房间，若背包为空则提示 `You are carrying nothing.`。
- `showItems()` 同时显示玩家背包和当前房间物品及各自总重量；`Room.getItemsString()` 也列出房间物品总重量。
- `CommandWords.validCommands` 加入 `take`、`drop`、`items`，`createActions()` 增加对应映射。

**验证**：`take map` 后地图从房间进入背包；`items` 显示背包 `Total weight: 0.1 / 1.0` 与房间 `Total weight: 0.0`；`take desk` 因 5.0 超重被拒绝；`drop map` 后地图回到房间；`take map` → `take cookie` → `drop ALL` 后背包清空，两件物品回到房间且房间总重量为 `0.3`。

**对应提交**：`feat: add player inventory with weight limit`、`feat: track current room in player and sync on movement`、`feat: support drop all command`

### 4.4 传送房间（README 扩充项 4）

**目标**：增加具有传输功能的房间，玩家一进入就被随机传送到另一个房间。

**实现**：

- 新增 `TeleportRoom` 类，继承 `Room`，复用出口与物品管理；增加 `destinations` 列表与 `Random random`。
- `addDestination(Room)` 注册目的地；`getRandomDestination()` 与 `getRandomDestination(Random)` 支持随机选取与测试注入。
- 重写 `getLongDescription()`，在房间描述末尾追加传送提示。
- `Game.createRooms()` 创建 `teleport` 房间，设置 `lab --south--> teleport` 和 `teleport --north--> lab`，并注册 `outside`、`theater`、`pub`、`office` 四个目的地。
- `Game.goRoom()` 在移动成功后判断 `currentRoom instanceof TeleportRoom`，若成立则输出 `A mysterious force teleports you away!` 并切换到随机目的地，同时同步玩家房间。
- 使用 `Game(Random)` 构造器注入随机数生成器，使传送结果可预测、可测试。

**验证**：`go south`（到 lab）→ `go south`（进入传送房间）→ 输出传送提示并到达四个目的地之一；随后 `back` 回到 lab。

**对应提交**：`feat: add teleport room with random destination`、`feat: integrate teleport room and eat command into game`

### 4.5 魔法饼干与 `eat` 命令（README 扩充项 5 子项）

**目标**：在某个房间随机放置 magic cookie，吃掉后提升玩家负重能力。

**实现**：

- `Item` 增加 `boolean magic` 字段和四参数构造器；`isMagic()` 判断是否为魔法物品；`toString()` 对魔法物品追加 `[magic]` 标记。
- `Game.createRooms()` 用随机数从 5 个普通房间中选一个放置 `new Item("cookie", "a magic cookie", 0.2, true)`。
- `Player` 增加常量 `MAGIC_COOKIE_BONUS = 0.5` 和 `eat(Item)` 方法：只有魔法物品才增加最大负重，普通物品返回 0。
- `Game.eatCookie()`：`eat` 无参数提示 `Eat what?`；背包中没有该物品提示 `You don't have a X.`；吃普通物品提示 `That is not a magic cookie.` 并放回背包；吃魔法饼干输出新的最大负重。
- `CommandWords` 注册 `eat`，`createActions()` 加入 `"eat" -> eatCookie` 映射。

**验证**：`take cookie` → `eat cookie` → 最大负重从 1.0 增加到 1.5；之后可携带原先超重的物品。

**对应提交**：`feat: add magic cookie flag and player eat ability`、`feat: register eat command in CommandWords`

### 4.6 扩充后的命令列表

| 命令 | 作用 |
| --- | --- |
| `go <direction>` | 向指定方向移动 |
| `quit` | 退出游戏 |
| `help` | 显示帮助信息 |
| `look` | 查看当前房间描述、出口和物品 |
| `back` | 返回上一个房间，可连续回退 |
| `take <item>` | 拾取房间内物品 |
| `drop <item>` / `drop all` | 丢弃指定物品，或用 `all` 清空背包并全部放回当前房间 |
| `items` | 查看背包和当前房间物品及各自总重量 |
| `eat <item>` | 吃掉背包中的魔法饼干以提升负重上限 |

## 5. 单元测试

### 5.1 测试方案

本工程没有引入 Maven/Gradle，因此采用**纯 Java 轻量测试类**，不依赖第三方库，便于直接编译运行。

测试类：`src/cn/edu/whut/sept/zuul/ZuulTest.java`

- 用 `ByteArrayInputStream` 替换 `System.in`，可注入不同输入行来测试 `Parser`。
- 用 Java 反射读取 `Game` 的私有字段 `currentRoom`、`player`、`roomHistory`，并调用私有方法 `processCommand()`。
- 用 `FixedRandom` 固定随机结果，使传送目的地和魔法饼干位置可预测。
- 每个用例打印 `[PASS]` 或 `[FAIL]`；若有失败，程序以非零状态退出。
- 新增 `testDropAll()` 验证 `drop all` 与房间总重量；共执行 **109 项断言**，覆盖正向与反向场景。

编译与运行命令：

```bash
javac -encoding UTF-8 -d out src/cn/edu/whut/sept/zuul/*.java
java -cp out cn.edu.whut.sept.zuul.ZuulTest
```

### 5.2 测试矩阵

| 测试模块 | 用例数 | 代表性用例 |
| --- | ---: | --- |
| `CommandWords` | 15 | 9 个合法命令；拒绝 `walk`、空值、大写 `GO`；命令列表含 `items`、`eat` |
| `Command` | 8 | 正常命令字段；未知命令 `isUnknown()`；有无第二词判断 |
| `Parser` | 8 | `go east` 正常拆分；非法命令返回未知命令；空行与单词命令处理 |
| `Room` 出口 | 5 | 有效出口返回相邻房间；无效出口返回 `null`；出口字符串含方向 |
| `Room` 物品 | 12 | 添加/查找/忽略大小写查找/移除；重复移除失败；空房间与有物品时的总重量及输出 |
| `Item` | 7 | 名称、描述、重量、`toString()`；普通物品非魔法；魔法标记显示 |
| `Player` | 19 | 当前房间存取；负重上限；`eat()` 增加 0.5；普通物品无加成；移除失败 |
| `TeleportRoom` | 4 | 空目的地返回 `null`；固定随机选中第一个；描述含 teleport；继承出口字符串 |
| `Game` 分派与回退 | 14 | 未知命令、带参数 `quit`；`go east` 改房间；玩家房间同步；连续 `back`；栈空边界 |
| `Game` 传送与饼干 | 8 | 随机放置的魔法饼干可拾取；`eat` 提升到 1.5；进入传送房间后离开；`back` 回到 lab |
| `Game` drop all | 9 | `take` 两件物品后 `drop ALL` 清空背包并全部回到房间；房间总重量同步；空背包再次执行不影响房间 |
| **合计** | **109** | — |

### 5.3 运行结果

完整输出已保存在仓库根目录 `test-output.txt`。末尾结果：

```text
==== Result: 109 passed, 0 failed ====
```

其中 `I don't know what you mean...`、`Quit what?`、`You can't go back to nothing!`、`A mysterious force teleports you away!` 都是预期输出，并非错误。

**对应提交**：`test: add unit tests for parser room player and game`、`test: cover teleport room and magic cookie`、`test: cover room total weight and drop all`、`fix: round room total weight display`

## 6. 分支管理与开发过程

### 6.1 分支策略

采用简化的分支管理策略（简化 Git Flow），只使用两条长期分支：

| 分支 | 角色 | 说明 |
| --- | --- | --- |
| `master` | 主分支 / 稳定分支 | 保留模板原始内容，作为最终交付基线；只接受来自 `develop` 的合并，不直接在其上开发 |
| `develop` | 开发分支 | 所有分析、标注、重构、功能扩充和单元测试都在此分支完成，每个阶段小步提交并推送到远程 |

工作流程：

```text
fork 模板仓库
  → clone 到本地
  → 从 master 创建 develop 分支
  → 在 develop 上按阶段逐步开发，每次提交都推送到 origin/develop
  → 开发完成后通过 Pull Request 将 develop 合并回 master
  → master 作为最终提交版本
```

这样既保证了主分支始终可用，又完整保留了开发过程中的每一次修改记录。

### 6.2 提交与推送过程

所有开发均在 `develop` 分支上进行，每个阶段完成后立即 `git add` → `git commit` → `git push`，提交信息采用 `类型: 说明` 的规范格式（`docs` / `refactor` / `feat` / `test` / `fix`）。共 28 次开发提交，时间从 12 月 1 日持续到 12 月 28 日（另有 2 次 PR 合并提交，见 6.3 节）：

| 日期（北京时间） | 提交说明 | 对应任务 |
| --- | --- | --- |
| 12-01 21:51 | `docs: add structure analysis and UML` | 结构分析、UML 类图 |
| 12-01 21:59 | `docs: add javadoc to Room and Parser` | Javadoc 标注（第一批） |
| 12-02 13:59 | `docs: add javadoc to Command CommandWords and Main` | Javadoc 标注（第二批） |
| 12-02 14:04 | `docs: record javadoc work in report` | 报告记录标注情况 |
| 12-02 14:19 | `refactor: extract printLocationInfo` | 设计改进 1：抽取方法 |
| 12-02 14:46 | `refactor: generate command list from CommandWords` | 设计改进 2：命令列表自动生成 |
| 12-02 14:52 | `refactor: replace if-else command dispatch with map` | 设计改进 3：命令分派重构 |
| 12-02 14:57 | `docs: record design improvements in report` | 报告记录设计改进 |
| 12-03 10:25 | `feat: add room items and look command` | 功能扩充 1：物品与 look |
| 12-03 10:32 | `feat: add back command with room history` | 功能扩充 2：back 历史栈 |
| 12-03 10:48 | `feat: add player inventory with weight limit` | 功能扩充 3：Player 与负重 |
| 12-03 12:57 | `test: add unit tests for parser room player and game` | 单元测试 |
| 12-03 13:24 | `docs: finalize report with features and test results` | 报告补齐功能与测试章节 |
| 12-03 13:42 | `feat: track current room in player and sync on movement` | 完善 Player 当前房间字段 |
| 12-03 15:30 | `add branch strategy and README task mapping` | 补充分支管理与 README 任务对照 |
| 12-03 15:35 | `feat: add teleport room with random destination` | 扩充项 4：传送房间类 |
| 12-03 15:36 | `feat: add magic cookie flag and player eat ability` | 扩充项 5：魔法饼干标记与玩家吃饼干 |
| 12-03 15:37 | `feat: register eat command in CommandWords` | 扩充项 5：注册 eat 命令 |
| 12-03 15:37 | `feat: integrate teleport room and eat command into game` | 扩充项 4、5：Game 集成传送与吃饼干 |
| 12-03 15:38 | `test: cover teleport room and magic cookie` | 测试：传送与饼干共 20 项断言 |
| 12-03 15:44 | `docs: complete five extensions UML and report` | 更新扩充后 UML 类图，补齐五项扩充与测试报告 |
| 12-03 16:00 | `docs: add original UML and sync final class diagram` | 补充扩充前 UML，补全最终类图遗漏方法 |
| 12-03 21:07 | `docs: correct commit count in report` | 修正报告中的提交数 |
| 12-28 23:19 | `feat: show total weight of items in room` | 补充房间物品总重量 |
| 12-28 23:19 | `feat: support drop all command` | 补充 `drop all` 与 `Player.dropAll()` |
| 12-28 23:21 | `test: cover room total weight and drop all` | 新增 13 项断言，96 → 109 |
| 12-28 23:21 | `fix: round room total weight display` | 总重量显示四舍五入 |
| 12-28 23:31 | `docs: sync report and test output with drop all and room weight` | 同步报告与测试输出 |

每次提交都同步推送到远程仓库 `origin/develop`，在 GitHub 的 `develop` 分支提交历史中可逐条查看。

### 6.3 归并执行

开发完成后，已通过 GitHub 的 **Pull Request #1** 将 `develop` 分支合并回 `master` 分支：

- **base**：`master`
- **compare**：`develop`
- PR 中列出 develop 分支的全部提交，经确认后执行 **Merge pull request**（采用 Create a merge commit 方式）
- 合并提交为 `945a462 Merge pull request #1 from litianyang12/develop`

合并后在 `master` 分支上保留了合并提交，形成清晰的归并痕迹：

```text
master  ----●------------------------● Merge PR #1 (945a462)
            \                       /
             develop ●─●─●─…─●─●───●
```

此后又在 `develop` 上继续补充了 `drop all`、房间物品总重量及相应测试和文档共 5 次提交，并通过 **Pull Request #2** 再次合并回 `master`，合并提交为 `b333076 Merge pull request #2 from litianyang12/develop`。这样通过分支创建、分阶段开发以及两次 Pull Request 归并，完整保留了版本管理过程。

## 7. README 任务对照

| README 要求 | 完成情况 | 对应位置 |
| --- | --- | --- |
| fork 样例工程并 clone 到本地 | 已完成 | 个人仓库 `litianyang12/world-of-zuul-1-template` |
| 本地运行样例工程、理解代码逻辑 | 已完成 | 用 `javac`/`java` 编译运行，测试 `help`、`go`、`quit` |
| 描述代码结构及部件组成 | 已完成 | 第 1.1、1.2、1.4 节 |
| 以 UML 图描述组成及结构（类及类之间关系） | 已完成 | 第 1.3.1 / 1.3.2 节 mermaid 类图（扩充前 / 扩充后） |
| 基于 Javadoc 规范标注包、类、方法、参数等 | 已完成 | 第 2 节，全部源码已标注 |
| 注释后提交并同步推送到远程仓库 | 已完成 | 提交 2、3、4，推送至 `origin/develop` |
| 参考 super-linter 了解代码规范 | 已完成 | 模板自带 `.github/workflows/linter.yml` |
| 分析设计缺陷和改进点并修正扩充 | 已完成 | 第 3 节，三项设计改进 |
| 改进 `processCommand()` 的 if-else 分派 | 已完成 | 第 3.3 节，Map 驱动分派 |
| 完成 3 项左右功能扩充 | 已完成，实际完成 README 列出的前 5 项并补齐细节 | 第 4 节，物品/look、back、多级 back、传送房间、Player 全套（含 magic cookie、`drop all`、房间总重量） |
| 编写单元测试用例并执行 | 已完成 | 第 5 节，109 项断言全部通过 |
| 根目录创建 `REPORT.md` | 已完成 | 本文件 |

README 中列出的三项输出成果——UML 图、完成标注与扩充并提交的源码、根目录 `REPORT.md`——均已交付；此处的分支管理与归并记录见第 6 节。

## 8. 总结

本次实训从样例工程出发，完成了结构分析、代码标注、设计改进、功能扩充和单元测试的完整流程。

1. **结构分析**：梳理了 6 个初始类的职责与关系，分别绘制了扩充前原始样例工程与扩充后最终结构的 mermaid UML 类图，并在功能变化后同步更新，说明了房间地图与命令处理流程。
2. **代码规范**：按 Javadoc 规范补齐全部核心类的类注释、字段注释、方法注释及 `@param`/`@return` 标签。
3. **设计改进**：抽取 `printLocationInfo()` 消除重复代码；将出口字符串生成交给 `Room`；命令列表由 `CommandWords` 自动生成；用 `Map` 驱动的命令分派替代 `if-else` 链，降低耦合、提高可扩展性。
4. **功能扩充**：完成 README 列出的前 5 项——房间物品与 `look`、`back` 与多级回退、传送房间、`Player` 背包与负重限制、`take`/`drop`/`items`/`eat` 命令及魔法饼干；并进一步补齐 `drop all` 一键清空背包与房间物品总重量显示，每项都单独提交并推送。
5. **单元测试**：编写 109 项断言，覆盖核心类、传送随机结果、背包清空与负向边界场景，全部通过，测试输出随仓库提交。

通过本次实训，我加深了对面向对象职责划分、开闭原则、信息专家原则以及版本管理过程痕迹的理解。远程仓库的 `develop` 分支保留了逐步提交记录，体现了完整的开发过程。
