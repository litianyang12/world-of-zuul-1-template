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

（待补充：Javadoc 标注情况）

## 3. 设计改进

（待补充：命令分派重构、位置信息抽取等）

## 4. 功能扩充

（待补充：3 项功能扩充说明）

## 5. 单元测试

（待补充：测试设计与运行结果）

## 6. 总结

（待补充）
