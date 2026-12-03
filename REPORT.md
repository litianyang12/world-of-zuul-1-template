# 软件工程实训任务一报告

## 1. 样例工程结构分析

### 1.1 包结构

所有类都位于 `cn.edu.whut.sept.zuul` 包下，源码目录为：

`src/cn/edu/whut/sept/zuul/`

共 6 个类：`Main`、`Game`、`Parser`、`CommandWords`、`Command`、`Room`。

### 1.2 类职责

- **Main**：程序入口。`main` 方法创建 `Game` 实例并调用 `play()` 启动游戏。
- **Game**：主控类。持有 `Parser parser` 和 `Room currentRoom`；负责创建房间、构建迷宫、运行主循环、分派命令。
- **Parser**：解析器。用 `Scanner` 读取用户输入的一行，拆成第一个词和第二个词，通过 `CommandWords` 校验后生成 `Command` 对象。
- **CommandWords**：保存合法命令集合 `go`、`quit`、`help`；提供 `isCommand()` 校验和 `showAll()` 输出命令列表。
- **Command**：封装一条命令，字段为 `commandWord` 和 `secondWord`；未知命令的 `commandWord` 为 `null`。
- **Room**：表示一个房间。保存房间描述和出口映射 `HashMap<String, Room> exits`；`getExit(direction)` 返回相邻房间或 `null`。

### 1.3 UML 类图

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
        -quit(Command)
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
        +Command(String firstWord, String secondWord)
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }
    class Room {
        -String description
        -Map exits
        +Room(String description)
        +setExit(String, Room)
        +getShortDescription() String
        +getLongDescription() String
        +getExit(String) Room
    }

    Main --> Game : creates
    Game --> Parser : has
    Game --> Room : currentRoom
    Parser --> CommandWords : has
    Parser ..> Command : creates
    Game ..> Command : processes
```

### 1.4 对象关系

```text
game1:Game
 ├── parser:Parser
 │    └── commands:CommandWords
 └── currentRoom:Room（初始为 outside）
      └── exits:HashMap，指向 theater / lab / pub 等房间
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
office --west--> lab
```

共 5 个房间：`outside`、`theater`、`pub`、`lab`、`office`。

### 1.6 命令处理流程

```text
用户输入一行
  → Parser.getCommand() 拆成两个词
  → CommandWords.isCommand() 校验第一个词
  → Command 对象（未知命令时 commandWord 为 null）
  → Game.processCommand()
  → help / go / quit
```

未知命令时 `Game` 输出 `I don't know what you mean...`；`go` 命令通过 `currentRoom.getExit(direction)` 查找出口，没有出口时输出 `There is no door!`。

## 2. 代码标注

本工程按照 Javadoc 规范对包、类、字段、构造方法和普通方法进行了注释。其中 `Game.java` 在原工程中已经提供了较完整的中文类注释和方法注释，本实训将其作为标注样例，参照它补齐了其余类的注释。

### 2.1 标注范围

| 文件 | 主要标注内容 |
| --- | --- |
| `Main.java` | 类职责说明；`main` 方法的 `@param args` |
| `Game.java` | 原工程已提供：类职责、构造器、房间初始化、主循环、命令处理等方法的注释 |
| `Parser.java` | 类职责、`commands` 与 `reader` 字段、构造器、`getCommand()` 的 `@return`、`showCommands()` |
| `CommandWords.java` | 类职责、`validCommands` 字段、`isCommand()` 的 `@param` 与 `@return`、`showAll()` |
| `Command.java` | 类职责、两个字段、构造器的 `@param`、各 getter 的 `@return`、`isUnknown()` 与 `hasSecondWord()` |
| `Room.java` | 类职责、`description` 与 `exits` 字段、构造器 `@param`、`setExit()` 的双参数说明、`getExit()` 的 `@return` |

### 2.2 标注规范

- 类注释使用 `/** ... */`，放在 `package` 声明之后、类声明之前。
- 方法注释包含功能描述，并对参数和返回值使用 `@param`、`@return` 标签。
- 字段使用 `/** ... */` 简述含义。
- 未知命令的语义在 `Command` 类中明确说明：`commandWord` 为 `null` 时表示未知命令。
- 中文注释统一以 UTF-8 编码保存，编译时通过 `javac -encoding UTF-8` 保证正确读取。

### 2.3 对应提交

- `docs: add javadoc to Room and Parser`
- `docs: add javadoc to Command CommandWords and Main`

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

在样例工程基础上，共完成三项功能扩充，分别对应参考资料中的 Ex 7.22、Ex 7.26、Ex 7.34。每项功能都单独提交，保证开发过程可追溯。

### 4.1 房间物品与 `look` 命令

**目标**：让房间可以存放物品，玩家可以用 `look` 查看当前房间的完整信息。

**实现**：

- 新增 `Item` 类，字段为 `name`、`description`、`weight`，提供 getter 与 `toString()`。
- `Room` 增加 `ArrayList<Item> items`，提供 `addItem()`、`findItem()`、`removeItem()`、`getItemsString()`；`findItem()` 忽略大小写。
- `Room.getLongDescription()` 改为同时输出描述、出口和物品。
- `CommandWords.validCommands` 加入 `look`，`Game.createActions()` 加入 `"look" -> look` 映射。
- `Game.createRooms()` 在 `outside` 放 map，在 `pub` 放 beer，在 `lab` 放 cookie，在 `office` 放 desk。
- `Game.look()` 对带参数的情况提示 `Look what?`；`printLocationInfo()` 增加物品行输出。

**验证**：`help` 自动显示 `look`；`look` 显示 `Items here: a folded map (weight: 0.1)`；`go west` 进入 pub 后能看到 `a glass of beer`。

**对应提交**：`feat: add room items and look command`

### 4.2 `back` 命令与房间历史栈

**目标**：支持返回上一个房间，并可连续回退到起点。

**实现**：

- `Game` 增加 `Stack<Room> roomHistory`，在构造器中初始化。
- `goRoom()` 只在移动成功时把当前房间压栈，移动失败不记录历史。
- 新增 `goBack()`：出栈并切换房间；带多余参数时提示 `Back where?`；栈空时提示 `You can't go back to nothing!`。
- `CommandWords.validCommands` 加入 `back`，`createActions()` 加入 `"back" -> goBack` 映射。

**验证**：`go south` → `go east` → `back` 回到 lab → `back` 回到 outside → 再次 `back` 给出“无法回退”提示。

**对应提交**：`feat: add back command with room history`

### 4.3 `Player` 背包与 `take` / `drop` / `items`

**目标**：玩家可携带物品，受最大负重限制，并能查看背包。

**实现**：

- 新增 `Player` 类，字段为 `name`、`currentRoom`、`items`、`maxWeight`；提供 `getCurrentRoom()`/`setCurrentRoom()`、`canCarry()`、`take()`、`removeItem()`、`getTotalWeight()`、`getItemsString()`、`setMaxWeight()`。玩家对象保存姓名与当前所在房间，符合 README 对 Player 类的要求。
- `Game` 创建玩家 `Adventurer`，最大负重 1.0，并在构造、移动和回退时同步更新 `player.currentRoom`。
- `takeItem()`：找不到物品提示 `There is no X here.`；超重提示 `It's too heavy to carry!`；成功时从房间移除并加入背包。
- `dropItem()`：未携带该物品提示 `You don't have a X.`；成功时从背包移除并放回房间。
- `showItems()` 同时显示玩家背包和当前房间物品。
- `CommandWords.validCommands` 加入 `take`、`drop`、`items`，`createActions()` 增加对应映射。

**验证**：`take map` 后地图从房间进入背包；`items` 显示 `Total weight: 0.1 / 1.0`；`take desk` 因 5.0 超重被拒绝；`drop map` 后地图回到房间。

**对应提交**：`feat: add player inventory with weight limit`

### 4.4 扩充后的命令列表

| 命令 | 作用 |
| --- | --- |
| `go <direction>` | 向指定方向移动 |
| `quit` | 退出游戏 |
| `help` | 显示帮助信息 |
| `look` | 查看当前房间描述、出口和物品 |
| `back` | 返回上一个房间，可连续回退 |
| `take <item>` | 拾取房间内物品 |
| `drop <item>` | 丢弃随身物品到当前房间 |
| `items` | 查看背包和当前房间物品 |

## 5. 单元测试

### 5.1 测试方案

本工程没有引入 Maven/Gradle，因此采用**纯 Java 轻量测试类**，不依赖第三方库，便于直接编译运行。

测试类：`src/cn/edu/whut/sept/zuul/ZuulTest.java`

- 用 `ByteArrayInputStream` 替换 `System.in`，可注入不同输入行来测试 `Parser`。
- 用 Java 反射读取 `Game` 的私有字段 `currentRoom`、`roomHistory`，并调用私有方法 `processCommand()`、`goBack()`。
- 每个用例打印 `[PASS]` 或 `[FAIL]`；若有失败，程序以非零状态退出。
- 共执行 **76 项断言**，覆盖正向与反向场景。

编译与运行命令：

```bash
javac -encoding UTF-8 -d out src/cn/edu/whut/sept/zuul/*.java
java -cp out cn.edu.whut.sept.zuul.ZuulTest
```

### 5.2 测试矩阵

| 测试模块 | 用例数 | 代表性用例 |
| --- | ---: | --- |
| `CommandWords` | 13 | 8 个合法命令；拒绝 `walk`、空值、大写 `GO`；命令列表包含新增命令 |
| `Command` | 8 | 正常命令字段；未知命令 `isUnknown()`；有无第二词判断 |
| `Parser` | 8 | `go east` 正常拆分；非法命令返回未知命令；空行与单词命令处理 |
| `Room` 出口 | 5 | 有效出口返回相邻房间；无效出口返回 `null`；出口字符串含方向 |
| `Room` 物品 | 8 | 添加/查找/忽略大小写查找/移除；重复移除失败；空房间提示 |
| `Item` | 4 | 名称、描述、重量、`toString()` |
| `Player` | 16 | 当前房间存取与清空；负重上限；轻物品可携带、重物品拒绝；总重量；移除失败；下调上限后再判断 |
| `Game` 分派与回退 | 13 | 未知命令、带参数 `quit`；`go east` 改房间；玩家房间随移动/回退同步；连续 `back`；栈空边界；`quit` 返回 true |
| **合计** | **76** | — |

### 5.3 运行结果

完整输出已保存在仓库根目录 `test-output.txt`。末尾结果：

```text
==== Result: 76 passed, 0 failed ====
```

其中 `I don't know what you mean...`、`Quit what?`、`You can't go back to nothing!` 都是反向测试的预期提示。

**对应提交**：`test: add unit tests for parser room player and game`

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

所有开发均在 `develop` 分支上进行，每个阶段完成后立即 `git add` → `git commit` → `git push`，提交信息采用 `类型: 说明` 的规范格式（`docs` / `refactor` / `feat` / `test`）。共 15 次提交，时间从 12 月 1 日持续到 12 月 3 日：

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
| 12-03 15:2x | `docs: add branch strategy and README task mapping` | 补充分支管理与 README 任务对照 |

每次提交都同步推送到远程仓库 `origin/develop`，在 GitHub 的 `develop` 分支提交历史中可逐条查看。

### 6.3 归并执行

开发完成后，通过 GitHub 的 **Pull Request** 将 `develop` 分支合并回 `master` 分支：

- **base**：`master`
- **compare**：`develop`
- PR 中列出 develop 分支的全部提交，经确认后执行 **Merge pull request**（采用 Create a merge commit 方式）

合并后在 `master` 分支上保留一条合并提交，形成清晰的归并痕迹：

```text
master  ----●------------------------● Merge PR
            \                       /
             develop ●─●─●─…─●─●───●
```

这样通过分支的创建、分别开发和最终归并，完整体现了版本管理过程。

## 7. README 任务对照

| README 要求 | 完成情况 | 对应位置 |
| --- | --- | --- |
| fork 样例工程并 clone 到本地 | 已完成 | 个人仓库 `litianyang12/world-of-zuul-1-template` |
| 本地运行样例工程、理解代码逻辑 | 已完成 | 用 `javac`/`java` 编译运行，测试 `help`、`go`、`quit` |
| 描述代码结构及部件组成 | 已完成 | 第 1.1、1.2、1.4 节 |
| 以 UML 图描述组成及结构（类及类之间关系） | 已完成 | 第 1.3 节 mermaid 类图 |
| 基于 Javadoc 规范标注包、类、方法、参数等 | 已完成 | 第 2 节，全部源码已标注 |
| 注释后提交并同步推送到远程仓库 | 已完成 | 提交 2、3、4，推送至 `origin/develop` |
| 参考 super-linter 了解代码规范 | 已完成 | 模板自带 `.github/workflows/linter.yml` |
| 分析设计缺陷和改进点并修正扩充 | 已完成 | 第 3 节，三项设计改进 |
| 改进 `processCommand()` 的 if-else 分派 | 已完成 | 第 3.3 节，Map 驱动分派 |
| 完成 3 项左右功能扩充 | 已完成 | 第 4 节，物品/look、back、Player 背包 |
| 编写单元测试用例并执行 | 已完成 | 第 5 节，76 项断言全部通过 |
| 根目录创建 `REPORT.md` | 已完成 | 本文件 |

README 中列出的三项输出成果——UML 图、完成标注与扩充并提交的源码、根目录 `REPORT.md`——均已交付；此处的分支管理与归并记录见第 6 节。

## 8. 总结

本次实训从样例工程出发，完成了结构分析、代码标注、设计改进、功能扩充和单元测试的完整流程。

1. **结构分析**：梳理了 6 个初始类的职责与关系，绘制了 mermaid UML 类图，说明了房间地图与命令处理流程。
2. **代码规范**：按 Javadoc 规范补齐全部核心类的类注释、字段注释、方法注释及 `@param`/`@return` 标签。
3. **设计改进**：抽取 `printLocationInfo()` 消除重复代码；将出口字符串生成交给 `Room`；命令列表由 `CommandWords` 自动生成；用 `Map` 驱动的命令分派替代 `if-else` 链，降低耦合、提高可扩展性。
4. **功能扩充**：实现房间物品与 `look`、`back` 历史栈、`Player` 背包与负重限制三项功能，并为每个功能单独提交。
5. **单元测试**：编写 76 项断言，覆盖核心类与反向边界场景，全部通过，测试输出随仓库提交。

通过本次实训，我加深了对面向对象职责划分、开闭原则、信息专家原则以及版本管理过程痕迹的理解。远程仓库的 `develop` 分支保留了逐步提交记录，体现了完整的开发过程。
