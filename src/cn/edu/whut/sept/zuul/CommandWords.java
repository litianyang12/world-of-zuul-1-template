package cn.edu.whut.sept.zuul;

/**
 * 保存游戏中所有合法命令词。
 * 用于识别用户输入是否为有效命令，并在帮助信息中输出命令列表。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class CommandWords
{
    /** 合法命令数组。新增命令时只需在这里加入命令词。 */
    private static final String[] validCommands = {
            "go", "quit", "help", "look"
    };

    /**
     * 创建 CommandWords 对象。
     */
    public CommandWords()
    {
        // nothing to do at the moment...
    }

    /**
     * 判断一个字符串是否为合法命令。
     *
     * @param aString 待检查的字符串
     * @return 如果是合法命令返回 true，否则返回 false
     */
    public boolean isCommand(String aString)
    {
        for(int i = 0; i < validCommands.length; i++) {
            if(validCommands[i].equals(aString))
                return true;
        }
        return false;
    }

    /**
     * 在终端输出所有合法命令。
     */
    public void showAll()
    {
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }

    /**
     * 返回所有合法命令组成的字符串，供帮助信息使用。
     *
     * @return 命令列表字符串，例如 "go  quit  help  look  "
     */
    public String getCommandList()
    {
        String commandList = "";
        for(int i = 0; i < validCommands.length; i++) {
            commandList += validCommands[i] + "  ";
        }
        return commandList;
    }
}
