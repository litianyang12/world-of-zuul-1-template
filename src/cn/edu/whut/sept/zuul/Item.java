package cn.edu.whut.sept.zuul;

/**
 * 表示游戏中的一个物品。
 * 物品具有名称、描述、重量和魔法标记，可以放在房间里，也可以被玩家携带。
 * 魔法饼干被吃掉后可以提升玩家的最大负重。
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

    /** 是否为魔法物品；魔法饼干可在被吃掉后提升玩家负重。 */
    private boolean magic;

    /**
     * 创建普通物品。
     *
     * @param name        物品名称
     * @param description 物品描述
     * @param weight      物品重量
     */
    public Item(String name, String description, double weight)
    {
        this(name, description, weight, false);
    }

    /**
     * 创建物品，可指定是否为魔法物品。
     *
     * @param name        物品名称
     * @param description 物品描述
     * @param weight      物品重量
     * @param magic       是否为魔法物品
     */
    public Item(String name, String description, double weight, boolean magic)
    {
        this.name = name;
        this.description = description;
        this.weight = weight;
        this.magic = magic;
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
     * 判断该物品是否为魔法物品。
     *
     * @return 是魔法物品返回 true
     */
    public boolean isMagic()
    {
        return magic;
    }

    /**
     * 返回用于显示的物品信息。
     *
     * @return 描述与重量组成的字符串；魔法物品额外带 [magic] 标记
     */
    @Override
    public String toString()
    {
        String result = description + " (weight: " + weight + ")";
        if(magic) {
            result += " [magic]";
        }
        return result;
    }
}
