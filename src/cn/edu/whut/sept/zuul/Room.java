package cn.edu.whut.sept.zuul;

import java.util.Set;
import java.util.HashMap;

/**
 * 表示游戏中的一个房间（地点）。
 * 每个房间有描述信息，并通过出口(exits)与其他房间相连。
 * 出口用方向字符串(如 north、east)映射到相邻的 Room 对象；
 * 若某方向没有出口，getExit 方法返回 null。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Room
{
    /** 房间的文字描述。 */
    private String description;

    /** 方向到相邻房间的映射。 */
    private HashMap<String, Room> exits;

    /**
     * 创建一个房间。
     *
     * @param description 该房间的描述文字
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
    }

    /**
     * 设置某个方向的出口。
     *
     * @param direction 出口方向，例如 north、east
     * @param neighbor  该方向连接到的相邻房间
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 返回房间的简短描述。
     *
     * @return 房间描述文字
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 返回房间的完整描述，包括描述文字和所有出口。
     *
     * @return 完整描述字符串
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 返回描述所有出口的字符串。
     *
     * @return 例如 "Exits: east south west"
     */
    private String getExitString()
    {
        String returnString = "Exits:";
        Set<String> keys = exits.keySet();
        for(String exit : keys) {
            returnString += " " + exit;
        }
        return returnString;
    }

    /**
     * 返回指定方向上的相邻房间。
     *
     * @param direction 出口方向
     * @return 相邻房间；如果该方向没有出口，返回 null
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }
}
