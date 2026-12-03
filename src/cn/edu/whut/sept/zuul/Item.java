package cn.edu.whut.sept.zuul;

/**
 * 表示游戏中的一个物品。
 * 物品具有名称、描述和重量，可以放在房间里，也可以被玩家携带。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Item
{
    /** 物品名称，用于命令匹配，例如 cookie。 */
    private String name;

    /** 物品的详细描述。 */
    private String description;

    /** 物品重量。 */
    private double weight;

    /**
     * 创建物品。
     *
     * @param name        物品名称
     * @param description 物品描述
     * @param weight      物品重量
     */
    public Item(String name, String description, double weight)
    {
        this.name = name;
        this.description = description;
        this.weight = weight;
    }

    /**
     * 返回物品名称。
     *
     * @return 物品名称
     */
    public String getName()
    {
        return name;
    }

    /**
     * 返回物品描述。
     *
     * @return 物品描述
     */
    public String getDescription()
    {
        return description;
    }

    /**
     * 返回物品重量。
     *
     * @return 物品重量
     */
    public double getWeight()
    {
        return weight;
    }

    /**
     * 返回用于显示的物品信息。
     *
     * @return 描述与重量组成的字符串
     */
    @Override
    public String toString()
    {
        return description + " (weight: " + weight + ")";
    }
}
