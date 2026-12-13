package cn.edu.whut.sept.zuul;

/**
 * 封装用户输入的一条命令。
 * 一条命令由命令词(commandWord)和第二个词(secondWord)组成，
 * 例如 "go east" 中，commandWord 为 "go"，secondWord 为 "east"。
 * 如果用户输入了未知命令，commandWord 为 null。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Command
{
    /** 命令词，例如 go、quit、help；未知命令时为 null。 */
    private String commandWord;

    /** 命令的第二个词，例如方向 east；没有第二个词时为 null。 */
    private String secondWord;

    /**
     * 创建命令对象。
     *
     * @param firstWord  第一个词（命令词），未知命令时传 null
     * @param secondWord 第二个词，没有则传 null
     */
    public Command(String firstWord, String secondWord)
    {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 返回命令词。
     *
     * @return 命令词；未知命令返回 null
     */
    public String getCommandWord()
    {
        return commandWord;
    }

    /**
     * 返回命令的第二个词。
     *
     * @return 第二个词；不存在时返回 null
     */
    public String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 判断是否为未知命令。
     *
     * @return 如果 commandWord 为 null，返回 true
     */
    public boolean isUnknown()
    {
        return (commandWord == null);
    }

    /**
     * 判断命令是否带有第二个词。
     *
     * @return 如果 secondWord 不为 null，返回 true
     */
    public boolean hasSecondWord()
    {
        return (secondWord != null);
    }
}
