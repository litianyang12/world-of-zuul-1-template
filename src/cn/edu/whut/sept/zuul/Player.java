package cn.edu.whut.sept.zuul;

import java.util.ArrayList;

/**
 * 表示游戏中的玩家。
 * 玩家有姓名、当前所在房间、随身物品列表和最大负重；拾取物品时不能超过负重上限。
 * 吃掉魔法饼干后最大负重会增加。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Player
{
    /** 吃掉一个魔法饼干后增加的最大负重。 */
    private static final double MAGIC_COOKIE_BONUS = 0.5;

    /** 玩家姓名。 */
    private String name;

    /** 玩家当前所在的房间。 */
    private Room currentRoom;

    /** 玩家随身携带的物品。 */
    private ArrayList<Item> items;

    /** 玩家可携带的最大重量。 */
    private double maxWeight;

    /**
     * 创建玩家。
     *
     * @param name      玩家姓名
     * @param maxWeight 最大负重
     */
    public Player(String name, double maxWeight)
    {
        this.name = name;
        this.maxWeight = maxWeight;
        items = new ArrayList<>();
    }

    /**
     * 返回玩家姓名。
     *
     * @return 玩家姓名
     */
    public String getName()
    {
        return name;
    }

    /**
     * 返回玩家当前所在的房间。
     *
     * @return 当前房间
     */
    public Room getCurrentRoom()
    {
        return currentRoom;
    }

    /**
     * 设置玩家当前所在的房间。
     *
     * @param room 玩家进入的房间
     */
    public void setCurrentRoom(Room room)
    {
        currentRoom = room;
    }

    /**
     * 返回当前携带物品的总重量。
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
     * 返回最大负重。
     *
     * @return 最大负重
     */
    public double getMaxWeight()
    {
        return maxWeight;
    }

    /**
     * 设置最大负重。
     *
     * @param maxWeight 新的最大负重
     */
    public void setMaxWeight(double maxWeight)
    {
        this.maxWeight = maxWeight;
    }

    /**
     * 判断玩家是否还能携带该物品。
     *
     * @param item 待拾取的物品
     * @return 未超过负重上限返回 true
     */
    public boolean canCarry(Item item)
    {
        return getTotalWeight() + item.getWeight() <= maxWeight;
    }

    /**
     * 把物品加入玩家背包。
     *
     * @param item 要加入的物品
     */
    public void take(Item item)
    {
        items.add(item);
    }

    /**
     * 按名称移除并返回一个随身物品。
     *
     * @param name 物品名称，忽略大小写
     * @return 被移除的物品；找不到时返回 null
     */
    public Item removeItem(String name)
    {
        for(int i = 0; i < items.size(); i++) {
            if(items.get(i).getName().equalsIgnoreCase(name)) {
                return items.remove(i);
            }
        }
        return null;
    }

    /**
     * 丢弃背包中的全部物品并返回它们。
     *
     * @return 被丢弃的物品列表
     */
    public ArrayList<Item> dropAll()
    {
        ArrayList<Item> dropped = new ArrayList<>(items);
        items.clear();
        return dropped;
    }

    /**
     * 吃掉一个物品。只有魔法饼干会提升最大负重，普通物品不产生效果。
     *
     * @param item 被吃掉的物品
     * @return 最大负重增加量；普通物品返回 0
     */
    public double eat(Item item)
    {
        if(item != null && item.isMagic()) {
            maxWeight += MAGIC_COOKIE_BONUS;
            return MAGIC_COOKIE_BONUS;
        }
        return 0.0;
    }

    /**
     * 返回玩家随身物品的字符串描述。
     *
     * @return 背包信息
     */
    public String getItemsString()
    {
        if(items.isEmpty()) {
            return "You are carrying nothing. Total weight: 0.0 / " + maxWeight + ".";
        }
        String result = "You are carrying:";
        for(int i = 0; i < items.size(); i++) {
            result += (i == 0 ? " " : ", ") + items.get(i);
        }
        result += ". Total weight: " + getTotalWeight() + " / " + maxWeight + ".";
        return result;
    }
}
