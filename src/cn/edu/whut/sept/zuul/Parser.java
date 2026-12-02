package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 解析器：读取用户输入的一行，并把它转换成 Command 对象。
 * 每次调用 getCommand 都会从标准输入读取一行，拆成最多两个词，
 * 再用 CommandWords 检查第一个词是否为合法命令。
 * 合法时返回对应的 Command；不合法时返回未知命令对象。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Parser
{
    /** 保存所有合法命令的对象。 */
    private CommandWords commands;

    /** 从标准输入读取用户输入。 */
    private Scanner reader;

    /**
     * 创建解析器，初始化命令集合和输入扫描器。
     */
    public Parser()
    {
        commands = new CommandWords();
        reader = new Scanner(System.in);
    }

    /**
     * 读取并解析用户输入的一行。
     *
     * @return 解析得到的 Command 对象；未知命令的 commandWord 为 null
     */
    public Command getCommand()
    {
        String inputLine;
        String word1 = null;
        String word2 = null;

        System.out.print("> ");

        inputLine = reader.nextLine();

        Scanner tokenizer = new Scanner(inputLine);
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        if(commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        else {
            return new Command(null, word2);
        }
    }

    /**
     * 在终端输出所有可用命令。
     */
    public void showCommands()
    {
        commands.showAll();
    }

    /**
     * 返回所有可用命令的列表字符串。
     *
     * @return 命令列表字符串
     */
    public String getCommandList()
    {
        return commands.getCommandList();
    }
}
