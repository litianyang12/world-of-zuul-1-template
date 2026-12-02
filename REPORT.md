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

（待补充：3 项功能扩充说明）

## 5. 单元测试

（待补充：测试设计与运行结果）

## 6. 总结

（待补充）
