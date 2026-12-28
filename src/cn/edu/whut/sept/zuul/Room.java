package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.Set;
import java.util.HashMap;

/**
 * 表示游戏中的一个房间（地点）。
 * 每个房间有描述信息、出口以及可存放的物品。
 * 出口用方向字符串映射到相邻房间；物品用 ArrayList 保存。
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

    /** 房间内存放的物品列表。 */
    private ArrayList<Item> items;

    /**
     * 创建一个房间。
     *
     * @param description 该房间的描述文字
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
        items = new ArrayList<>();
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
     * 返回房间的完整描述，包括描述、出口和物品。
     *
     * @return 完整描述字符串
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n"
                + getExitString() + "\n"
                + getItemsString();
    }

    /**
     * 返回描述所有出口的字符串。
     *
     * @return 例如 "Exits: east south west"
     */
    public String getExitString()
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

    /**
     * 向房间中添加一个物品。
     *
     * @param item 要添加的物品
     */
    public void addItem(Item item)
    {
        items.add(item);
    }

    /**
     * 按名称查找房间中的物品（忽略大小写）。
     *
     * @param name 物品名称
     * @return 找到的物品；找不到时返回 null
     */
    public Item findItem(String name)
    {
        for(Item item : items) {
            if(item.getName().equalsIgnoreCase(name)) {
                return item;
            }
        }
        return null;
    }

    /**
     * 从房间中移除指定物品。
     *
     * @param item 要移除的物品
     * @return 移除成功返回 true
     */
    public boolean removeItem(Item item)
    {
        return items.remove(item);
    }

    /**
     * 返回房间内所有物品的总重量。
     *
     * @return 总重量
     */
    public double getTotalWeight()
    {
        double total = 0.0;
        for(Item item : items) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 返回描述房间内所有物品及总重量的字符串。
     *
     * @return 物品列表字符串
     */
    public String getItemsString()
    {
        if(items.isEmpty()) {
            return "There are no items here. Total weight: 0.0.";
        }
        String returnString = "Items here:";
        for(int i = 0; i < items.size(); i++) {
            returnString += (i == 0 ? " " : ", ") + items.get(i);
        }
        return returnString + ". Total weight: " + Math.round(getTotalWeight() * 100.0) / 100.0 + ".";
    }
}
